package com.smartcars.controller.web;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartcars.browse.CarCatalogue;
import com.smartcars.browse.Wishlist;

@Controller
@RequestMapping("/account/wishlist")
public class AccountWishlistController {

    private final CarCatalogue catalogue;
    private final Wishlist wishlist;

    public AccountWishlistController(CarCatalogue catalogue, Wishlist wishlist) {
        this.catalogue = catalogue;
        this.wishlist = wishlist;
    }

    @GetMapping
    public String wishlist(Model model) {
        var cars = wishlist.ids().stream()
                .flatMap(id -> catalogue.findById(id).stream())
                .map(car -> car.withSaved(true))
                .toList();

        model.addAttribute("activePage", "Wishlist");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);
        model.addAttribute("wishlistCount", cars.size());
        model.addAttribute("cars", cars);
        return "account/wishlist";
    }

    @PostMapping("/{id}")
    public ResponseEntity<Void> save(@PathVariable long id) {
        if (catalogue.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        wishlist.add(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable long id) {
        wishlist.remove(id);
        return ResponseEntity.noContent().build();
    }
}
