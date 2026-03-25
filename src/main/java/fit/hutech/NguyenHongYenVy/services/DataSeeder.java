package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Coupon;
import fit.hutech.NguyenHongYenVy.entities.Role;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.ICouponRepository;
import fit.hutech.NguyenHongYenVy.repository.IRoleRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private IRoleRepository roleRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ICouponRepository couponRepository; // Thêm Repository cho Coupon

    @Override
    public void run(String... args) throws Exception {

        // 1. Kiểm tra và tạo quyền USER mặc định
        Role userRole = roleRepository.findByName("USER");
        if (userRole == null) {
            userRole = new Role();
            userRole.setName("USER");
            roleRepository.save(userRole);
        }

        // 2. Kiểm tra và tạo quyền ADMIN
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        if (adminRole == null) {
            adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);
        }

        // 3. Tự động tạo một tài khoản ADMIN mặc định (Nếu chưa có)
        User adminUser = userRepository.findByUsername("admin");
        if (adminUser == null) {
            adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("123456")); // Mật khẩu là 123456
            adminUser.setName("Quản Trị Viên");
            adminUser.setEmail("admin@bookbuy.vn");

            // Gán quyền ADMIN cho tài khoản này
            adminUser.getRoles().add(adminRole);
            userRepository.save(adminUser);

            System.out.println("✅ ĐÃ TẠO THÀNH CÔNG TÀI KHOẢN ADMIN (admin / 123456)");
        }

        // 4. Tạo mã giảm giá mẫu (Nếu chưa có)
        // 4. Tạo mã giảm giá cố định 10.000 VNĐ
        Coupon cp = couponRepository.findByCodeAndActiveTrue("GIAM10K").orElse(null);
        if (cp == null) {
            cp = new Coupon();
            cp.setCode("GIAM10K");
            cp.setDiscountValue(10000.0); // Trừ thẳng 10.000 VNĐ
            cp.setDiscountType("FIXED");  // Đổi thành "FIXED" thay vì "PERCENT"
            cp.setExpiryDate(LocalDate.now().plusYears(1));
            cp.setActive(true);
            couponRepository.save(cp);

            System.out.println("✅ ĐÃ TẠO MÃ GIẢM TIỀN MẶT: GIAM10K");
        }

            System.out.println("✅ ĐÃ TẠO MÃ GIẢM GIÁ MẪU: GIAM10");
        }
    }
