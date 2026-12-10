package vn.skillbridge.util;

import java.io.InputStream;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public final class MailUtil {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = MailUtil.class.getClassLoader().getResourceAsStream("mail.properties")) {
            if (in == null) throw new IllegalStateException("Không tìm thấy mail.properties trong src/main/resources.");
            P.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private MailUtil() {}
    public static int otpTtlMinutes() { return Integer.parseInt(P.getProperty("otp.ttlMinutes", "10")); }
    public static int otpMaxAttempts() { return Integer.parseInt(P.getProperty("otp.maxAttempts", "5")); }

    /** Gửi OTP qua Gmail SMTP. Chỉ in OTP ra console khi chủ động bật devMode=true. */
    public static void sendOtp(String to, String code) throws Exception {
        if (Boolean.parseBoolean(P.getProperty("mail.devMode", "false"))) {
            System.out.println("[DEV] OTP cho " + to + " = " + code);
            return;
        }

        final String username = P.getProperty("mail.username", "").trim();
        final String password = P.getProperty("mail.password", "").replaceAll("\\s+", "");
        final String from = P.getProperty("mail.from", "").trim();
        if (username.isEmpty() || password.isEmpty() || from.isEmpty()
                || username.startsWith("YOUR_") || password.startsWith("YOUR_") || from.startsWith("YOUR_")) {
            throw new IllegalStateException("Bạn chưa cấu hình Gmail trong src/main/resources/mail.properties. Hãy điền Gmail và Google App Password 16 ký tự.");
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        props.put("mail.smtp.host", P.getProperty("mail.host", "smtp.gmail.com"));
        props.put("mail.smtp.port", P.getProperty("mail.port", "587"));
        props.put("mail.smtp.connectiontimeout", "15000");
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "15000");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        message.setSubject("SkillBridge - Mã xác thực tài khoản", "UTF-8");
        message.setText("Mã xác thực của bạn là: " + code + "\nMã có hiệu lực " + otpTtlMinutes()
                + " phút. Nếu không phải bạn đăng ký, hãy bỏ qua email này.", "UTF-8");
        Transport.send(message);
    }
}
