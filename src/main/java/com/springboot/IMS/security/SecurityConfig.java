package com.springboot.IMS.security;


import com.springboot.IMS.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();//mã hoá mật khẩu
    }

    @Bean
    public AuthenticationProvider authenticationProvider(CustomUserDetailsService customUserDetailsService,
                                                         PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationProvider authenticationProvider) throws Exception {
        http.authenticationProvider(authenticationProvider)
                // Project hiện có nhiều form HTML cũ chưa chèn CSRF token đồng nhất,
                // nên tạm thời tắt CSRF để login và các form hiện tại hoạt động ổn định.
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/register/save",
                                "/forgot-password",
                                "/forgot-password2",
                                "/access-denied",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/style.css"
                        ).permitAll()
                        .requestMatchers("/home").authenticated()
                        .requestMatchers("/api/user/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/candidates/list", "/candidates/view/**").hasAnyRole("ADMIN", "MANAGER", "RECRUITER", "INTERVIEWER")
                        .requestMatchers("/candidates/**").hasAnyRole("ADMIN", "MANAGER", "RECRUITER")
                        .requestMatchers(HttpMethod.POST, "/interviewSchedule/*/submit-result").hasRole("INTERVIEWER")
                        .requestMatchers(HttpMethod.GET, "/view-interviewSchedule", "/search", "/interviewSchedule/view/**", "/interviewSchedule/calendar").hasAnyRole("ADMIN", "MANAGER", "RECRUITER", "INTERVIEWER")
                        .requestMatchers("/create-interviewSchedule", "/edit-interviewSchedule/**").hasAnyRole("ADMIN", "MANAGER", "RECRUITER")
                        .requestMatchers("/job", "/job/**").hasAnyRole("ADMIN", "MANAGER", "RECRUITER")
                        .requestMatchers(HttpMethod.GET, "/offers", "/offers/view/**", "/offers/export").hasAnyRole("ADMIN", "MANAGER", "RECRUITER")
                        .requestMatchers(HttpMethod.GET, "/offers/create", "/offers/candidate-details/**").hasRole("RECRUITER")
                        .requestMatchers(HttpMethod.POST, "/offers").hasRole("RECRUITER")
                        .requestMatchers(HttpMethod.POST, "/offers/*/approve", "/offers/*/reject").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(
                                "/interviewSchedule/**",
                                "/offers/**"
                        ).authenticated()
                        .requestMatchers(HttpMethod.POST, "/logout").authenticated()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception.accessDeniedPage("/access-denied"))
                .formLogin(form -> form
                        .loginPage("/login")
                        // Trường login đang dùng email nhưng vẫn giữ name="username"
                        // để tận dụng mặc định của Spring Security.
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/home", true)
                        .failureHandler((request, response, exception) -> {
                            if (exception instanceof DisabledException) {
                                response.sendRedirect("/login?disabled");
                                return;
                            }
                            response.sendRedirect("/login?error");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
