package com.smartcars.browse;

import java.util.*;

import org.springframework.stereotype.Service;
import com.smartcars.browse.CarItem;

/**
 * Search over the car catalogue.
 * TODO: replace CARS with a repository query; keep search()'s signature so the controller does not change.
 */
@Service
public class CarCatalogue {

    public Optional<CarItem> findById(long id) {
        return CARS.stream().filter(c -> c.id() == id).findFirst();
    }

    public record SearchResult(List<CarItem> items, int total) {
        public boolean hasMore() { return items.size() < total; }
    }

    public SearchResult search(CarFilter f) {
        var matches = CARS.stream()
                .filter(car -> matches(car, f))
                .sorted(comparator(f.sort()))
                .toList();
        return new SearchResult(matches.stream().limit(f.limit()).toList(), matches.size());
    }

    public List<String> brands() {
        return CARS.stream().map(CarItem::brand).distinct().sorted().toList();
    }

    // ---- filtering & sorting ----

    private static boolean matches(CarItem c, CarFilter f) {
        return (f.category() == null || inCategory(c, f.category()))
                && (f.brand() == null || c.brand().equals(f.brand()))
                && (f.maxPrice() == null || c.price() <= f.maxPrice())
                && (f.yearFrom() == null || c.year() >= f.yearFrom())
                && (f.condition() == null || c.condition().equals(f.condition()))
                && (f.fuel() == null || c.fuel().equalsIgnoreCase(f.fuel()))
                && (f.transmission() == null || c.transmission().equalsIgnoreCase(f.transmission()))
                && (f.maxMileage() == null || c.mileageKm() <= f.maxMileage())
                && (f.location() == null || c.location().equals(f.location()))
                && (f.colour() == null || c.colour().equals(f.colour()));
    }

    /** "certified" backs the "Used & Certified" tab, so it covers every pre-owned car. */
    private static boolean inCategory(CarItem c, String category) {
        return "certified".equals(category) ? !"new".equals(c.condition()) : c.categories().contains(category);
    }

    private static Comparator<CarItem> comparator(String sort) {
        return switch (sort) {
            case "price-asc" -> Comparator.comparingLong(CarItem::price);
            case "price-desc" -> Comparator.comparingLong(CarItem::price).reversed();
            case "newest" -> Comparator.comparingInt(CarItem::year).reversed();
            case "mileage" -> Comparator.comparingInt(CarItem::mileageKm);
            default -> Comparator.comparingLong(CarItem::id); // "recommended"
        };
    }

    // ---- sample data (delete once cars come from the database) ----

    private static final List<CarItem> CARS = List.of(
            car(1,  "mercedes-benz-s-580-2024",          "Mercedes-Benz S 580",           "Mercedes-Benz", 2024, "S 580 4MATIC",        "sedan,luxury",      "new",       "Petrol",   "Automatic", "black",    "Lagos",         1_200, 185_000_000L, null,         4.8, 48, "Best seller"),
            car(2,  "range-rover-autobiography",         "Range Rover Autobiography",     "Range Rover",   2024, "Autobiography LWB",   "suv",               "new",       "Hybrid",   "Automatic", "black",    "Abuja",           800, 245_000_000L, null,         4.8, 36, "New arrival"),
            car(3,  "porsche-911-carrera-s-2023",        "Porsche 911 Carrera S",         "Porsche",       2023, "911 Carrera S",      "coupe",             "used",      "Petrol",   "Automatic", "grey",     "Lagos",         6_400, 168_500_000L, 179_000_000L, 4.8, 29, "Price drop"),
            car(4,  "tesla-model-s-plaid",               "Tesla Model S Plaid",           "Tesla",         2024, "Model S Plaid",      "electric,sedan",    "new",       "Electric", "Automatic", "grey",     "Lagos",           300, 142_000_000L, null,         4.9, 52, "New arrival"),
            car(5,  "toyota-land-cruiser-300-2024",      "Toyota Land Cruiser 300",       "Toyota",        2024, "Land Cruiser VX",    "suv",               "new",       "Diesel",   "Automatic", "black",    "Port Harcourt",     0, 128_000_000L, null,         4.9, 88, "Best seller"),
            car(6,  "ford-f-150-raptor",                 "Ford F-150 Raptor",             "Ford",          2023, "F-150 Raptor",       "pickup",            "used",      "Petrol",   "Automatic", "charcoal", "Abuja",         9_800,  98_500_000L, null,         4.7, 31, null),
            car(7,  "bmw-m8-competition-convertible",    "BMW M8 Competition Convertible","BMW",           2023, "M8 Competition",     "convertible,coupe", "certified", "Petrol",   "Automatic", "grey",     "Lagos",         4_200, 158_000_000L, null,         4.8, 17, "Certified"),
            car(8,  "lexus-lx-600",                      "Lexus LX 600",                  "Lexus",         2024, "LX 600 Ultra Luxury","suv",               "new",       "Petrol",   "Automatic", "black",    "Lagos",           500, 152_000_000L, null,         4.9, 40, null),
            car(9,  "aston-martin-db12",                 "Aston Martin DB12",             "Aston Martin",  2024, "DB12 Coupe",         "coupe,luxury",      "new",       "Petrol",   "Automatic", "black",    "Lagos",           150, 298_000_000L, null,         4.9,  8, "New arrival"),
            car(10, "toyota-camry-xse-2022",             "Toyota Camry XSE",              "Toyota",        2022, "Camry XSE",          "sedan",             "used",      "Petrol",   "Automatic", "silver",   "Lagos",        28_000,  41_637_500L, null,         4.6, 21, null),
            car(11, "honda-accord-hybrid-2022",          "Honda Accord Hybrid",           "Honda",         2022, "Accord Hybrid EX-L", "sedan",             "certified", "Hybrid",   "Automatic", "white",    "Ibadan",       18_500,  38_900_000L, null,         4.5, 14, "Certified"),
            car(12, "toyota-hilux-revo-2023",            "Toyota Hilux Revo",             "Toyota",        2023, "Hilux Revo 4x4",     "pickup",            "used",      "Diesel",   "Manual",    "silver",   "Kano",         12_000,  72_000_000L, null,         4.6, 19, null),
            car(13, "lexus-rx-350-2020",                 "Lexus RX 350",                  "Lexus",         2020, "RX 350 F Sport",     "suv",               "used",      "Petrol",   "Automatic", "white",    "Abuja",        41_000,  40_500_000L, null,         4.4, 26, null),
            car(14, "tesla-model-3-2022",                "Tesla Model 3",                 "Tesla",         2022, "Model 3 Long Range", "electric,sedan",    "certified", "Electric", "Automatic", "white",    "Lagos",        15_000,  55_000_000L, null,         4.7, 33, "Certified"),
            car(15, "hyundai-palisade-2023",             "Hyundai Palisade",              "Hyundai",       2023, "Palisade Calligraphy","suv",              "new",       "Petrol",   "Automatic", "black",    "Ibadan",            0,  62_000_000L, null,         4.5, 12, null)
    );

    private static CarItem car(long id, String slug, String name, String brand, int year, String trim,
                               String categories, String condition, String fuel, String transmission,
                               String colour, String location, int km, long price, Long oldPrice,
                               double rating, int reviews, String badge) {
        return new CarItem(id, slug, name, brand, year, trim, Set.copyOf(Arrays.asList(categories.split(","))),
                condition, fuel, transmission, colour, location, km, price, oldPrice,
                rating, reviews, badge, false, false);
    }
}