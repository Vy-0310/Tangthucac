package fit.hutech.NguyenHongYenVy.controllers;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class SettingsController {

    private final IUserRepository userRepository;
    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    // Hàm phụ: Lấy thông tin User đang đăng nhập (Hỗ trợ cả Google Login)
    private User getLoggedInUser(Principal principal) {
        String username = principal.getName();
        if (principal instanceof OAuth2AuthenticationToken) {
            username = ((OAuth2AuthenticationToken) principal).getPrincipal().getAttribute("email");
        }
        return userRepository.findByUsername(username);
    }

    // 1. TRANG CÀI ĐẶT CHUNG (Hiển thị trạng thái bảo mật)
    @GetMapping("/settings")
    public String showSettings(Model model, Principal principal) {
        User user = getLoggedInUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("is2FAEnabled", user.getSecretKey() != null && !user.getSecretKey().isEmpty());
        return "user/settings";
    }

    // 2. TẠO MÃ QR ĐỂ KHÁCH HÀNG QUÉT VÀO APP
    @GetMapping("/settings/2fa/generate")
    public String generate2FA(Model model, Principal principal, HttpSession session) throws Exception {
        User user = getLoggedInUser(principal);

        // Tạo một khóa bí mật mới
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        String secret = key.getKey();
        session.setAttribute("TEMP_2FA_SECRET", secret); // Lưu tạm vào session chờ xác nhận

        // CẬP NHẬT: Chuẩn hóa URL cho Google Authenticator, loại bỏ ký tự đặc biệt gây lỗi
        String accountName = (user.getEmail() != null && !user.getEmail().isEmpty()) ? user.getEmail() : user.getUsername();
        String safeUsername = accountName.replaceAll("[^a-zA-Z0-9]", ""); // Chỉ giữ lại chữ và số
        if (safeUsername.isEmpty()) safeUsername = "KhachHang";

        String issuer = "Bearbook";

        // Cấu trúc chuẩn: otpauth://totp/Issuer:accountName?secret=...&issuer=...
        String qrUrl = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s", issuer, safeUsername, secret, issuer);

        // Tăng size mã QR lên 250x250 để điện thoại dễ lấy nét hơn
        String qrCodeImageUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" + java.net.URLEncoder.encode(qrUrl, "UTF-8");

        model.addAttribute("qrCodeImageUrl", qrCodeImageUrl);
        model.addAttribute("secretKey", secret);
        return "user/setup-2fa";
    }

    // 3. XÁC NHẬN MÃ TỪ APP ĐỂ BẬT TÍNH NĂNG (ĐÃ FIX LỖI SẬP WEB KHI NHẬP CHỮ)
    @PostMapping("/settings/2fa/confirm")
    public String confirm2FA(@RequestParam("code") String codeStr, Principal principal, HttpSession session, RedirectAttributes ra) {
        String tempSecret = (String) session.getAttribute("TEMP_2FA_SECRET");

        try {
            // Xóa khoảng trắng và ép sang kiểu số nguyên
            int code = Integer.parseInt(codeStr.trim().replaceAll("\\s+", ""));

            // Nếu mã nhập vào khớp với mã trên App
            if (tempSecret != null && gAuth.authorize(tempSecret, code)) {
                User user = getLoggedInUser(principal);
                user.setSecretKey(tempSecret);
                userRepository.save(user); // Lưu khóa bảo mật vào Database
                session.removeAttribute("TEMP_2FA_SECRET");
                return "redirect:/settings?success";
            }
        } catch (NumberFormatException e) {
            // Khách nhập chữ cái -> Bỏ qua lỗi sập web, nhảy xuống dưới báo lỗi
        }

        // Nếu nhập sai mã hoặc nhập chữ cái
        ra.addFlashAttribute("error", "Mã xác thực không hợp lệ. Vui lòng nhập đúng 6 số từ ứng dụng!");
        return "redirect:/settings/2fa/generate";
    }

    // 4. TẮT BẢO MẬT 2 LỚP
    @PostMapping("/settings/2fa/disable")
    public String disable2FA(Principal principal) {
        User user = getLoggedInUser(principal);
        user.setSecretKey(null); // Xóa khóa bảo mật khỏi Database
        userRepository.save(user);
        return "redirect:/settings";
    }

    // 5. HIỂN THỊ TRANG YÊU CẦU NHẬP MÃ LÚC ĐĂNG NHẬP
    @GetMapping("/verify-2fa")
    public String verify2FAPage() {
        return "user/verify-2fa";
    }

    // 6. KIỂM TRA MÃ LÚC ĐĂNG NHẬP (ĐÃ FIX LỖI SẬP WEB KHI NHẬP CHỮ)
    @PostMapping("/verify-2fa")
    public String verify2FALogin(@RequestParam("code") String codeStr, Principal principal, HttpSession session, RedirectAttributes ra) {
        User user = getLoggedInUser(principal);

        try {
            int code = Integer.parseInt(codeStr.trim().replaceAll("\\s+", ""));

            // Nếu mã 6 số nhập vào là chính xác
            if (user.getSecretKey() != null && gAuth.authorize(user.getSecretKey(), code)) {
                session.setAttribute("2FA_VERIFIED", true); // Cấp thẻ bài cho phép vào web
                return "redirect:/books";
            }
        } catch (NumberFormatException e) {
            // Xử lý lỗi nếu khách nhập chữ
        }

        // Nếu nhập sai
        ra.addFlashAttribute("error", "Mã xác thực không chính xác!");
        return "redirect:/verify-2fa";
    }
}