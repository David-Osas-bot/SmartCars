package com.smartcars.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/account")
public class CartController {

    @GetMapping("/cart")
    public String cart() {
        return "freemarker/pages/cart";
    }

    @GetMapping("/checkout")
    public String checkout() {
        return "freemarker/pages/checkout";
    }
}