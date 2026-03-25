package fit.hutech.NguyenHongYenVy.repository;

import fit.hutech.NguyenHongYenVy.entities.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ICouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCodeAndActiveTrue(String code);
}