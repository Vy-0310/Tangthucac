package fit.hutech.NguyenHongYenVy.repository;

import fit.hutech.NguyenHongYenVy.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {

    // Lấy tất cả sách đang hoạt động (Không lấy sách đã xóa mềm)
    List<Book> findByIsActiveTrue();

    // Lọc danh mục có kèm Phân trang (Chỉ lấy sách đang hoạt động)
    Page<Book> findByCategoryAndIsActiveTrue(String category, Pageable pageable);

    // Lấy toàn bộ sách có kèm Phân trang (Chỉ lấy sách đang hoạt động)
    Page<Book> findByIsActiveTrue(Pageable pageable);

    // Tìm kiếm sách (Kết hợp tìm từ khóa và kiểm tra đang hoạt động)
    @Query("SELECT b FROM Book b WHERE b.isActive = true AND (LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);
}
