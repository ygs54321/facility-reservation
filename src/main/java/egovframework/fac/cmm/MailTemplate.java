package egovframework.fac.cmm;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.web.util.HtmlUtils;

/**
 * 메일 본문 (HTML) : 인증번호, 예약 알림.
 *  - 메일 프로그램은 외부 CSS 를 지우는 경우가 많아 표(table)와 style 속성으로만 꾸민다.
 *  - 로고는 메일에 첨부한 이미지(cid:logo)를 쓴다. (MailSendService)
 */
public final class MailTemplate {

    public static final String LOGO_CID = "logo";
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter EXPIRE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy년 M월 d일 a h:mm", Locale.KOREAN);

    private MailTemplate() {
    }

    /** 유효시간 문구 (예 : 2026년 12월 23일 오후 3:07까지) */
    public static String expireText(int validSeconds) {
        return ZonedDateTime.now(SEOUL).plusSeconds(validSeconds).format(EXPIRE_FORMAT) + "까지";
    }

    /** "회원가입" → "회원가입을", "아이디 찾기" → "아이디 찾기를" */
    static String withObjectParticle(String word) {
        char last = word.charAt(word.length() - 1);
        boolean hasFinal = last >= 0xAC00 && last <= 0xD7A3 && (last - 0xAC00) % 28 != 0;
        return word + (hasFinal ? "을" : "를");
    }

    public static String verificationCode(String label, String code, String expireText, int validMinutes) {
        String l = HtmlUtils.htmlEscape(label);
        String intro = "아래의 인증번호를 광주한곳 " + l + " 화면의 인증번호 입력칸에 입력해 주세요.<br>"
                + "<span style=\"color:#222222;\">인증번호는 받기 요청 후 <b>" + validMinutes + "분간만</b> 사용할 수 있습니다.</span>";
        String rows = row("인증번호", "<span style=\"font-size:22px;letter-spacing:2px;\">" + HtmlUtils.htmlEscape(code) + "</span>", true, true)
                + row("유효시간", HtmlUtils.htmlEscape(expireText), true, true);
        return frame(HtmlUtils.htmlEscape(withObjectParticle(label)) + " 위한<br>인증번호입니다.", intro, rows,
                "본인이 요청하지 않았다면 이 메일을 무시하셔도 됩니다.", null, null);
    }

    /**
     * 예약 알림 (신청 접수·승인·반려).
     * @param title     제목 두 줄 (예 : {"예약이", "승인되었습니다."})
     * @param intro     안내 문구 (글자 그대로, HTML 아님)
     * @param rows      표에 넣을 {항목, 값} (값도 글자 그대로)
     * @param highlight 값을 파란 글씨로 강조할 항목 이름 (없으면 null)
     * @param linkText  버튼 글자 (예 : 내 예약 보기)
     * @param linkUrl   버튼 주소 (없으면 버튼 없음)
     */
    public static String reservationNotice(String[] title, String intro, String[][] rows, String highlight,
                                           String linkText, String linkUrl) {
        StringBuilder r = new StringBuilder();
        for (String[] kv : rows) {
            r.append(row(kv[0], HtmlUtils.htmlEscape(kv[1]).replace("\n", "<br>"), kv[0].equals(highlight), false));
        }
        return frame(HtmlUtils.htmlEscape(title[0]) + "<br>" + HtmlUtils.htmlEscape(title[1]),
                HtmlUtils.htmlEscape(intro), r.toString(),
                "본인이 신청하지 않은 예약이라면 문의 게시판으로 알려 주세요.", linkText, linkUrl);
    }

    /**
     * 항목 한 줄 (왼쪽 이름 · 오른쪽 값). valueHtml 은 이미 이스케이프된 값
     * @param big 인증번호 메일처럼 항목이 두세 개뿐일 때 크게
     */
    private static String row(String name, String valueHtml, boolean highlight, boolean big) {
        String size = big ? "18px" : "16px";
        String nameColor = big ? "#222222" : "#6b7785";
        String valueStyle = highlight ? "font-weight:bold;color:#1f5fae;" : "color:#222222;";
        return "<tr><td style=\"padding:0 20px 10px 0;font-size:" + size + ";color:" + nameColor + ";white-space:nowrap;vertical-align:top;\">"
                + HtmlUtils.htmlEscape(name) + "</td>"
                + "<td style=\"padding:0 0 10px;font-size:" + size + ";line-height:1.5;" + valueStyle + "\">" + valueHtml + "</td></tr>";
    }

    /** 메일 공통 틀 : 로고 → 제목 → 구분선 → 안내 → 표 → (버튼) → 하단 */
    private static String frame(String titleHtml, String introHtml, String rowsHtml, String footerNote,
                                String linkText, String linkUrl) {
        String font = "font-family:'Malgun Gothic','맑은 고딕','Apple SD Gothic Neo',sans-serif;";
        String button = linkUrl == null ? "" : "<tr><td style=\"padding:0 0 32px;\">"
                + "<a href=\"" + HtmlUtils.htmlEscape(linkUrl) + "\" style=\"display:inline-block;padding:12px 24px;background:#1f5fae;"
                + "color:#ffffff;font-size:15px;font-weight:bold;text-decoration:none;border-radius:6px;\">"
                + HtmlUtils.htmlEscape(linkText) + "</a></td></tr>";
        return "<!DOCTYPE html><html lang=\"ko\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>"
                + "<body style=\"margin:0;padding:0;background:#ffffff;\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#ffffff;\"><tr><td align=\"left\" style=\"padding:32px 20px;\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width:600px;" + font + "color:#222222;\">"
                + "<tr><td style=\"padding:0 0 28px;\"><img src=\"cid:" + LOGO_CID + "\" alt=\"광주한곳\" width=\"100\" height=\"54\" style=\"display:block;border:0;\"></td></tr>"
                + "<tr><td style=\"padding:0 0 28px;font-size:30px;line-height:1.4;font-weight:bold;color:#222222;\">" + titleHtml + "</td></tr>"
                + "<tr><td style=\"border-top:1px solid #dfe4ea;font-size:0;line-height:0;\">&nbsp;</td></tr>"
                + "<tr><td style=\"padding:20px 0 32px;font-size:14px;line-height:1.7;color:#6b7785;\">" + introHtml + "</td></tr>"
                + "<tr><td style=\"padding:0 0 22px;\"><table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" style=\"" + font + "\">"
                + rowsHtml + "</table></td></tr>"
                + button
                + "<tr><td style=\"padding:0;font-size:12px;line-height:1.8;color:#8a94a0;\">"
                + HtmlUtils.htmlEscape(footerNote) + "<br>"
                + "본 메일은 발송 전용입니다. 궁금하신 사항은 광주한곳 문의 게시판을 이용해 주세요.<br>"
                + "광주한곳 · 공공시설 예약·신청 관리 시스템</td></tr>"
                + "</table></td></tr></table></body></html>";
    }
}
