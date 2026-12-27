package com.smartcars.controller.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcars.browse.CarCatalogue;
import com.smartcars.browse.CarFilter;
import com.smartcars.browse.Wishlist;
import com.smartcars.testdrive.TestDrives;

@Controller
@RequestMapping("/account/test-drives")
public class TestDrivesController {

    private static final List<String> TIMES = List.of("09:00", "10:30", "12:00", "13:30", "15:00", "16:30");

    private final TestDrives testDrives;
    private final CarCatalogue catalogue;
    private final Wishlist wishlist;

    public TestDrivesController(TestDrives testDrives, CarCatalogue catalogue, Wishlist wishlist) {
        this.testDrives = testDrives;
        this.catalogue = catalogue;
        this.wishlist = wishlist;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("activePage", "Test drives");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
        model.addAttribute("wishlistCount", wishlist.ids().size());

        model.addAttribute("bookings", testDrives.all());
        var everyCar = new CarFilter(null, null, null, null, null, null, null, null, null, null, null, 100);
        model.addAttribute("cars", catalogue.search(everyCar).items());
        model.addAttribute("times", TIMES);
        model.addAttribute("minDate", LocalDate.now().plusDays(1).toString());
        return "account/test-drives";
    }

    /** Books a new drive, or reschedules when `id` is sent. */
    @PostMapping
    public String save(@RequestParam(required = false) Long id, @RequestParam long carId,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam String time, RedirectAttributes redirect) {
        var car = catalogue.findById(carId);
        if (car.isEmpty() || !date.isAfter(LocalDate.now()) || !TIMES.contains(time)) {
            redirect.addFlashAttribute("error", "Choose a car, a future date and an available time.");
        } else if (id == null) {
            testDrives.book(carId, car.get().name(), date, time);
        } else {
            testDrives.reschedule(id, carId, car.get().name(), date, time);
        }
        return "redirect:/account/test-drives";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable long id) {
        testDrives.cancel(id);
        return "redirect:/account/test-drives";
    }
}
