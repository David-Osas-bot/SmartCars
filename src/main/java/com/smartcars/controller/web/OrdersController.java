package com.smartcars.controller.web;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * UI-only version: every order below is sample data so the pages can be built and styled first.
 * TODO: replace ORDERS with a service/repository call scoped to the signed-in user.
 */
@Controller
@RequestMapping("/account/orders")
public class OrdersController {

    // View models: the templates read these by property name
    record FilterTab(String label, String value, boolean active) {}
    record TrackingStep(String title, String description, LocalDateTime at, boolean done) {}
    record OrderView(String reference, String carName, String carSpec, String imageUrl, String status,
                     LocalDateTime orderedAt, String paymentMethod, String paymentReference,
                     String deliveryAddress, long total, long subtotal, long vat, boolean reorderable) {}

    // ---- Status rules ----
    private static final List<String> STATUSES =
            List.of("Pending", "Confirmed", "Processing", "In Transit", "Delivered", "Cancelled", "Refunded");
    /** Index of the last completed timeline milestone; cancelled/refunded stop at "Order placed". */
    private static final Map<String, Integer> TIMELINE_STEP = Map.of(
            "Pending", 0, "Confirmed", 1, "Processing", 2, "In Transit", 3,
            "Delivered", 4, "Cancelled", 0, "Refunded", 0);
    private static final List<String> REORDERABLE = List.of("Delivered", "Cancelled", "Refunded");

    // ---- Timeline copy (the first step's text is built per order, see trackingFor) ----
    private record StepText(String title, String description) {}
    private static final List<StepText> STEP_TEXT = List.of(
            new StepText("Order placed", null),
            new StepText("Confirmed", "Documents verified by SmartCars"),
            new StepText("Processing", "Final inspection and detailing"),
            new StepText("In transit", "On the truck with SmartCars Logistics"),
            new StepText("Delivered", "Handover and keys"));
    private static final int[] HOURS_AFTER_PLACED = {0, 5, 26, 50, 74};

    private static final double VAT_RATE = 0.075;
    private static final String ADDRESS = "22 Admiralty Way, Lekki Phase 1, Abuja";

    // ---- Sample data ----
    private static final List<OrderView> ORDERS = List.of(
            sample("SC-245102", "Lexus LX 600", "2024 • Obsidian Black • VIN W9KL5P5L4H6D514PN", "lexus-lx-600.jpg",
                    "In Transit", LocalDateTime.of(2026, 11, 12, 11, 20), "Bank transfer", "Ref PSK_5UMFY", 163_650_000L),
            sample("SC-244871", "Toyota Camry XSE", "2023 • Midnight Black", "toyota-camry-xse.jpg",
                    "Delivered", LocalDateTime.of(2026, 8, 3, 9, 15), "USSD", "Ref PSK_8KD2Q", 41_637_500L),
            sample("SC-245330", "Tesla Model S Plaid", "2024 • Stealth Grey", "tesla-model-s-plaid.jpg",
                    "Pending", LocalDateTime.of(2026, 11, 16, 14, 40), "Card", "Ref PSK_2LMN7", 152_900_000L),
            sample("SC-243015", "Ford F-150 Raptor", "2022 • Shadow Black", "ford-f-150-raptor.jpg",
                    "Cancelled", LocalDateTime.of(2026, 5, 21, 16, 5), "USSD", "Ref PSK_9QW4X", 118_400_000L));

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        Optional<String> selected = STATUSES.stream().filter(s -> slug(s).equalsIgnoreCase(status)).findFirst();

        var visible = ORDERS.stream()
                .filter(o -> selected.map(o.status()::equals).orElse(true))
                .sorted(Comparator.comparing(OrderView::orderedAt).reversed())
                .toList();

        shell(model);
        model.addAttribute("filters", filters(selected));
        model.addAttribute("orders", visible);
        model.addAttribute("emptyTitle", selected.map(s -> "No " + s.toLowerCase() + " orders").orElse("No orders yet"));
        return "account/orders";
    }

    @GetMapping("/{reference}")
    public String details(@PathVariable String reference, Model model) {
        var order = findOrFail(reference);

        shell(model);
        model.addAttribute("order", order);
        model.addAttribute("steps", trackingFor(order));
        return "account/order-details";
    }

    /** Plain link download: works without JS (orders.js only adds the toast). */
    @GetMapping("/{reference}/invoice")
    public ResponseEntity<byte[]> invoice(@PathVariable String reference) {
        var order = findOrFail(reference);
        var disposition = ContentDisposition.attachment()
                .filename(order.reference() + ".pdf", StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(new byte[0]); // TODO: generate the real PDF
    }

    @PostMapping("/{reference}/reorder")
    public String reorder(@PathVariable String reference) {
        var order = findOrFail(reference);
        if (!order.reorderable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only finished orders can be reordered");
        }
        // TODO: add the car to the cart
        return "redirect:/account/cart";
    }

    // ---- helpers ----

    private static OrderView findOrFail(String reference) {
        return ORDERS.stream().filter(o -> o.reference().equalsIgnoreCase(reference)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private static OrderView sample(String reference, String car, String spec, String image, String status,
                                    LocalDateTime placed, String method, String paymentRef, long total) {
        long vat = Math.round(total * VAT_RATE / (1 + VAT_RATE));
        return new OrderView(reference, car, spec, "/images/cars/" + image, status, placed, method, paymentRef,
                ADDRESS, total, total - vat, vat, REORDERABLE.contains(status));
    }

    /** "In Transit" -> "in-transit" (the value used in ?status=). */
    private static String slug(String label) {
        return label.toLowerCase().replace(' ', '-');
    }

    /** "All" first, then one pill per status. */
    private static List<FilterTab> filters(Optional<String> selected) {
        var tabs = new ArrayList<FilterTab>();
        tabs.add(new FilterTab("All", null, selected.isEmpty()));
        STATUSES.forEach(s -> tabs.add(new FilterTab(s, slug(s), selected.filter(s::equals).isPresent())));
        return tabs;
    }

    private static List<TrackingStep> trackingFor(OrderView order) {
        int reached = TIMELINE_STEP.get(order.status());
        var steps = new ArrayList<TrackingStep>();
        for (int i = 0; i < STEP_TEXT.size(); i++) {
            var text = STEP_TEXT.get(i);
            var description = i == 0 ? placedDescription(order) : text.description();
            var at = i <= reached ? order.orderedAt().plusHours(HOURS_AFTER_PLACED[i]) : null;
            steps.add(new TrackingStep(text.title(), description, at, i <= reached));
        }
        return steps;
    }

    private static String placedDescription(OrderView order) {
        return ("Pending".equals(order.status()) ? "Awaiting payment via " : "Payment paid via ")
                + order.paymentMethod();
    }

    /** Sidebar + topbar data. TODO: move to the @ControllerAdvice shared by every /account page. */
    private static void shell(Model model) {
        model.addAttribute("activePage", "Orders");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
    }
}