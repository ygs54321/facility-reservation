package egovframework.fac.cmm;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * 메일 발송.
 *  - 계정은 저장소 밖의 (사용자 홈)/facility-mail.properties 에서 읽는다. (context-common.xml)
 *  - 계정이 없으면 개발용 모드 : 메일을 보내지 않고 내용을 서버 창에 표시한다.
 */
@Component("mailSendService")
public class MailSendService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MailSendService.class);
    private static final String TIMEOUT_MS = "10000";
    private static final String LOGO_PATH = "mail/logo.png";

    private final String username;
    /** 개발용 모드면 null */
    private final JavaMailSenderImpl sender;

    public MailSendService(@Value("${Mail.host}") String host, @Value("${Mail.port}") int port,
                           @Value("${Mail.starttls}") String starttls,
                           @Value("${Mail.username}") String username, @Value("${Mail.password}") String password) {
        this.username = username.trim();
        // 구글은 앱 비밀번호를 "abcd efgh ijkl mnop" 처럼 띄어서 보여 주므로 공백을 없앤다
        String pw = password.replaceAll("\\s", "");
        if (this.username.isEmpty() || pw.isEmpty()) {
            this.sender = null;
            LOGGER.info("메일 계정이 없어 개발용 모드로 동작합니다. 인증번호는 이 창에 표시됩니다.");
            return;
        }
        this.sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(this.username);
        sender.setPassword(pw);
        sender.setDefaultEncoding("UTF-8");
        Properties p = sender.getJavaMailProperties();
        p.setProperty("mail.smtp.auth", "true");
        p.setProperty("mail.smtp.starttls.enable", starttls);
        p.setProperty("mail.smtp.starttls.required", starttls); // 암호화되지 않은 연결로 비밀번호를 보내지 않는다
        p.setProperty("mail.smtp.connectiontimeout", TIMEOUT_MS);
        p.setProperty("mail.smtp.timeout", TIMEOUT_MS);
        p.setProperty("mail.smtp.writetimeout", TIMEOUT_MS);
        LOGGER.info("메일 발송 모드로 동작합니다. ({}:{})", host, port);
    }

    /** 개발용 모드(메일을 보내지 않음) 여부 */
    public boolean isDevMode() {
        return sender == null;
    }

    public void send(String to, String subject, String text) {
        send(to, subject, text, null);
    }

    /**
     * @param text 글자만 보이는 메일 프로그램용 본문 (개발용 모드에서는 이것만 서버 창에 표시)
     * @param html HTML 본문 (null 이면 글자 메일). 로고는 cid:{@value MailTemplate#LOGO_CID} 로 첨부된다.
     */
    public void send(String to, String subject, String text, String html) {
        if (isDevMode()) {
            LOGGER.info("[개발용 메일] 받는 사람: {} / 제목: {}\n{}", to, subject, text);
            return;
        }
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, html != null, "UTF-8");
            helper.setFrom(username, "광주한곳");
            helper.setTo(to);
            helper.setSubject(subject);
            if (html == null) {
                helper.setText(text);
            } else {
                helper.setText(text, html);
                helper.addInline(MailTemplate.LOGO_CID, new ClassPathResource(LOGO_PATH), "image/png");
            }
            sender.send(message);
        } catch (MailException | MessagingException | UnsupportedEncodingException e) {
            LOGGER.error("메일 발송 실패", e);
            throw new BizException("메일을 보내지 못했습니다. 잠시 후 다시 시도해 주세요.");
        }
    }
}
