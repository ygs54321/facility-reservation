package egovframework.fac.cmm;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.web.util.HtmlUtils;

/**
 * 인증번호 메일 본문 (HTML).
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
        String font = "font-family:'Malgun Gothic','맑은 고딕','Apple SD Gothic Neo',sans-serif;";
        return "<!DOCTYPE html><html lang=\"ko\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>"
                + "<body style=\"margin:0;padding:0;background:#ffffff;\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#ffffff;\"><tr><td align=\"left\" style=\"padding:32px 20px;\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width:600px;" + font + "color:#222222;\">"
                // 로고
                + "<tr><td style=\"padding:0 0 28px;\"><img src=\"cid:" + LOGO_CID + "\" alt=\"광주한곳\" width=\"100\" height=\"54\" style=\"display:block;border:0;\"></td></tr>"
                // 제목
                + "<tr><td style=\"padding:0 0 28px;font-size:30px;line-height:1.4;font-weight:bold;color:#222222;\">"
                + HtmlUtils.htmlEscape(withObjectParticle(label)) + " 위한<br>인증번호입니다.</td></tr>"
                + "<tr><td style=\"border-top:1px solid #dfe4ea;font-size:0;line-height:0;\">&nbsp;</td></tr>"
                // 안내
                + "<tr><td style=\"padding:20px 0 32px;font-size:14px;line-height:1.7;color:#6b7785;\">"
                + "아래의 인증번호를 광주한곳 " + l + " 화면의 인증번호 입력칸에 입력해 주세요.<br>"
                + "<span style=\"color:#222222;\">인증번호는 받기 요청 후 <b>" + validMinutes + "분간만</b> 사용할 수 있습니다.</span></td></tr>"
                // 인증번호 · 유효시간
                + "<tr><td style=\"padding:0 0 32px;\">"
                + "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" style=\"" + font + "\">"
                + "<tr><td style=\"padding:0 20px 10px 0;font-size:18px;color:#222222;white-space:nowrap;\">인증번호</td>"
                + "<td style=\"padding:0 0 10px;font-size:22px;font-weight:bold;color:#1f5fae;letter-spacing:2px;\">" + HtmlUtils.htmlEscape(code) + "</td></tr>"
                + "<tr><td style=\"padding:0 20px 0 0;font-size:18px;color:#222222;white-space:nowrap;\">유효시간</td>"
                + "<td style=\"font-size:18px;font-weight:bold;color:#1f5fae;\">" + HtmlUtils.htmlEscape(expireText) + "</td></tr>"
                + "</table></td></tr>"
                // 하단
                + "<tr><td style=\"padding:0;font-size:12px;line-height:1.8;color:#8a94a0;\">"
                + "본인이 요청하지 않았다면 이 메일을 무시하셔도 됩니다.<br>"
                + "본 메일은 발송 전용입니다. 궁금하신 사항은 광주한곳 문의 게시판을 이용해 주세요.<br>"
                + "광주한곳 · 공공시설 예약·신청 관리 시스템</td></tr>"
                + "</table></td></tr></table></body></html>";
    }
}
