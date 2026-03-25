package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.repository.IBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final IBookRepository bookRepository;

    public List<Book> getAllBooks() {
        // Lấy danh sách những sách đang hiển thị (chưa bị xóa)
        return bookRepository.findByIsActiveTrue();
    }

    public void addBook(Book book) {
        book.setActive(true); // Đảm bảo sách mới thêm luôn hiển thị
        bookRepository.save(book);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    public void updateBook(Book book) {
        // Lấy sách gốc từ DB để giữ lại cờ isActive
        // (Tránh lỗi Spring Boot tự ép kiểu boolean về false khi không có input trong form HTML)
        Book existingBook = bookRepository.findById(book.getId()).orElse(null);
        if (existingBook != null) {
            book.setActive(existingBook.isActive());
        } else {
            book.setActive(true);
        }
        bookRepository.save(book);
    }

    // ĐÃ SỬA: Thay đổi từ Xóa cứng (Delete) sang Xóa mềm (Soft Delete)
    public void deleteBookById(Long id) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book != null) {
            book.setActive(false); // Chỉ ẩn sách đi, không xóa khỏi DB
            bookRepository.save(book);
        }
    }

    // ===== CÁC HÀM HỖ TRỢ PHÂN TRANG (Đã cập nhật chỉ lấy sách đang active) =====

    public Page<Book> getAllBooksPaginated(int pageNo, int pageSize) {
        return bookRepository.findByIsActiveTrue(PageRequest.of(pageNo - 1, pageSize));
    }

    public Page<Book> searchBooksPaginated(String keyword, int pageNo, int pageSize) {
        return bookRepository.searchBooks(keyword, PageRequest.of(pageNo - 1, pageSize));
    }

    public Page<Book> getBooksByCategoryPaginated(String category, int pageNo, int pageSize) {
        return bookRepository.findByCategoryAndIsActiveTrue(category, PageRequest.of(pageNo - 1, pageSize));
    }
}