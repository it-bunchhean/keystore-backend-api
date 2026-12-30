package com.it_chhean.ecommerce.rate_limit;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class RateLimitConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor interceptor;

    public RateLimitConfig(RateLimitInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // The servlet context path is /api/v1; Spring MVC interceptor patterns
        // are matched against controller paths without that context path.
        registry.addInterceptor(interceptor).addPathPatterns("/**");
    }
}
