package egovframework.fac.reservation.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import javax.annotation.Resource;

import org.apache.ibatis.session.ResultHandler;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import egovframework.fac.cmm.BizException;
import egovframework.fac.cmm.KoreanHolidays;
import egovframework.fac.facility.service.FacilityVO;
import egovframework.fac.facility.service.impl.FacilityMapper;
import egovframework.fac.reservation.service.CalendarDay;
import egovframework.fac.reservation.service.ReservationPolicy;
import egovframework.fac.reservation.service.ReservationSearchVO;
import egovframework.fac.reservation.service.ReservationService;
import egovframework.fac.reservation.service.ReservationStatus;
import egovframework.fac.reservation.service.ReservationVO;
import egovframework.fac.reservation.service.TimeSlot;

@Service("reservationService")
public class ReservationServiceImpl extends EgovAbstractServiceImpl implements ReservationService {

    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    /** 휴대폰·일반전화. 하이픈은 있어도 없어도 된다 (010-1234-5678, 01012345678) */
    private static final Pattern PHONE = Pattern.compile("^0\\d{1,2}-?\\d{3,4}-?\\d{4}$");

    @Resource(name = "reservationMapper")
    private ReservationMapper reservationMapper;

    @Resource(name = "facilityMapper")
    private FacilityMapper facilityMapper;

    @Resource(name = "reservationNotifier")
    private ReservationNotifier reservationNotifier;

    @Override
    public List<TimeSlot> selectTimeSlots(Long facilityId, String useDate) {
        LocalDate date = parseDate(useDate);
        FacilityVO facility = facilityId == null ? null : facilityMapper.selectFacility(facilityId);
        if (facility == null || !facility.isActive()) {
            throw new BizException("예약할 수 없는 시설입니다.");
        }

        List<ReservationVO> occupied = reservationMapper.selectOccupiedTimes(facilityId, date.toString());
        LocalDateTime now = LocalDateTime.now();
        List<TimeSlot> slots = new ArrayList<>();

        for (int h = ReservationPolicy.OPEN_HOUR; h < ReservationPolicy.CLOSE_HOUR; h++) {
            LocalTime start = LocalTime.of(h, 0);
            LocalTime end = start.plusHours(1);
            String s = start.format(HM);
            String e = end.format(HM);

            String reason = null;
            if (!LocalDateTime.of(date, start).isAfter(now)) {
                reason = "PAST";
            } else if (overlaps(occupied, s, e)) {
                reason = "RESERVED";
            }
            slots.add(new TimeSlot(s, e, reason == null, reason));
        }
        return slots;
    }

