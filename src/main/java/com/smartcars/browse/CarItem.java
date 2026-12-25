package com.smartcars.browse;

import java.util.Set;

/** One car in the catalogue. Templates read these by property name (and the two derived helpers below). */
public record CarItem(long id, String slug, String name, String brand, int year, String trim,
                      Set<String> categories, String condition, String fuel, String transmission,
                      String colour, String location, int mileageKm, long price, Long oldPrice,
                      double rating, int reviewCount, String badge, boolean saved, boolean comparing) {

    public CarItem withSaved(boolean value) {
        return new CarItem(id, slug, name, brand, year, trim, categories, condition, fuel, transmission,
                colour, location, mileageKm, price, oldPrice, rating, reviewCount, badge, value, comparing);
    }

    public String imageUrl() {
        return "/images/cars/" + slug + ".jpg";
    }

    public String mileageLabel() {
        return String.format("%,d km", mileageKm);
    }
}