package fit.hutech.NguyenHongYenVy.repository;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IReviewRepository extends JpaRepository<Review, Long> {
    // Lấy tất cả đánh giá của 1 cuốn sách, xếp mới nhất lên đầu
    List<Review> findByBookOrderByCreatedAtDesc(Book book);
}