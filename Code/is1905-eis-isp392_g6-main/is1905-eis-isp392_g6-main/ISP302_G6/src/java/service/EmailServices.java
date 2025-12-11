package service;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Properties;
import java.util.Random;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.internet.MimeUtility;

/**
 * EmailServices (Jakarta Mail) - consolidated implementation.
 * Provides:
 * - instance method sendOtp(toEmail, otp)
 * - static helper generateNumericOtp(length)
 * - backward-compatible static sendMailAsync / guiMailVerify for other flows
 */
public class EmailServices {

    private final ConfigService config;

    public EmailServices() {
        this.config = ConfigService.getInstance();
    }

    /**
     * Send an OTP code (plain text) to the specified email address using Jakarta Mail.
     * @param toEmail
     * @param otp
     * @return
     */
    public boolean sendOtp(String toEmail, String otp) {
        String subject = "Mã OTP xác thực";
        String body = new StringBuilder()
                .append("Xin chào,\n\n")
                .append("Mã OTP của bạn là: ")
                .append(otp)
                .append("\n\nMã hợp lệ trong 10 phút. Nếu bạn không yêu cầu, hãy bỏ qua email này.\n\n")
                .append("Trân trọng,\n")
                .append(config.getAppName())
                .toString();
        return sendEmail(toEmail, subject, body);
    }


    /**
     * Send welcome email to new user with account information.
     * @param toEmail
     * @param fullName
     * @param password
     * @return
     */
    public boolean sendWelcomeEmail(String toEmail, String fullName, String password) {
        String subject = "Chào mừng bạn đến với hệ thống!";
        String body = "Xin chào " + fullName + ",\n\n" +
            "Tài khoản của bạn đã được tạo thành công!\n\n" +
            "Thông tin đăng nhập:\n" +
            "Email: " + toEmail + "\n" +
            "Mật khẩu: " + password + "\n\n" +
            "Vui lòng đăng nhập và đổi mật khẩu để bảo mật tài khoản.\n\n" +
            "Trân trọng,\n" +
            "Ban quản trị hệ thống";

        boolean result = sendEmail(toEmail, subject, body);
        if (result) {
            System.out.println("Email chào mừng đã được gửi đến: " + toEmail);
        } else {
            System.err.println("Lỗi khi gửi email chào mừng: " + toEmail);
        }
        return result;
    }

    /**
     * Send a custom email message to the specified email address.
     * @param toEmail
     * @param subject
     * @param body
     * @return
     */
    public boolean sendEmail(String toEmail, String subject, String body) {
        return sendEmail(toEmail, subject, body, false);
    }

    /**
     * Send a custom email message with HTML support option.
     * @param toEmail
     * @param subject
     * @param body
     * @param isHtml
     * @return
     */
    public boolean sendEmail(String toEmail, String subject, String body, boolean isHtml) {
        if (toEmail == null || toEmail.trim().isEmpty() || subject == null || subject.trim().isEmpty() || body == null || body.trim().isEmpty()) {
            return false;
        }

        String host = config.getEmailSmtpHost();
        int port = config.getEmailSmtpPort();
        final String username = config.getEmailUsername();
        final String password = config.getEmailPassword();
        boolean auth = config.isEmailAuthEnabled();
        boolean startTls = config.isEmailStartTlsEnabled();

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", String.valueOf(auth));
        props.put("mail.smtp.starttls.enable", String.valueOf(startTls));

        Session session;
        if (auth) {
            session = Session.getInstance(props, new jakarta.mail.Authenticator() {
                @Override
                protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
                    return new jakarta.mail.PasswordAuthentication(username, password);
                }
            });
        } else {
            session = Session.getInstance(props);
        }

        try {
            Message message = new MimeMessage(session);
            String from = username != null && !username.isEmpty() ? username : "no-reply@localhost";
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            // Set subject với encoding UTF-8 để hỗ trợ tiếng Việt
            message.setSubject(MimeUtility.encodeText(subject, "UTF-8", "B"));

            // Sử dụng MimeBodyPart để set content với UTF-8 charset
            MimeBodyPart mimeBodyPart = new MimeBodyPart();
            if (isHtml) {
                mimeBodyPart.setContent(body, "text/html; charset=UTF-8");
            } else {
                mimeBodyPart.setContent(body, "text/plain; charset=UTF-8");
            }

            MimeMultipart mimeMultipart = new MimeMultipart();
            mimeMultipart.addBodyPart(mimeBodyPart);

            message.setContent(mimeMultipart);
            message.setSentDate(new Date());

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("Failed to send email to " + toEmail + ": " + e.getMessage());
            return false;
        } catch (UnsupportedEncodingException e) {
            System.err.println("Failed to encode email subject: " + e.getMessage());
            return false;
        }
    }

    /**
     * Backward-compatible: asynchronous HTML verification email sender.Keeps existing behavior for other parts of the codebase that call these
 static methods.Internally uses the same ConfigService SMTP settings.
     * @param email
     * @param otp
     * @return 
     */
    public boolean sendMailAsync(String email, String otp) {
        Thread thread = new Thread(() -> {
            try {
                sendOtp(email, otp);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        thread.start();

        return true;
    }
}
