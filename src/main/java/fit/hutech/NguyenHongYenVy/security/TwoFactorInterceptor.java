package fit.hutech.NguyenHongYenVy.security;

import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.security.Principal;

@Component
public class TwoFactorInterceptor implements HandlerInterceptor {

    @Autowired
    private IUserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        // 1. Cho phép các trang công khai (đăng nhập, css, đăng ký...) đi qua mà không bị chặn
        if (uri.startsWith("/verify-2fa") || uri.startsWith("/login") || uri.startsWith("/logout")
                || uri.startsWith("/css") || uri.startsWith("/js") || uri.startsWith("/images")
                || uri.startsWith("/oauth2") || uri.startsWith("/register")) {
            return true;
        }

        Principal principal = request.getUserPrincipal();
        if (principal != null) {
            String username = principal.getName();
            // Xử lý lấy email nếu khách đăng nhập bằng tài khoản Google
            if (principal instanceof OAuth2AuthenticationToken) {
                username = ((OAuth2AuthenticationToken) principal).getPrincipal().getAttribute("email");
            }

            User user = userRepository.findByUsername(username);

            // 2. Nếu User CÓ BẬT 2FA (có lưu secretKey trong Database)
            if (user != null && user.getSecretKey() != null && !user.getSecretKey().isEmpty()) {
                // 3. Kiểm tra xem session đã đánh dấu "Đã nhập đúng mã 6 số" chưa?
                if (request.getSession().getAttribute("2FA_VERIFIED") == null) {
                    // Nếu chưa nhập mã -> Đá về trang yêu cầu nhập mã
                    response.sendRedirect("/verify-2fa");
                    return false;
                }
            }
        }
        return true; // Cho phép đi tiếp vào trang web
    }
}