package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.entities.ItemInvoice;
import fit.hutech.NguyenHongYenVy.models.CartItem;
import fit.hutech.NguyenHongYenVy.repository.ICouponRepository;
import fit.hutech.NguyenHongYenVy.repository.IInvoiceRepository;
import fit.hutech.NguyenHongYenVy.repository.IItemInvoiceRepository;
import fit.hutech.NguyenHongYenVy.repository.IBookRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@SessionScope
public class CartService {

    private List<CartItem> cartItems = new ArrayList<>();
    private String appliedCouponCode = null; // Biến lưu mã giảm giá đang được áp dụng

    @Autowired
    private IInvoiceRepository invoiceRepository;

    @Autowired
    private IItemInvoiceRepository itemInvoiceRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IBookRepository bookRepository;

    @Autowired
    private ICouponRepository couponRepository;

    // ===== CÁC HÀM XỬ LÝ GIỎ HÀNG CƠ BẢN =====
    public void addToCart(Book book) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(book.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        CartItem newItem = new CartItem();
        newItem.setBookId(book.getId());
        newItem.setTitle(book.getTitle());
        newItem.setPrice(book.getPrice());
        newItem.setImageUrl(book.getImageUrl());
        newItem.setQuantity(1);
        cartItems.add(newItem);
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void removeFromCart(Long id) {
        cartItems.removeIf(item -> item.getBookId().equals(id));
    }

    public void clearCart() {
        cartItems.clear();
        this.appliedCouponCode = null; // Xóa luôn mã giảm giá khi làm trống giỏ hàng
    }

    public int getTotalItems() {
        return cartItems.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public double getTotalPrice() {
        return cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }

    // ===== CÁC HÀM XỬ LÝ MÃ GIẢM GIÁ =====

    public void applyCoupon(String code) {
        this.appliedCouponCode = code;
    }

    public String getAppliedCouponCode() {
        return appliedCouponCode;
    }

    // Tính số tiền được giảm
    public double getDiscountAmount() {
        if (appliedCouponCode == null || appliedCouponCode.trim().isEmpty()) {
            return 0.0;
        }

        return couponRepository.findByCodeAndActiveTrue(appliedCouponCode)
                .map(coupon -> {
                    // Kiểm tra ngày hết hạn
                    if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) {
                        return 0.0; // Mã đã hết hạn
                    }

                    double total = getTotalPrice();
                    if ("PERCENT".equals(coupon.getDiscountType())) {
                        return total * (coupon.getDiscountValue() / 100);
                    } else {
                        // Nếu là trừ tiền trực tiếp (FIXED), không cho phép trừ âm tiền tổng
                        return Math.min(coupon.getDiscountValue(), total);
                    }
                }).orElse(0.0);
    }

    // Tính giá tiền cuối cùng sau khi trừ mã giảm giá
    public double getFinalPrice() {
        return getTotalPrice() - getDiscountAmount();
    }

    // ===== HÀM LƯU ĐƠN HÀNG VÀO DATABASE =====
    @Transactional
    public void saveCartToDatabase(String principalName) {
        if (cartItems.isEmpty()) return;

        // 1. Tìm người dùng đang mua hàng
        fit.hutech.NguyenHongYenVy.entities.User user = userRepository.findByUsername(principalName);

        if (user == null) {
            System.out.println("⚠️ Lỗi: Không tìm thấy người dùng định danh là " + principalName);
            return;
        }

        // 2. Tạo hóa đơn mới
        Invoice invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setUser(user);

        // Lấy TỔNG TIỀN SAU KHI GIẢM GIÁ để lưu vào hóa đơn
        double finalTotal = getFinalPrice();
        invoice.setTotal(finalTotal);

        // QUAN TRỌNG: Lưu lại số tiền đã được giảm nhờ áp mã
        invoice.setDiscountAmount(getDiscountAmount());

        // Lưu hóa đơn lấy ID trước
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 3. Lưu chi tiết từng cuốn sách vào hóa đơn
        for (CartItem item : cartItems) {
            ItemInvoice itemInvoice = new ItemInvoice();
            itemInvoice.setQuantity(item.getQuantity());

            Book book = bookRepository.findById(item.getBookId()).orElse(null);
            itemInvoice.setBook(book);
            itemInvoice.setInvoice(savedInvoice);

            itemInvoiceRepository.save(itemInvoice);
        }

        // 4. Mua xong thì xóa sạch giỏ hàng trên giao diện (hàm clearCart đã bao gồm việc xóa cả mã giảm giá)
        clearCart();
    }

    // ===== HÀM TĂNG / GIẢM SỐ LƯỢNG =====
    public void increaseQuantity(Long bookId) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
    }

    public void decreaseQuantity(Long bookId) {
        for (CartItem item : cartItems) {
            if (item.getBookId().equals(bookId)) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(item);
                }
                return;
            }
        }
    }
}