
package com.milktrack.milktrack.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminProfileController {

    @GetMapping("/profile")
    public String showProfile(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "username",
                authentication.getName()
        );

        return "profile";
    }
}
