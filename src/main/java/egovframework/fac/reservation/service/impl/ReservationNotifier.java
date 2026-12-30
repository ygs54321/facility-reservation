package egovframework.fac.reservation.service.impl;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import egovframework.fac.cmm.MailSendService;
import egovframework.fac.cmm.MailTemplate;
import egovframework.fac.reservation.service.ReservationVO;

/**
 * 예약 알림 메일 (신청 접수·승인·반려·취소) : 회원 이메일로 보낸다.
 *  - 취소는 회원이 직접 취소했을 때만 보낸다. (탈퇴로 자동 취소될 때는 보내지 않음)
 *  - DB 커밋이 끝난 뒤에만 보낸다. 롤백된 예약에 "승인되었습니다" 알림이 나가면 안 되기 때문.
 *  - 메일 서버 응답을 기다리느라 화면이 느려지지 않게 별도 스레드에서 보낸다.
 *  - 알림이 실패해도 예약 처리는 그대로 둔다. (기록만 남김)
 */
@Component("reservationNotifier")
public class ReservationNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationNotifier.class);

    public enum Event { APPLIED, APPROVED, REJECTED, CANCELED }

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "reservation-notifier");
        t.setDaemon(true);
        return t;
    });

    @Resource(name = "reservationMapper")
    private ReservationMapper reservationMapper;

    @Resource(name = "mailSendService")
    private MailSendService mailSendService;

    /** 메일의 '내 예약 보기' 버튼 주소에 쓰는 사이트 주소 */
    @Value("${Globals.siteUrl}")
    private String siteUrl;

    /** 지금 트랜잭션이 커밋된 뒤에 알림을 보낸다 (트랜잭션 밖이면 바로) */
    public void notifyAfterCommit(Long reservationId, Event event) {
        Runnable task = () -> executor.execute(() -> send(reservationId, event));
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }

    void send(Long reservationId, Event event) {
        try {
            ReservationVO r = reservationMapper.selectReservationForNotice(reservationId);
            if (r == null) {
                return;
            }
            Message m = build(r, event);
            if (StringUtils.hasText(r.getMemberEmail())) { // 탈퇴 회원은 이메일이 지워져 있다
                mailSendService.send(r.getMemberEmail(), m.subject, m.mailText, m.mailHtml);
            }
        } catch (RuntimeException e) {
            LOGGER.error("예약 알림 발송 실패 (예약 #{}, {})", reservationId, event, e);
        }
    }

    /* ------------------------------------------------------------------ */

    static final class Message {
        String subject;
        String mailText;
        String mailHtml;
    }

    Message build(ReservationVO r, Event event) {
        String when = dateText(r.getUseDate()) + " " + r.getStartTime() + " ~ " + r.getEndTime();
        String[] title;
        String intro;
        String status;
        String linkText = "내 예약 보기";
        String linkUrl = url("/mypage/reservations.do");
        switch (event) {
            case APPROVED:
                title = new String[] {"예약이", "승인되었습니다."};
                intro = "이용일에 맞춰 방문해 주세요. 일정이 바뀌면 내 예약에서 직접 취소할 수 있습니다.";
                status = "승인";
                break;
            case REJECTED:
                title = new String[] {"예약이", "반려되었습니다."};
                intro = "아래 반려 사유를 확인하신 뒤, 필요하면 다른 날짜나 시간으로 다시 신청해 주세요.";
                status = "반려";
                break;
            case CANCELED:
                title = new String[] {"예약이", "취소되었습니다."};
                intro = "요청하신 예약이 취소되었습니다. 본인이 취소하지 않았다면 비밀번호를 바꾸고 문의 게시판으로 알려 주세요.";
                status = "취소";
                linkText = "다시 예약하기";
                linkUrl = url("/facility/detail.do?facilityId=" + r.getFacilityId());
                break;
            default:
                title = new String[] {"예약 신청이", "접수되었습니다."};
                intro = "관리자가 확인한 뒤 승인 여부를 다시 알려 드립니다.";
                status = "승인 대기";
                break;
        }

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"예약번호", "#" + r.getReservationId()});
        rows.add(new String[] {"시설", r.getFacilityName()});
        rows.add(new String[] {"이용일시", when});
        rows.add(new String[] {"이용 인원", r.getHeadCount() + "명"});
        rows.add(new String[] {"상태", status});
        if (event == Event.REJECTED && StringUtils.hasText(r.getRejectReason())) {
            rows.add(new String[] {"반려 사유", r.getRejectReason()});
        }

        Message m = new Message();
        m.subject = "[광주한곳] " + title[0] + " " + title[1].replace(".", "");
        // HTML 메일과 같은 순서 : 제목 → 안내 → 항목 → 링크
        StringBuilder text = new StringBuilder(title[0]).append(' ').append(title[1]).append("\n\n")
                .append(intro).append("\n\n");
        for (String[] kv : rows) {
            text.append(kv[0]).append(" : ").append(kv[1]).append('\n');
        }
        text.append('\n').append(linkText).append(" : ").append(linkUrl);
        m.mailText = text.toString();
        m.mailHtml = MailTemplate.reservationNotice(title, intro, rows.toArray(new String[0][]), "상태", linkText, linkUrl);
        return m;
    }

    private String url(String path) {
        return siteUrl.replaceAll("/+$", "") + path;
    }

    /** 2026-12-31 → 2026년 12월 31일 (목) */
    static String dateText(String ymd) {
        LocalDate d = LocalDate.parse(ymd);
        return d.getYear() + "년 " + d.getMonthValue() + "월 " + d.getDayOfMonth() + "일 (" + dow(d) + ")";
    }

    private static String dow(LocalDate d) {
        return d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN);
    }
}
