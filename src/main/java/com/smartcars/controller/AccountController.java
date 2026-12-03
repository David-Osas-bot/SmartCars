package com.smartcars.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    private static final ZoneId LAGOS = ZoneId.of("Africa/Lagos");
    private static final List<String> TRACKING_STEPS =
            List.of("Confirmed", "Processing", "In Transit", "Delivered");

    // View models: the template reads these by property name
    record UserView(String fullName, String firstName, String initials, String role) {}
    record StatsView(int activeOrders, int completedOrders, int pendingPayments, int savedCars) {}
    record OrderView(String reference, String carName, String imageUrl, LocalDate orderedAt,
                     String status, int step, long price) {}

    @GetMapping({"/account", "/account/overview"})
    public String overview(Model model) {
        // TODO: replace the sample data below with real services (current user, order repository...)
        var tracked = new OrderView("SC-245102", "Lexus LX 600", "/images/categories/lexus-lx600.jpg",
                LocalDate.of(2026, 11, 12), "IN_TRANSIT", 2, 163_650_000L);

        model.addAttribute("activePage", "Overview");
        model.addAttribute("greeting", greeting());
        model.addAttribute("user", new UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
        model.addAttribute("stats", new StatsView(1, 1, 1, 0));
        model.addAttribute("trackingSteps", TRACKING_STEPS);
        model.addAttribute("trackedOrder", tracked);
        model.addAttribute("recentOrders", List.of(
                tracked,
                new OrderView("SC-244871", "Toyota Camry XSE", null, null, "DELIVERED", 3, 41_637_500L),
                new OrderView("SC-245330", "Tesla Model S Plaid", null, null, "PENDING", 0, 152_900_000L)));

        return "account/overview";
    }

    private static String greeting() {
        int hour = LocalTime.now(LAGOS).getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }
}