package com.edutech.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.web.cors.*;
import org.springframework.web.filter.CorsFilter;
import java.util.Arrays;

@Configuration
public class WebConfig {
    @Bean
    public CorsFilter corsFilter(@Value("${app.cors.allowed-origins}") String origins, @Value("${app.cors.allowed-methods}") String methods){
        CorsConfiguration cfg=new CorsConfiguration(); cfg.setAllowedOrigins(Arrays.asList(origins.split(","))); cfg.setAllowedMethods(Arrays.asList(methods.split(",")));
        cfg.addAllowedHeader("*"); cfg.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource src=new UrlBasedCorsConfigurationSource(); src.registerCorsConfiguration("/**", cfg); return new CorsFilter(src);
    }
}
