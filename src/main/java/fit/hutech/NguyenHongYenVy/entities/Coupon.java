package fit.hutech.NguyenHongYenVy.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "coupons")
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // Ví dụ: GIAM20, SUMMER2024

    private Double discountValue; // Giá trị giảm (Ví dụ: 20.0 cho 20%)

    private String discountType; // "PERCENT" hoặc "FIXED_AMOUNT"

    private LocalDate expiryDate; // Ngày hết hạn

    private boolean active = true;
}