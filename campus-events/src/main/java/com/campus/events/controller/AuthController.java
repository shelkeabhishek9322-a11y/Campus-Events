package com.campus.events.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for authentication pages (login/logout).
 */
@Controller
@RequestMapping("/auth")
public class AuthController {

    /**
     * GET /auth/login
     * Shows the login form.
     * Spring Security handles the POST to /auth/login automatically.
     */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been logged out successfully.");
        }

        model.addAttribute("pageTitle", "Admin Login");
        return "auth/login";
    }
}
