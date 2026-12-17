package com.smartcars.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * UI-only: the cart lives in the browser (cart-store.js / localStorage), so this controller
 * only serves the pages inside the account shell.
 * TODO: when the backend arrives, load the cart from a service scoped to the signed-in user.
 */
@Controller
@RequestMapping("/account")
public class CartController {

    private static final List<String> STATES = List.of(
            "Abia", "Adamawa", "Akwa Ibom", "Anambra", "Bauchi", "Bayelsa", "Benue", "Borno",
            "Cross River", "Delta", "Ebonyi", "Edo", "Ekiti", "Enugu", "FCT Abuja", "Gombe", "Imo",
            "Jigawa", "Kaduna", "Kano", "Katsina", "Kebbi", "Kogi", "Kwara", "Lagos", "Nasarawa",
            "Niger", "Ogun", "Ondo", "Osun", "Oyo", "Plateau", "Rivers", "Sokoto", "Taraba", "Yobe",
            "Zamfara");

    @GetMapping("/cart")
    public String cart(Model model) {
        shell(model);
        return "account/cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        shell(model);
        model.addAttribute("states", STATES);
        return "account/checkout";
    }

    /** Sidebar + topbar data. TODO: move to the @ControllerAdvice shared by every /account page. */
    private static void shell(Model model) {
        model.addAttribute("activePage", "Cart"); // checkout belongs to the Cart nav item
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
    }
}