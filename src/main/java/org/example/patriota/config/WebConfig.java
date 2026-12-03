package org.example.patriota.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AutorizacionInterceptor autorizacion;
    private final CsrfProtectionInterceptor csrf;
    public WebConfig(AutorizacionInterceptor autorizacion,CsrfProtectionInterceptor csrf){this.autorizacion=autorizacion;this.csrf=csrf;}
    @Override public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(csrf).addPathPatterns("/**").excludePathPatterns("/css/**","/img/**","/JavaScript/**","/webjars/**","/error");
        registry.addInterceptor(autorizacion).addPathPatterns("/**").excludePathPatterns("/css/**","/img/**","/JavaScript/**","/webjars/**","/error");
    }
}
