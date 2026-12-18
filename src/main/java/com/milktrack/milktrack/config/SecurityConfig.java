
package com.milktrack.milktrack.config;

import com.milktrack.milktrack.entity.Admin;
import com.milktrack.milktrack.repository.AdminRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${milktrack.admin.username}")
    private String adminUsername;

    @Value("${milktrack.admin.password}")
    private String adminPassword;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**")
                .permitAll()
                .anyRequest()
                .authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Load administrator credentials from MySQL
    @Bean
    public UserDetailsService userDetailsService(
            AdminRepository adminRepository) {

        return username -> {

            Admin admin = adminRepository.findByUsername(username)
                    .orElseThrow(() ->
                        new UsernameNotFoundException("Admin not found"));

            return User.withUsername(admin.getUsername())
                    .password(admin.getPassword())
                    .roles("ADMIN")
                    .build();
        };
    }

    // Create the initial admin account if it does not exist
    @Bean
    public CommandLineRunner initializeAdmin(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!adminRepository.existsByUsername(adminUsername)) {

                Admin admin = new Admin(
                        adminUsername,
                        passwordEncoder.encode(adminPassword)
                );

                adminRepository.save(admin);

                System.out.println("Initial admin account created successfully.");
            }
        };
    }
}
