package fit.hutech.NguyenHongYenVy.controllers;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IInvoiceRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import fit.hutech.NguyenHongYenVy.services.BookService;
import fit.hutech.NguyenHongYenVy.services.CartService;
import fit.hutech.NguyenHongYenVy.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BookService bookService;
    private final EmailService emailService; // Tiêm EmailService để gửi mail
    private final IUserRepository userRepository; // Cần dùng để lấy thông tin User
    private final IInvoiceRepository invoiceRepository; // Cần dùng để lấy Invoice vừa tạo

    // 1. HIỂN THỊ GIỎ HÀNG
    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        model.addAttribute("discountAmount", cartService.getDiscountAmount());
        model.addAttribute("finalPrice", cartService.getFinalPrice());
        model.addAttribute("appliedCouponCode", cartService.getAppliedCouponCode());

        return "cart/cart";
    }

    // 2. XỬ LÝ MÃ GIẢM GIÁ
    @PostMapping("/apply-coupon")
    public String applyCoupon(@RequestParam("couponCode") String couponCode, RedirectAttributes redirectAttributes) {
        cartService.applyCoupon(couponCode);

        if (cartService.getDiscountAmount() > 0) {
            redirectAttributes.addFlashAttribute("successMessage", "Áp dụng mã ưu đãi thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã không hợp lệ hoặc đã hết hạn!");
            cartService.applyCoupon(null);
        }

        return "redirect:/cart";
    }

    @PostMapping("/add/{id}")
    @ResponseBody
    public ResponseEntity<Integer> addToCart(@PathVariable("id") Long id) {
        Book book = bookService.getBookById(id);
        if (book != null) {
            cartService.addToCart(book);
        }
        return ResponseEntity.ok(cartService.getTotalItems());
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") Long id) {
        cartService.removeFromCart(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    // 3. XỬ LÝ THANH TOÁN VÀ GỬI EMAIL HÓA ĐƠN
    @GetMapping("/checkout")
    public String processCheckout(Model model, Principal principal) {
        double tongTien = cartService.getFinalPrice();
        model.addAttribute("totalPrice", tongTien);

        if (principal != null) {
            String username = principal.getName();

            // Xử lý đăng nhập Google
            if (principal instanceof OAuth2AuthenticationToken) {
                OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) principal;
                username = oauthToken.getPrincipal().getAttribute("email");
            }

            // A. LƯU ĐƠN HÀNG VÀO DATABASE
            cartService.saveCartToDatabase(username);

            // B. TỰ ĐỘNG GỬI EMAIL THÔNG TIN HÓA ĐƠN
            try {
                // Lấy thông tin User và đơn hàng vừa được tạo xong
                User user = userRepository.findByUsername(username);
                // Tìm hóa đơn mới nhất của user này dựa trên ngày tạo
                Invoice latestInvoice = invoiceRepository.findFirstByUserOrderByInvoiceDateDesc(user);

                if (latestInvoice != null) {
                    emailService.sendOrderConfirmationEmail(user, latestInvoice); // Lệnh thực hiện gửi mail
                }
            } catch (Exception e) {
                System.err.println("Không thể gửi mail hóa đơn: " + e.getMessage());
            }
        }
        return "cart/checkout";
    }

    @GetMapping("/inc/{id}")
    public String increaseQuantity(@PathVariable("id") Long id) {
        cartService.increaseQuantity(id);
        return "redirect:/cart";
    }

    @GetMapping("/dec/{id}")
    public String decreaseQuantity(@PathVariable("id") Long id) {
        cartService.decreaseQuantity(id);
        return "redirect:/cart";
    }
}