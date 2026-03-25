package fit.hutech.NguyenHongYenVy.controllers;

import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IInvoiceRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IInvoiceRepository invoiceRepository;
    private final IUserRepository userRepository;

    @GetMapping
    public String listOrders(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        String username = principal.getName();

        // XỬ LÝ ĐĂNG NHẬP GOOGLE: Lấy email thay vì mã ID số định danh
        if (principal instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) principal;
            username = oauthToken.getPrincipal().getAttribute("email");
        }

        // Lấy thông tin user đang đăng nhập
        User user = userRepository.findByUsername(username);

        // Kiểm tra quyền Admin
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));

        List<Invoice> invoices;
        if (isAdmin) {
            // Admin xem tất cả đơn hàng trên hệ thống
            invoices = invoiceRepository.findAllByOrderByInvoiceDateDesc();
        } else {
            // User chỉ xem đơn hàng của chính mình
            invoices = invoiceRepository.findByUserOrderByInvoiceDateDesc(user);
        }

        // Truyền dữ liệu sang giao diện
        model.addAttribute("invoices", invoices);
        model.addAttribute("isAdmin", isAdmin);

        // Trả về giao diện lịch sử đơn hàng
        return "cart/order-history";
    }

    // TÍNH NĂNG 1: Cập nhật tiến độ giao hàng (Dành cho Admin - Nếu muốn bấm chuyển tay)
    @PostMapping("/update-status/{id}")
    public String updateOrderStatus(@PathVariable("id") Long id) {
        Invoice invoice = invoiceRepository.findById(id).orElse(null);
        if (invoice != null) {
            // Khởi tạo trạng thái mặc định nếu là đơn hàng cũ (chưa có status)
            if (invoice.getStatus() == null) {
                invoice.setStatus(0);
            }

            // Tăng trạng thái lên 1 bước (Tối đa là 3 - Đã giao thành công)
            if (invoice.getStatus() < 3) {
                invoice.setStatus(invoice.getStatus() + 1);
            }

            // Lưu lại vào Database
            invoiceRepository.save(invoice);
        }

        // Cập nhật xong thì load lại trang danh sách đơn hàng
        return "redirect:/orders";
    }

    // TÍNH NĂNG 2 (MỚI THÊM): Dành cho Khách hàng bấm Xác nhận đã nhận ấn phẩm
    @PostMapping("/confirm-receipt/{id}")
    public String confirmReceipt(@PathVariable("id") Long id) {
        Invoice invoice = invoiceRepository.findById(id).orElse(null);

        // Chỉ cho phép xác nhận khi đơn đang ở bước "Đang giao" (status == 2)
        if (invoice != null && invoice.getStatus() != null && invoice.getStatus() == 2) {
            invoice.setStatus(3); // Chuyển trạng thái sang Hoàn tất (3)
            invoiceRepository.save(invoice);
        }

        return "redirect:/orders";
    }
}