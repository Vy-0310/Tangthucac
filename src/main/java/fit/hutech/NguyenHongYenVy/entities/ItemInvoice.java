package fit.hutech.NguyenHongYenVy.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "item_invoice")
public class ItemInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(name = "quantity")
    private int quantity;

    // Chi tiết này thuộc về cuốn sách nào?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", referencedColumnName = "id")
    private Book book;

    // Chi tiết này nằm trong hóa đơn nào?
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", referencedColumnName = "id")
    private Invoice invoice;
}