package fit.hutech.NguyenHongYenVy.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private TwoFactorInterceptor twoFactorInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Đăng ký người gác cổng vào hệ thống
        registry.addInterceptor(twoFactorInterceptor);
    }
}