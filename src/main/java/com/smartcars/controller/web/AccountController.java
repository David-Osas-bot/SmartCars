package com.smartcars.controller.web;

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

    // View models: the templates read these by property name
    record UserView(String fullName, String firstName, String initials, String role) {}
    record StatsView(int activeOrders, int completedOrders, int pendingPayments, int savedCars) {}
    record OrderView(String reference, String carName, String imageUrl, LocalDate orderedAt,
                     String status, int step, long price) {}
    /** badge, oldPrice: nullable. status values elsewhere: IN_TRANSIT | DELIVERED | PENDING | CANCELLED */
    record CarView(long id, String slug, String name, String brand, int year, String trim,
                   String imageUrl, double rating, int reviewCount, String mileage, String fuel,
                   String transmission, long price, Long oldPrice, String location, String badge,
                   boolean saved, boolean comparing) {}

    @GetMapping({"/account/overview"})
    public String overview(Model model) {
        // TODO: replace the sample data below with real services (current user, orders, catalogue)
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
                new OrderView("SC-245330", "Tesla Model S Plaid", null, null, "PENDING", 0, 152_900_000L),
                new OrderView("SC-243015", "Ford F-150 Raptor", null, null, "CANCELLED", 0, 106_137_500L)));

        model.addAttribute("recentlyViewed", List.of(
                car(11, "bmw-m8-competition-convertible", "BMW M8 Competition Convertible", "BMW", 2023, "M8 Competition", 158_000_000L, null, null, false),
                car(12, "tesla-model-s-plaid", "Tesla Model S Plaid", "Tesla", 2023, "Plaid", 142_000_000L, null, null, false),
                car(13, "range-rover-autobiography", "Range Rover Autobiography", "Land Rover", 2024, "Autobiography", 245_000_000L, null, null, false)));

        model.addAttribute("recommendedCars", List.of(
                car(1, "mercedes-benz-s-580-2024", "Mercedes-Benz S 580", "Mercedes-Benz", 2024, "S 580 4MATIC", 185_000_000L, null, "Best seller", false),
                car(2, "porsche-911-carrera-s-2023", "Porsche 911 Carrera S", "Porsche", 2023, "911 Carrera S", 168_500_000L, 179_000_000L, "Price drop", true),
                car(3, "toyota-land-cruiser-300-2024", "Toyota Land Cruiser 300", "Toyota", 2024, "Land Cruiser VX", 128_000_000L, null, "Best seller", false)));

        return "account/overview";
    }

    /** Sample-data helper; delete once cars come from the database. */
    private static CarView car(long id, String slug, String name, String brand, int year, String trim,
                               long price, Long oldPrice, String badge, boolean comparing) {
        return new CarView(id, slug, name, brand, year, trim, "/images/cars/" + slug + ".jpg",
                4.8, 48, "1,200 km", "Petrol", "Automatic", price, oldPrice, "Lagos", badge, false, comparing);
    }

    private static String greeting() {
        int hour = LocalTime.now(LAGOS).getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }
}