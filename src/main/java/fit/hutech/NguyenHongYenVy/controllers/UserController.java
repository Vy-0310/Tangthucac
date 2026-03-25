package fit.hutech.NguyenHongYenVy.controllers;

import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // MỞ TRANG DÙNG CHUNG (Mặc định hiện Đăng nhập)
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("user", new User()); // Bơm đối tượng rỗng cho form Đăng ký
        return "user/login";
    }

    // MỞ TRANG DÙNG CHUNG (Nhưng yêu cầu trượt sang Đăng ký)
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("registerMode", true); // Bật cờ để Javascript biết phải trượt sang Đăng ký
        return "user/login"; // Vẫn gọi chung 1 file HTML
    }

    // XỬ LÝ LƯU ĐĂNG KÝ
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("registerMode", true); // Lỗi thì giữ nguyên bên phần Đăng ký
            return "user/login";
        }
        userService.save(user);
        return "redirect:/login?success"; // Báo đăng ký thành công, quay về Đăng nhập
    }
}