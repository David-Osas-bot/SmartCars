package com.smartcars.controller.web;

import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartcars.browse.Wishlist;
import com.smartcars.payments.PaymentHistory;

@Controller
@RequestMapping("/account/payments")
public class PaymentsController {

    private final PaymentHistory history;
    private final Wishlist wishlist;

    public PaymentsController(PaymentHistory history, Wishlist wishlist) {
        this.history = history;
        this.wishlist = wishlist;
    }

    @GetMapping
    public String payments(Model model) {
        model.addAttribute("activePage", "Payments");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
        model.addAttribute("wishlistCount", wishlist.ids().size());

        model.addAttribute("payments", history.payments());
        model.addAttribute("cards", history.cards());
        model.addAttribute("totalPaid", history.totalPaid());
        model.addAttribute("refunds", history.refunds());
        return "account/payments";
    }

    /** Plain-text invoice for now. TODO: once there are real users, only return their own payments. */
    @GetMapping("/{reference}/invoice")
    public ResponseEntity<String> invoice(@PathVariable String reference) {
        return history.find(reference).map(p -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                                .filename("invoice-" + p.reference() + ".txt").build().toString())
                        .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                        .body("""
                                SmartCars invoice
                                Reference: %s
                                Car: %s
                                Date: %s
                                Method: %s
                                Amount: NGN %,d
                                Status: %s
                                """.formatted(p.reference(), p.car(), p.date(), p.method(), p.amount(), p.status())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
