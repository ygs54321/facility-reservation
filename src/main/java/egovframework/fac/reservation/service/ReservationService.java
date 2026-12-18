package egovframework.fac.reservation.service;

import java.util.List;

import org.apache.ibatis.session.ResultHandler;

public interface ReservationService {

    /** 해당 날짜의 1시간 단위 시간대와 예약 가능 여부 */
    List<TimeSlot> selectTimeSlots(Long facilityId, String useDate);

    /** 월 달력 : 날짜별 예약 가능 여부 (month = yyyy-MM) */
    List<CalendarDay> selectCalendar(Long facilityId, String month);

    /** 예약 신청 (중복 시간 신청 불가). 생성된 예약번호 반환 */
    Long applyReservation(ReservationVO reservation);

    /** 내 예약 취소 */
    void cancelReservation(Long reservationId, Long memberId);

    ReservationVO selectReservation(Long reservationId);

    List<ReservationVO> selectReservationList(ReservationSearchVO search);

    int selectReservationCount(ReservationSearchVO search);

    /* ===== 관리자 ===== */

    void approveReservation(Long reservationId);

    void rejectReservation(Long reservationId, String rejectReason);

    /** 엑셀 다운로드 : 대량 건을 메모리에 다 올리지 않고 한 건씩 처리 */
    void selectReservationListForExcel(ReservationSearchVO search, ResultHandler<ReservationVO> handler);
}
