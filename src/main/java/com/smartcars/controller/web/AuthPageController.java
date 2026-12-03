package com.smartcars.controller.web; // change this to match your project's package

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Serves the sign in / sign up pages.
 * Place under src/main/java next to SmartcarsApplication (any sub-package works).
 *
 * The forms POST to /auth/sign-in and /auth/sign-up. Those handlers come with the
 * security setup (Spring Security form login + a sign-up endpoint), not with this class.
 */
@Controller
@RequestMapping("/auth")
public class AuthPageController {

    @GetMapping("/signin")
    public String signIn(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", sanitizeNext(next));
        return "auth/signin";
    }

    @GetMapping("/signup")
    public String signUp(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", sanitizeNext(next));
        return "auth/signup";
    }

    @GetMapping("/account/overview")
    public String customerDashboard() {
        return "account/overview";
    }

    /**
     * Only same-site paths such as "/cars/3" are allowed as a post-login destination.
     * Anything else ("https://evil.com", "//evil.com", "/\evil.com") becomes null,
     * otherwise the sign-in page could be used to bounce people to another site (open redirect).
     * Reuse this check on the POST side before redirecting.
     */
    public static String sanitizeNext(String next) {
        if (next == null || next.isBlank()) {
            return null;
        }
        boolean sameSitePath = next.startsWith("/")
                && !next.startsWith("//")
                && !next.contains("\\")
                && !next.contains("\r")
                && !next.contains("\n");
        return sameSitePath ? next : null;
    }
}