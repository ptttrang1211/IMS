package com.springboot.IMS.service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender javaMailSender;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public void sendAccountCredentials(String to, String password, String userName) {
        String content = "Xin chào " + userName + ",\n\n"
                + "Tài khoản của bạn đã được tạo thành công.\n"
                + "Mật khẩu tạm thời: " + password + "\n"
                + "Vui lòng đăng nhập và đổi lại mật khẩu nếu cần.\n";
        sendEmail(to, "Thông tin tài khoản", content);
    }

    public void sendTemporaryPassword(String to, String password, String userName) {
        String content = "Xin chào " + userName + ",\n\n"
                + "Bạn vừa yêu cầu cấp lại mật khẩu.\n"
                + "Mật khẩu tạm thời mới của bạn là: " + password + "\n"
                + "Vui lòng đăng nhập lại bằng mật khẩu này.\n";
        sendEmail(to, "Mật khẩu tạm thời", content);
    }

    public void sendInterviewReminder(String to, String interviewerName, String title, String candidateName, String schedule) {
        String content = "Xin chào " + interviewerName + ",\n\n"
                + "Bạn có lịch phỏng vấn hôm nay.\n"
                + "Tiêu đề: " + title + "\n"
                + "Ứng viên: " + candidateName + "\n"
                + "Thời gian: " + schedule + "\n";
        sendEmail(to, "Interview reminder", content);
    }

    private void sendEmail(String to, String subject, String content) {
        MimeMessage message = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);

            javaMailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Không thể gửi email. Vui lòng kiểm tra cấu hình mail.", e);
        }
    }
}
