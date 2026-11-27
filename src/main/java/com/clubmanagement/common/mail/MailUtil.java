package com.clubmanagement.common.mail;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public final class MailUtil {

    private static final String MAIL_CONFIG_FILE = "mail.properties";

    private MailUtil() {
    }

    private static Properties loadMailProperties() {
        Properties props = new Properties();
        try (InputStream input = MailUtil.class.getClassLoader().getResourceAsStream(MAIL_CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException(
                        "Khong tim thay file " + MAIL_CONFIG_FILE
                                + " trong src/main/resources/. Hay copy tu mail.properties.example va dien Gmail + App Password.");
            }
            props.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Khong the doc file " + MAIL_CONFIG_FILE, e);
        }

        String username = props.getProperty("mail.username", "").trim();
        String password = props.getProperty("mail.password", "").trim();
        if (username.isEmpty() || password.isEmpty()
                || "your-email@gmail.com".equalsIgnoreCase(username)
                || "your-16-char-app-password".equalsIgnoreCase(password)) {
            throw new IllegalStateException(
                    "Chua cau hinh mail.username / mail.password (App Password) trong " + MAIL_CONFIG_FILE);
        }

        return props;
    }

    /**
     * Gui ma OTP 6 chu so de dat lai mat khau (hieu luc 5 phut).
     */
    public static void sendPasswordResetOtp(String recipientEmail, String otpCode)
            throws MessagingException {

        Properties config = loadMailProperties();

        final String username = config.getProperty("mail.username").trim();
        final String password = config.getProperty("mail.password").trim();
        final String fromName = config.getProperty("mail.from.name", "CLB CTXH DUT").trim();

        Properties smtpProps = new Properties();
        smtpProps.put("mail.smtp.host", config.getProperty("mail.smtp.host", "smtp.gmail.com").trim());
        smtpProps.put("mail.smtp.port", config.getProperty("mail.smtp.port", "587").trim());
        smtpProps.put("mail.smtp.auth", config.getProperty("mail.smtp.auth", "true").trim());
        smtpProps.put("mail.smtp.starttls.enable",
                config.getProperty("mail.smtp.starttls.enable", "true").trim());
        smtpProps.put("mail.smtp.connectiontimeout", "10000");
        smtpProps.put("mail.smtp.timeout", "10000");
        smtpProps.put("mail.smtp.writetimeout", "10000");

        Session mailSession = Session.getInstance(smtpProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        MimeMessage message = new MimeMessage(mailSession);
        try {
            message.setFrom(new InternetAddress(username, fromName, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            message.setFrom(new InternetAddress(username));
        }

        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail.trim()));
        message.setSubject("[CTXH DUT] Mã OTP đặt lại mật khẩu", "UTF-8");

        String htmlBody = """
                <div style="font-family:Arial,sans-serif;max-width:520px;margin:0 auto;padding:24px;border:1px solid #e2e8f0;border-radius:14px;background:#ffffff">
                  <div style="font-size:20px;font-weight:800;color:#111827;margin-bottom:14px">
                    CTXH<span style="color:#e8213a">DUT</span>
                  </div>
                  <h2 style="font-size:18px;color:#0f172a;margin:0 0 10px">Yêu cầu đặt lại mật khẩu</h2>
                  <p style="font-size:14px;color:#475569;line-height:1.6;margin:0 0 18px">
                    Bạn vừa yêu cầu đặt lại mật khẩu cho tài khoản tại hệ thống <strong>Đội Công tác Xã hội DUT</strong>.
                    Vui lòng nhập mã OTP bên dưới để tiếp tục:
                  </p>
                  <div style="text-align:center;margin:20px 0">
                    <span style="display:inline-block;padding:14px 28px;font-size:28px;font-weight:800;letter-spacing:8px;color:#e8213a;background:#fef2f4;border:1.5px solid #fecdd3;border-radius:12px">
                      %s
                    </span>
                  </div>
                  <p style="font-size:13px;color:#64748b;line-height:1.6;margin:0 0 8px">
                    Mã OTP có hiệu lực trong vòng <strong>5 phút</strong>. Không chia sẻ mã này cho bất kỳ ai.
                  </p>
                  <p style="font-size:12px;color:#94a3b8;margin:16px 0 0;border-top:1px solid #f1f5f9;padding-top:12px">
                    Nếu bạn không thực hiện yêu cầu này, hãy bỏ qua email này.
                  </p>
                </div>
                """.formatted(otpCode);

        message.setContent(htmlBody, "text/html; charset=UTF-8");
        Transport.send(message);
    }
}
