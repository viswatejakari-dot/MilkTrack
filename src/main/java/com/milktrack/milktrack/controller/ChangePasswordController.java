
package com.milktrack.milktrack.controller;

import com.milktrack.milktrack.service.ChangePasswordService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ChangePasswordController {

    private final ChangePasswordService changePasswordService;

    public ChangePasswordController(
            ChangePasswordService changePasswordService) {

        this.changePasswordService = changePasswordService;
    }

    // Open Change Password page
    @GetMapping("/change-password")
    public String showChangePasswordPage() {

        return "change-password";
    }

    // Process password change
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            changePasswordService.changePassword(
                    authentication.getName(),
                    currentPassword,
                    newPassword,
                    confirmPassword
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Password changed successfully!"
            );

            return "redirect:/change-password";

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/change-password";
        }
    }
}
