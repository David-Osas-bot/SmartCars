package com.smartcars.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Only shows the page; no profile data or logic lives here. */
@Controller
public class ProfilePageController {

    @GetMapping("/account/profile")
    public String page(Model model) {
        model.addAttribute("activePage", "Profile");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
        return "account/profile";
    }
}