    @Override
    public List<CalendarDay> selectCalendar(Long facilityId, String month) {
        YearMonth ym;
        try {
            ym = YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BizException("월 형식이 올바르지 않습니다. (yyyy-MM)");
        }
        FacilityVO facility = facilityId == null ? null : facilityMapper.selectFacility(facilityId);
        if (facility == null || !facility.isActive()) {
            throw new BizException("예약할 수 없는 시설입니다.");
        }

        // 날짜별로 차지된 시각(정시) 모으기 + 승인 대기 건수
        Map<String, Set<Integer>> occupied = new HashMap<>();
        Map<String, Integer> pending = new HashMap<>();
        for (ReservationVO r : reservationMapper.selectOccupiedInRange(
                facilityId, ym.atDay(1).toString(), ym.atEndOfMonth().toString())) {
            Set<Integer> hours = occupied.computeIfAbsent(r.getUseDate(), k -> new HashSet<>());
            int end = LocalTime.parse(r.getEndTime()).getHour();
            for (int h = LocalTime.parse(r.getStartTime()).getHour(); h < end; h++) {
                hours.add(h);
            }
            if (ReservationStatus.PENDING.name().equals(r.getStatus())) {
                pending.merge(r.getUseDate(), 1, Integer::sum);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDate lastOpenDay = now.toLocalDate().plusDays(ReservationPolicy.MAX_DAYS_AHEAD);
        int total = ReservationPolicy.OPERATING_HOURS;
        List<CalendarDay> days = new ArrayList<>();

        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            LocalDate date = ym.atDay(d);
            String key = date.toString();
            Set<Integer> taken = occupied.getOrDefault(key, Collections.emptySet());

            int free = 0;
            int future = 0;
            for (int h = ReservationPolicy.OPEN_HOUR; h < ReservationPolicy.CLOSE_HOUR; h++) {
                if (LocalDateTime.of(date, LocalTime.of(h, 0)).isAfter(now)) {
                    future++;
                    if (!taken.contains(h)) {
                        free++;
                    }
                }
            }
            int pend = pending.getOrDefault(key, 0);

            String status;
            if (future == 0) {
                status = CalendarDay.PAST;
            } else if (date.isAfter(lastOpenDay)) {
                status = CalendarDay.NOT_OPEN;
            } else if (free == 0) {
                status = CalendarDay.FULL;
            } else if (pend > 0) {
                status = CalendarDay.PENDING;
            } else {
                status = CalendarDay.AVAILABLE;
            }
            days.add(new CalendarDay(key, d, date.getDayOfWeek().getValue(), KoreanHolidays.nameOf(date),
                    status, free, total, pend));
        }
        return days;
    }

    /**
     * 예약 신청.
     *
     * 중복 예약 방지 :
     *  1) 시설 행을 SELECT ... FOR UPDATE 로 잠가, 같은 시설에 대한 신청 트랜잭션을 한 줄로 세운다.
     *  2) 잠금을 잡은 상태에서 시간이 겹치는 대기·승인 예약이 있는지 검사한다.
     *  3) 없으면 INSERT 후 커밋 → 잠금 해제.
     * "검사 후 INSERT" 사이에 다른 요청이 끼어드는 경쟁 상태(race condition)를 막는다.
     */
    @Override
    @Transactional
    public Long applyReservation(ReservationVO r) {
        LocalDate date = parseDate(r.getUseDate());
        LocalTime start = parseTime(r.getStartTime());
        LocalTime end = parseTime(r.getEndTime());
        validateRule(date, start, end, r.getPurpose());

        r.setUseDate(date.toString());
        r.setStartTime(start.format(HM));
        r.setEndTime(end.format(HM));
        r.setPurpose(r.getPurpose().trim());
        validateApplicant(r);

        FacilityVO facility = facilityMapper.selectFacilityForUpdate(r.getFacilityId());
        if (facility == null || !facility.isActive()) {
            throw new BizException("예약할 수 없는 시설입니다.");
        }
        if (r.getHeadCount() > facility.getCapacity()) {
            throw new BizException("이용 인원은 시설 수용 인원(" + facility.getCapacity() + "명) 이하로 입력해 주세요.");
        }
        if (reservationMapper.countOverlap(r) > 0) {
            throw new BizException("선택한 시간에 이미 예약(대기 포함)이 있습니다. 다른 시간을 선택해 주세요.");
        }

        r.setStatus(ReservationStatus.PENDING.name());
        reservationMapper.insertReservation(r);
        reservationNotifier.notifyAfterCommit(r.getReservationId(), ReservationNotifier.Event.APPLIED);
        return r.getReservationId();
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId, Long memberId) {
        ReservationVO r = lock(reservationId);
        if (!r.getMemberId().equals(memberId)) {
            throw new BizException("본인의 예약만 취소할 수 있습니다.");
        }
        if (!isCancelable(r)) {
            throw new BizException("이미 처리되었거나 이용 시간이 지난 예약은 취소할 수 없습니다.");
        }
        reservationMapper.updateStatus(reservationId, ReservationStatus.CANCELED.name(), null, false);
        reservationNotifier.notifyAfterCommit(reservationId, ReservationNotifier.Event.CANCELED);
    }

    @Override
    public ReservationVO selectReservation(Long reservationId) {
        ReservationVO r = reservationMapper.selectReservation(reservationId);
        if (r == null) {
            throw new BizException("존재하지 않는 예약입니다.");
        }
        r.setCancelable(isCancelable(r));
        return r;
    }

    @Override
    public List<ReservationVO> selectReservationList(ReservationSearchVO search) {
        sanitize(search);
        List<ReservationVO> list = reservationMapper.selectReservationList(search);
        for (ReservationVO r : list) {
            r.setCancelable(isCancelable(r));
        }
        return list;
    }

    @Override
    public int selectReservationCount(ReservationSearchVO search) {
        sanitize(search);
        return reservationMapper.selectReservationCount(search);
    }

    @Override
    @Transactional
    public void approveReservation(Long reservationId) {
        ReservationVO r = lock(reservationId);
        if (!ReservationStatus.PENDING.name().equals(r.getStatus())) {
            throw new BizException("대기 상태의 예약만 승인할 수 있습니다. (현재: " + r.getStatusLabel() + ")");
        }
        reservationMapper.updateStatus(reservationId, ReservationStatus.APPROVED.name(), null, true);
        reservationNotifier.notifyAfterCommit(reservationId, ReservationNotifier.Event.APPROVED);
    }

    @Override
    @Transactional
    public void rejectReservation(Long reservationId, String rejectReason) {
        if (!StringUtils.hasText(rejectReason)) {
            throw new BizException("반려 사유를 입력해 주세요.");
        }
        if (rejectReason.trim().length() > 200) {
            throw new BizException("반려 사유는 200자 이내로 입력해 주세요.");
        }
        ReservationVO r = lock(reservationId);
        if (!ReservationStatus.PENDING.name().equals(r.getStatus())) {
            throw new BizException("대기 상태의 예약만 반려할 수 있습니다. (현재: " + r.getStatusLabel() + ")");
        }
        reservationMapper.updateStatus(reservationId, ReservationStatus.REJECTED.name(), rejectReason.trim(), true);
        reservationNotifier.notifyAfterCommit(reservationId, ReservationNotifier.Event.REJECTED);
    }

    @Override
    @Transactional(readOnly = true)
    public void selectReservationListForExcel(ReservationSearchVO search, ResultHandler<ReservationVO> handler) {
        sanitize(search);
        reservationMapper.selectReservationListForExcel(search, handler);
    }

    /* ------------------------------------------------------------------ */

    private ReservationVO lock(Long reservationId) {
        ReservationVO r = reservationId == null ? null : reservationMapper.selectReservationForUpdate(reservationId);
        if (r == null) {
            throw new BizException("존재하지 않는 예약입니다.");
        }
        return r;
    }

    private static boolean isCancelable(ReservationVO r) {
        boolean activeStatus = ReservationStatus.PENDING.name().equals(r.getStatus())
                || ReservationStatus.APPROVED.name().equals(r.getStatus());
        if (!activeStatus) {
            return false;
        }
        LocalDateTime startAt = LocalDateTime.of(LocalDate.parse(r.getUseDate()), LocalTime.parse(r.getStartTime()));
        return startAt.isAfter(LocalDateTime.now());
    }

    private static void validateRule(LocalDate date, LocalTime start, LocalTime end, String purpose) {
        LocalDate today = LocalDate.now();
        if (start.getMinute() != 0 || end.getMinute() != 0) {
            throw new BizException("예약은 정각 단위(1시간)로만 신청할 수 있습니다.");
        }
        if (!start.isBefore(end)) {
            throw new BizException("종료 시각은 시작 시각보다 늦어야 합니다.");
        }
        if (start.getHour() < ReservationPolicy.OPEN_HOUR || end.getHour() > ReservationPolicy.CLOSE_HOUR
                || end.equals(LocalTime.MIDNIGHT)) {
            throw new BizException(String.format("운영 시간(%02d:00 ~ %02d:00) 안에서 선택해 주세요.",
                    ReservationPolicy.OPEN_HOUR, ReservationPolicy.CLOSE_HOUR));
        }
        if (end.getHour() - start.getHour() > ReservationPolicy.MAX_HOURS) {
            throw new BizException("1회 최대 " + ReservationPolicy.MAX_HOURS + "시간까지 신청할 수 있습니다.");
        }
        if (!LocalDateTime.of(date, start).isAfter(LocalDateTime.now())) {
            throw new BizException("이미 지난 시간은 신청할 수 없습니다.");
        }
        if (date.isAfter(today.plusDays(ReservationPolicy.MAX_DAYS_AHEAD))) {
            throw new BizException(ReservationPolicy.MAX_DAYS_AHEAD + "일 이후 날짜는 아직 신청할 수 없습니다.");
        }
        if (!StringUtils.hasText(purpose) || purpose.trim().length() > 200) {
            throw new BizException("사용 목적을 200자 이내로 입력해 주세요.");
        }
    }

    /** 신청서 항목 : 인원·단체명·연락처·필수 동의 (화면 검사와 별개로 서버에서 다시 검사) */
    private static void validateApplicant(ReservationVO r) {
        if (r.getHeadCount() == null || r.getHeadCount() < 1) {
            throw new BizException("이용 인원을 1명 이상 입력해 주세요.");
        }
        String group = r.getGroupName() == null ? "" : r.getGroupName().trim();
        if (group.length() > 100) {
            throw new BizException("단체명은 100자 이내로 입력해 주세요.");
        }
        r.setGroupName(group.isEmpty() ? null : group);

        String phone = r.getContactPhone() == null ? "" : r.getContactPhone().trim();
        if (!PHONE.matcher(phone).matches()) {
            throw new BizException("연락처를 올바르게 입력해 주세요. (예: 010-1234-5678 또는 01012345678)");
        }
        r.setContactPhone(phone);

        if (!r.isAgreeRules()) {
            throw new BizException("시설 이용 수칙에 동의해야 신청할 수 있습니다.");
        }
        if (!r.isAgreePrivacy()) {
            throw new BizException("개인정보 수집·이용에 동의해야 신청할 수 있습니다.");
        }
    }

    private static boolean overlaps(List<ReservationVO> occupied, String start, String end) {
        for (ReservationVO o : occupied) {
            // "HH:mm" 문자열은 사전순 = 시간순
            if (o.getStartTime().compareTo(end) < 0 && o.getEndTime().compareTo(start) > 0) {
                return true;
            }
        }
        return false;
    }

    private static LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BizException("날짜 형식이 올바르지 않습니다. (yyyy-MM-dd)");
        }
    }

    private static LocalTime parseTime(String s) {
        try {
            return LocalTime.parse(s, HM);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BizException("시간을 선택해 주세요.");
        }
    }

    /** 잘못된 검색값은 조건에서 뺀다 */
    private static void sanitize(ReservationSearchVO s) {
        if (StringUtils.hasText(s.getStatus()) && !ReservationStatus.isValid(s.getStatus())) {
            s.setStatus(null);
        }
        if (!"upcoming".equals(s.getSortOrder())) {
            s.setSortOrder("recent");
        }
        if (!isDate(s.getFromDate())) {
            s.setFromDate(null);
        }
        if (!isDate(s.getToDate())) {
            s.setToDate(null);
        }
    }

    private static boolean isDate(String s) {
        if (!StringUtils.hasText(s)) {
            return false;
        }
        try {
            LocalDate.parse(s);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
