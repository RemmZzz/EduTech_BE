package com.edutech.security;

import com.edutech.security.jwt.JwtAuthenticationFilter;
import com.edutech.security.oauth2.CustomOAuth2UserService;
import com.edutech.security.oauth2.OAuth2SuccessHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomUserDetailsService uds;
    private final CustomOAuth2UserService oAuth2UserService;
    private final OAuth2SuccessHandler successHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            CustomUserDetailsService uds,
            CustomOAuth2UserService oAuth2UserService,
            OAuth2SuccessHandler successHandler
    ) {
        this.jwtFilter = jwtFilter;
        this.uds = uds;
        this.oAuth2UserService = oAuth2UserService;
        this.successHandler = successHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(c -> c.disable())
                .httpBasic(c -> c.disable())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"JWT missing or invalid\"}");
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"Access denied\"}");
                        })
                )

                // ====================== AUTHZ MATRIX ======================
                .authorizeHttpRequests(auth -> auth
                        // Open/public infra
                        .requestMatchers(
                                "/auth/**", "/api/auth/**",     // login/register/refresh
                                "/error", "/actuator/health",
                                "/swagger-ui/**", "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/public/**").permitAll()

                        // -------- Tutors --------
                        // Public: search & view profile
                        .requestMatchers(HttpMethod.GET,
                                "/api/tutors/search",
                                "/api/tutors/*"
                        ).permitAll()
                        // Create/Update profile
                        .requestMatchers(HttpMethod.POST, "/api/tutors").hasAnyRole("TUTOR","ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/tutors/*").hasAnyRole("TUTOR","ADMIN")
                        // Approve/Hide
                        .requestMatchers(HttpMethod.POST,
                                "/api/tutors/*/approve",
                                "/api/tutors/*/hide"
                        ).hasRole("ADMIN")

                        // -------- Students --------
                        .requestMatchers("/api/students/me").authenticated()

                        // -------- Subjects --------
                        // Public list/detail
                        .requestMatchers(HttpMethod.GET, "/api/subjects", "/api/subjects/*").permitAll()
                        // Manage
                        .requestMatchers(HttpMethod.POST,   "/api/subjects").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/subjects/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/subjects/*").hasRole("ADMIN")

                        // -------- Users --------
                        .requestMatchers("/api/users/me").authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // -------- Courses --------
                        // Public read
                        .requestMatchers(HttpMethod.GET,
                                "/api/courses",
                                "/api/courses/*",
                                "/api/courses/*/lessons"
                        ).permitAll()
                        // Manage courses/lessons
                        .requestMatchers(HttpMethod.POST, "/api/courses/**").hasAnyRole("ADMIN","TUTOR")
                        .requestMatchers(HttpMethod.PUT,  "/api/courses/**").hasAnyRole("ADMIN","TUTOR")
                        .requestMatchers(HttpMethod.DELETE,"/api/courses/**").hasAnyRole("ADMIN","TUTOR")

                        // -------- Enrollments --------
                        .requestMatchers(HttpMethod.POST, "/api/courses/*/enroll").authenticated()
                        .requestMatchers(HttpMethod.GET,  "/api/enrollments/me").authenticated()

                        // -------- Schedules --------
                        .requestMatchers(HttpMethod.GET, "/api/tutors/*/schedules").permitAll()
                        .requestMatchers("/api/tutors/*/schedules/**").hasAnyRole("TUTOR","ADMIN")

                        // -------- Bookings --------
                        .requestMatchers("/api/bookings/**").authenticated()

                        // -------- Payments --------
                        .requestMatchers(HttpMethod.POST, "/api/payments/*/create").authenticated()
                        // callback từ cổng thanh toán (có thể GET/POST tuỳ provider) -> mở public
                        .requestMatchers("/api/payments/**/callback").permitAll()

                        // -------- Transactions --------
                        .requestMatchers(HttpMethod.GET, "/api/transactions/me").authenticated()
                        .requestMatchers("/api/transactions/**").hasRole("ADMIN")

                        // -------- Reviews --------
                        .requestMatchers(HttpMethod.GET, "/api/tutors/*/reviews").permitAll()
                        .requestMatchers("/api/tutors/*/reviews/**").authenticated()

                        // -------- AI Exercises --------
                        .requestMatchers("/api/ai/exercises/**").authenticated()
                        .requestMatchers("/api/ai/exercises/upload").authenticated()

                        // -------- AI Chat --------
                        .requestMatchers("/api/ai/sessions/**").authenticated()

                        // -------- Notifications --------
                        .requestMatchers("/api/notifications/**").authenticated()
                        .requestMatchers("/api/notifications/*/read").authenticated()

                        // -------- Admin --------
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // -------- Blogs & FAQs (public read) --------
                        .requestMatchers(HttpMethod.GET, "/api/blogs", "/api/blogs/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/faqs",  "/api/faqs/*").permitAll()
                        .requestMatchers("/api/blogs/**", "/api/faqs/**").hasRole("ADMIN")

                        // -------- Wishlist --------
                        .requestMatchers("/api/wishlist/**").authenticated()

                        // -------- Certificates --------
                        .requestMatchers("/api/certificates/me").authenticated()

                        // Anything else → must be authenticated
                        .anyRequest().authenticated()
                )
                // ====================== /AUTHZ MATRIX ======================

                .oauth2Login(o -> o
                        .userInfoEndpoint(ui -> ui.userService(oAuth2UserService))
                        .successHandler(successHandler)
                        .failureHandler((req, res, ex) -> {
                            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            res.setContentType("application/json;charset=UTF-8");
                            res.getWriter().write("{\"code\":\"OAUTH2_FAILED\",\"message\":\"OAuth2 authentication failed\"}");
                        })
                )
                .authenticationProvider(daoAuthProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // CORS cho FE
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        var cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization","Content-Type","Accept","Cache-Control"));
        cfg.setAllowCredentials(true);

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    @Bean
    public AuthenticationProvider daoAuthProvider() {
        var p = new DaoAuthenticationProvider();
        p.setUserDetailsService(uds);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
