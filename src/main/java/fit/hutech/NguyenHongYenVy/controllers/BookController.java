package fit.hutech.NguyenHongYenVy.controllers;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.entities.Review;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IInvoiceRepository;
import fit.hutech.NguyenHongYenVy.repository.IReviewRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import fit.hutech.NguyenHongYenVy.services.BookService;
import fit.hutech.NguyenHongYenVy.services.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CartService cartService;
    private final IReviewRepository reviewRepository;
    private final IUserRepository userRepository;
    private final IInvoiceRepository invoiceRepository;

    // HIỂN THỊ DANH SÁCH SÁCH (CÓ PHÂN TRANG & TÌM KIẾM)
    @GetMapping
    public String showAllBooks(Model model,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "category", required = false) String category,
                               @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
                               Principal principal) {
        int pageSize = 8;
        Page<Book> page;

        if (category != null && !category.isEmpty()) {
            page = bookService.getBooksByCategoryPaginated(category, pageNo, pageSize);
        } else if (keyword != null && !keyword.isEmpty()) {
            page = bookService.searchBooksPaginated(keyword, pageNo, pageSize);
        } else {
            page = bookService.getAllBooksPaginated(pageNo, pageSize);
        }

        model.addAttribute("books", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentCategory", category);
        model.addAttribute("totalCartItems", cartService.getTotalItems());

        if (principal != null) {
            model.addAttribute("username", principal.getName());
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getAuthorities() != null) {
                boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
                model.addAttribute("isAdmin", isAdmin);
            }
        }
        return "book/list";
    }

    // CHI TIẾT SÁCH & HIỂN THỊ ĐÁNH GIÁ
    @GetMapping("/detail/{id}")
    public String showBookDetail(@PathVariable("id") Long id, Model model, Principal principal) {
        Book book = bookService.getBookById(id);
        if (book == null) return "redirect:/books";

        // 1. Lấy danh sách đánh giá & tính trung bình sao
        List<Review> reviews = reviewRepository.findByBookOrderByCreatedAtDesc(book);
        double avgRating = reviews.isEmpty() ? 0.0 : reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);

        model.addAttribute("book", book);
        model.addAttribute("totalCartItems", cartService.getTotalItems());
        model.addAttribute("reviews", reviews);
        model.addAttribute("avgRating", avgRating);

        // 2. Kiểm tra xem User này có được quyền đánh giá không (Đã mua + Đã nhận hàng)
        boolean canReview = false;
        if (principal != null) {
            String username = principal.getName();
            if (principal instanceof OAuth2AuthenticationToken) {
                username = ((OAuth2AuthenticationToken) principal).getPrincipal().getAttribute("email");
            }
            User user = userRepository.findByUsername(username);
            if (user != null) {
                canReview = invoiceRepository.hasUserPurchasedBook(user, book);
            }
        }
        model.addAttribute("canReview", canReview);

        return "book/detail";
    }

    // API NHẬN DATA ĐÁNH GIÁ TỪ USER
    @PostMapping("/review")
    public String addReview(@RequestParam("bookId") Long bookId,
                            @RequestParam("rating") int rating,
                            @RequestParam("comment") String comment,
                            Principal principal) {
        if (principal == null) return "redirect:/login";

        String username = principal.getName();
        if (principal instanceof OAuth2AuthenticationToken) {
            username = ((OAuth2AuthenticationToken) principal).getPrincipal().getAttribute("email");
        }
        User user = userRepository.findByUsername(username);
        Book book = bookService.getBookById(bookId);

        // Bảo mật 2 lớp: Chặn nếu ai đó cố tình gửi request ảo khi chưa mua hàng
        if (user != null && book != null && invoiceRepository.hasUserPurchasedBook(user, book)) {
            Review review = new Review();
            review.setBook(book);
            review.setUser(user);
            review.setRating(rating);
            review.setComment(comment);
            review.setCreatedAt(new Date());
            reviewRepository.save(review);
        }

        return "redirect:/books/detail/" + bookId;
    }

    // CHỨC NĂNG THÊM MỚI
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult,
                          @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (bindingResult.hasErrors()) return "book/add";
        handleImageProcessing(book, imageFile);
        bookService.addBook(book);
        return "redirect:/books";
    }

    // CHỨC NĂNG CHỈNH SỬA
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book == null) return "redirect:/books";
        model.addAttribute("book", book);
        return "book/edit";
    }

    @PostMapping("/edit")
    public String editBook(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (bindingResult.hasErrors()) return "book/edit";
        handleImageProcessing(book, imageFile);
        bookService.updateBook(book);
        return "redirect:/books";
    }

    // CHỨC NĂNG XÓA
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable("id") Long id) {
        bookService.deleteBookById(id);
        return "redirect:/books";
    }

    // HÀM PHỤ XỬ LÝ ẢNH (CHUYỂN SANG BASE64)
    private void handleImageProcessing(Book book, MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String base64Image = Base64.getEncoder().encodeToString(imageFile.getBytes());
                book.setImageUrl("data:" + imageFile.getContentType() + ";base64," + base64Image);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}