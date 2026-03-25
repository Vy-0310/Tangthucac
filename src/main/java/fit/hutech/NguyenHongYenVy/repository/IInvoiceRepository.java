package fit.hutech.NguyenHongYenVy.repository;

import fit.hutech.NguyenHongYenVy.entities.Book;
import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IInvoiceRepository extends JpaRepository<Invoice, Long> {

    // Lấy hóa đơn của 1 user cụ thể (sắp xếp mới nhất lên đầu)
    List<Invoice> findByUserUsernameOrderByInvoiceDateDesc(String username);

    // Lấy toàn bộ hóa đơn cho Admin (sắp xếp mới nhất lên đầu)
    List<Invoice> findAllByOrderByInvoiceDateDesc();

    // Lấy danh sách hóa đơn theo đối tượng User (sắp xếp mới nhất lên đầu)
    List<Invoice> findByUserOrderByInvoiceDateDesc(User user);

    // THÊM DÒNG NÀY: Để lấy đúng hóa đơn vừa mới đặt xong truyền vào Email
    Invoice findFirstByUserOrderByInvoiceDateDesc(User user);

    // Kiểm tra xem User đã mua cuốn sách này và đơn hàng đã Hoàn tất (status = 3) hay chưa
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END " +
            "FROM Invoice i JOIN i.itemInvoices item " +
            "WHERE i.user = :user AND i.status = 3 AND item.book = :book")
    boolean hasUserPurchasedBook(@Param("user") User user, @Param("book") Book book);
}