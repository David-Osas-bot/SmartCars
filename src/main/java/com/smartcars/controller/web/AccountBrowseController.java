package com.smartcars.controller.web;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcars.browse.CarCatalogue;
import com.smartcars.browse.CarFilter;
import com.smartcars.browse.Wishlist;

@Controller
@RequestMapping("/account/browse")
public class AccountBrowseController {


    private static final long PRICE_CEILING = 300_000_000L; // slider max = "Any"
    private static final long PRICE_STEP = 5_000_000L;

    // View models: the templates read these by property name
    record Tab(String label, String value) {}
    record ActiveFilter(String label, String removeUrl) {}
    record Option(String value, String label, String swatch) {
        static Option of(String value, String label) { return new Option(value, label, null); }
    }
    record Facets(List<Option> categories, List<Option> brands, List<Option> years, List<Option> conditions,
                  List<Option> fuels, List<Option> transmissions, List<Option> mileages,
                  List<Option> locations, List<Option> colours, List<Option> sorts) {}

    // ---- Filter options (value = query-param value, label = what the user sees) ----
    private static final List<Tab> TABS = List.of(
            new Tab("All", null), new Tab("SUVs", "suv"), new Tab("Sedans", "sedan"), new Tab("Coupes", "coupe"),
            new Tab("Luxury", "luxury"), new Tab("Electric", "electric"), new Tab("Pickups", "pickup"),
            new Tab("Convertibles", "convertible"), new Tab("Used & Certified", "certified"));

    private static final List<Option> CATEGORIES = List.of(
            Option.of("suv", "SUV"), Option.of("sedan", "Sedan"), Option.of("coupe", "Coupe"),
            Option.of("luxury", "Luxury"), Option.of("electric", "Electric"), Option.of("pickup", "Pickup"),
            Option.of("convertible", "Convertible"), Option.of("certified", "Certified"));
    private static final List<Option> YEARS = List.of(
            Option.of("2024", "2024"), Option.of("2023", "2023"), Option.of("2022", "2022"), Option.of("2020", "2020"));
    private static final List<Option> CONDITIONS = List.of(
            Option.of("new", "New"), Option.of("used", "Used"), Option.of("certified", "Certified"));
    private static final List<Option> FUELS = List.of(
            Option.of("petrol", "Petrol"), Option.of("diesel", "Diesel"),
            Option.of("hybrid", "Hybrid"), Option.of("electric", "Electric"));
    private static final List<Option> TRANSMISSIONS = List.of(
            Option.of("automatic", "Automatic"), Option.of("manual", "Manual"));
    private static final List<Option> MILEAGES = List.of(
            Option.of("1000", "1,000"), Option.of("5000", "5,000"), Option.of("10000", "10,000"), Option.of("30000", "30,000"));
    private static final List<Option> LOCATIONS = List.of(
            Option.of("Lagos", "Lagos"), Option.of("Abuja", "Abuja"), Option.of("Port Harcourt", "Port Harcourt"),
            Option.of("Ibadan", "Ibadan"), Option.of("Kano", "Kano"));
    private static final List<Option> COLOURS = List.of(
            new Option("black", "Black", "#000000"), new Option("white", "White", "#ffffff"),
            new Option("grey", "Grey", "#737373"), new Option("silver", "Silver", "#bfbfbf"),
            new Option("charcoal", "Charcoal", "#333333"));
    private static final List<Option> SORTS = List.of(
            Option.of("recommended", "Sort: Recommended"), Option.of("price-asc", "Price: Low to high"),
            Option.of("price-desc", "Price: High to low"), Option.of("newest", "Newest first"),
            Option.of("mileage", "Lowest mileage"));

    private final CarCatalogue catalogue;
    private final Wishlist wishlist;

    public AccountBrowseController(CarCatalogue catalogue, Wishlist wishlist) {
        this.catalogue = catalogue;
        this.wishlist = wishlist;
    }

    @GetMapping
    public String browse(@ModelAttribute("f") CarFilter filter, Model model) {
        var result = catalogue.search(filter);

        // Shell (sidebar + topbar). TODO: move to a @ControllerAdvice shared by every /account page
        model.addAttribute("activePage", "Browse cars");
        model.addAttribute("user", new AccountController.UserView("David Osas", "David", "DO", "Customer"));
        model.addAttribute("unreadMessages", 2);
        model.addAttribute("unreadNotifications", 3);

        model.addAttribute("pageTitle", pageTitle(filter.category()));
        model.addAttribute("tabs", TABS);
        model.addAttribute("facets", facets());
        model.addAttribute("priceCeiling", PRICE_CEILING);
        model.addAttribute("priceStep", PRICE_STEP);
        model.addAttribute("activeFilters", activeFilters(filter));

        model.addAttribute("cars", result.items().stream()
        .map(c -> c.withSaved(wishlist.contains(c.id()))).toList());
        model.addAttribute("wishlistCount", wishlist.ids().size());
        model.addAttribute("total", result.total());
        model.addAttribute("hasMore", result.hasMore());
        model.addAttribute("loadMoreUrl", filter.url(null, filter.limit() + CarFilter.PAGE_SIZE));
        return "account/browse";
    }

    /** "Save search" button (see browse.js). The raw query string is what gets stored. */
    @PostMapping("/saved-searches")
    public ResponseEntity<Void> saveSearch(@RequestParam(defaultValue = "") String query) {
        // TODO: persist `query` for the current user
        return ResponseEntity.noContent().build();
    }

    // ---- helpers ----

    private Facets facets() {
        var brands = catalogue.brands().stream().map(b -> Option.of(b, b)).toList();
        return new Facets(CATEGORIES, brands, YEARS, CONDITIONS, FUELS, TRANSMISSIONS,
                MILEAGES, LOCATIONS, COLOURS, SORTS);
    }

    private static String pageTitle(String category) {
        if (category == null) return "All cars";
        return TABS.stream().filter(t -> Objects.equals(t.value(), category))
                .map(Tab::label).findFirst().orElse("All cars");
    }

    private static List<ActiveFilter> activeFilters(CarFilter f) {
        var chips = new ArrayList<ActiveFilter>();
        f.filterParams().forEach((param, value) ->
                chips.add(new ActiveFilter(chipLabel(param, value), f.url(param, null))));
        return chips;
    }

    private static String chipLabel(String param, Object value) {
        return switch (param) {
            case "category" -> labelOf(CATEGORIES, value);
            case "condition" -> labelOf(CONDITIONS, value);
            case "fuel" -> labelOf(FUELS, value);
            case "transmission" -> labelOf(TRANSMISSIONS, value);
            case "colour" -> labelOf(COLOURS, value);
            case "maxPrice" -> "Under ₦" + String.format("%,d", value);
            case "maxMileage" -> "Under " + String.format("%,d", value) + " km";
            case "yearFrom" -> value + "+";
            default -> String.valueOf(value); // brand, location
        };
    }

    private static String labelOf(List<Option> options, Object value) {
        return options.stream().filter(o -> o.value().equals(String.valueOf(value)))
                .map(Option::label).findFirst().orElse(String.valueOf(value));
    }
}