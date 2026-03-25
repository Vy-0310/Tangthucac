package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Role;
import fit.hutech.NguyenHongYenVy.entities.User;
import fit.hutech.NguyenHongYenVy.repository.IRoleRepository;
import fit.hutech.NguyenHongYenVy.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IRoleRepository roleRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // Lấy thông tin từ Google
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // Dùng email làm username để kiểm tra trong Database
        User user = userRepository.findByUsername(email);

        if (user == null) {
            // Nếu chưa có tài khoản, tự động tạo mới
            user = new User();
            user.setUsername(email); // Dùng email làm tên đăng nhập
            user.setEmail(email);
            user.setName(name);

            // Tạo mật khẩu ngẫu nhiên vì đăng nhập Google không cần mật khẩu
            user.setPassword(UUID.randomUUID().toString());

            // Cấp quyền USER mặc định
            Role userRole = roleRepository.findByName("USER");
            if (userRole != null) {
                user.getRoles().add(userRole);
            }

            userRepository.save(user);
        }

        return oAuth2User;
    }
}