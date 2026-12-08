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
        try (InputStream in = MailUtil.class.getClassLoader().getResourceAsStream("mail.properties")) { P.load(in); }
        catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }
    private MailUtil() {}
    public static int otpTtlMinutes() { return Integer.parseInt(P.getProperty("otp.ttlMinutes", "10")); }
    public static int otpMaxAttempts() { return Integer.parseInt(P.getProperty("otp.maxAttempts", "5")); }

    /** Gui ma OTP. Neu devMode=true thi chi in ra console. Nem Exception khi gui loi. */
    public static void sendOtp(String to, String code) throws Exception {
        if (Boolean.parseBoolean(P.getProperty("mail.devMode", "false"))) {
            System.out.println("[DEV] OTP cho " + to + " = " + code);
            return;
        }
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", P.getProperty("mail.host"));
        props.put("mail.smtp.port", P.getProperty("mail.port"));
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "8000");
        Session s = Session.getInstance(props, new Authenticator() {
            @Override protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(P.getProperty("mail.username"), P.getProperty("mail.password"));
            }
        });
        MimeMessage m = new MimeMessage(s);
        m.setFrom(new InternetAddress(P.getProperty("mail.from")));
        m.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
        m.setSubject("SkillBridge - Ma xac thuc tai khoan", "UTF-8");
        m.setText("Ma xac thuc cua ban la: " + code + "\nMa co hieu luc " + otpTtlMinutes() + " phut. Neu khong phai ban dang ky, hay bo qua email nay.", "UTF-8");
        Transport.send(m);
    }
}
