package fit.hutech.NguyenHongYenVy.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_date")
    private Date invoiceDate = new Date();

    @Column(name = "total")
    private Double total;

    // QUAN TRỌNG: Thêm trường này để lưu số tiền được giảm khi áp mã (Mặc định là 0.0 nếu không có mã)
    @Column(name = "discount_amount")
    private Double discountAmount = 0.0;

    @Column(name = "status", columnDefinition = "integer default 0")
    private Integer status = 0;

    // Thay đổi FetchType.LAZY thành EAGER để luôn tải thông tin người dùng kèm theo hóa đơn
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    // QUAN TRỌNG: Thêm fetch = FetchType.EAGER để tải toàn bộ danh sách sách khi lấy hóa đơn
    // Điều này giúp vòng lặp th:each="item : ${invoice.itemInvoices}" trong HTML hoạt động được
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ItemInvoice> itemInvoices = new ArrayList<>();
}