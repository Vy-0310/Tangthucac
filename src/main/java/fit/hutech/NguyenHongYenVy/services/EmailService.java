package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.entities.User;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    // Tự viết Constructor thay cho @RequiredArgsConstructor để tránh lỗi IntelliJ
    @Autowired
    public EmailService(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    // Hàm gửi email hóa đơn
    public void sendOrderConfirmationEmail(User user, Invoice invoice) {
        try {
            // Dùng MimeMessage để gửi được email có giao diện HTML
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Nạp dữ liệu (user, invoice) vào file HTML
            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("invoice", invoice);

            // Render giao diện HTML từ thư mục templates/email/order-confirmation.html
            String htmlContent = templateEngine.process("email/order-confirmation", context);

            // Ưu tiên gửi vào email, nếu không có thì dùng username
            String toEmail = (user.getEmail() != null && !user.getEmail().isEmpty()) ? user.getEmail() : user.getUsername();

            helper.setTo(toEmail);
            helper.setSubject("Xác nhận đơn hàng #" + invoice.getId() + " từ Bearbook");
            helper.setText(htmlContent, true); // true = bật chế độ HTML

            // Thực hiện gửi
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Lỗi khi gửi email hóa đơn: " + e.getMessage());
        }
    }
}