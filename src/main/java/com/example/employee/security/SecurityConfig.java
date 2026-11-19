
package com.example.employee.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // Encrypt passwords using BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Redirect users based on their role
    @Bean
    public AuthenticationSuccessHandler loginSuccessHandler() {

        return (request, response, authentication) -> {

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                response.sendRedirect("/admin.html");
            } else {
                response.sendRedirect("/user.html");
            }
        };
    }

    // Configure application security
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Public login and registration pages
                .requestMatchers(
                        "/login.html",
                        "/register.html",
                        "/register",
                        "/style.css",
                        "/script.js"
                ).permitAll()

                // Admin access
                .requestMatchers(
                        "/",
                        "/index.html",
                        "/admin.html",
                        "/api/admin-profile/**",
                        "/employees/**"
                ).hasRole("ADMIN")

                // User access
                .requestMatchers(
                        "/user.html",
                        "/api/my-profile/**"
                ).hasRole("USER")

                // H2 database console
                .requestMatchers("/h2-console/**").permitAll()

                .anyRequest().authenticated()
            )

            // Login configuration
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .successHandler(loginSuccessHandler())
                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout
                .logoutSuccessUrl("/login.html")
                .permitAll()
            )

            // Disable CSRF for this learning project
            // Allow H2 console frames
            .csrf(csrf -> csrf.disable())
            .headers(headers ->
                headers.frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }
}
