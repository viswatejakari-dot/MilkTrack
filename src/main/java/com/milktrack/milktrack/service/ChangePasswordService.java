
package com.milktrack.milktrack.service;

import com.milktrack.milktrack.entity.Admin;
import com.milktrack.milktrack.repository.AdminRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ChangePasswordService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public ChangePasswordService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void changePassword(
            String username,
            String currentPassword,
            String newPassword,
            String confirmPassword) {

        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Admin account not found"));

        if (!passwordEncoder.matches(
                currentPassword, admin.getPassword())) {

            throw new RuntimeException("Current password is incorrect");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException(
                    "New password must contain at least 8 characters");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new RuntimeException(
                    "New password and confirmation do not match");
        }

        if (passwordEncoder.matches(
                newPassword, admin.getPassword())) {

            throw new RuntimeException(
                    "New password must be different from current password");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));

        adminRepository.save(admin);
    }
}
