package com.smartcars.browse;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.util.UriComponentsBuilder;

/**
 * Everything the browse page can filter on, bound straight from the query string
 * (/account/browse?category=luxury&fuel=petrol&sort=price-asc&limit=18).
 * Blank values are normalised to null so the rest of the code only checks for null.
 */
public record CarFilter(String category, String brand, Long maxPrice, Integer yearFrom, String condition,
                        String fuel, String transmission, Integer maxMileage, String location,
                        String colour, String sort, Integer limit) {

    public static final int PAGE_SIZE = 9;
    private static final int MAX_LIMIT = 100;
    private static final String DEFAULT_SORT = "recommended";
    private static final String PATH = "/account/browse";

    public CarFilter {
        category = blankToNull(category);
        brand = blankToNull(brand);
        condition = blankToNull(condition);
        fuel = blankToNull(fuel);
        transmission = blankToNull(transmission);
        location = blankToNull(location);
        colour = blankToNull(colour);
        sort = (sort == null || sort.isBlank()) ? DEFAULT_SORT : sort;
        limit = (limit == null || limit < PAGE_SIZE) ? PAGE_SIZE : Math.min(limit, MAX_LIMIT);
    }

    /** Active filters only, keyed by query-parameter name, in sidebar order. */
    public Map<String, Object> filterParams() {
        var params = new LinkedHashMap<String, Object>();
        putIfPresent(params, "category", category);
        putIfPresent(params, "brand", brand);
        putIfPresent(params, "maxPrice", maxPrice);
        putIfPresent(params, "yearFrom", yearFrom);
        putIfPresent(params, "condition", condition);
        putIfPresent(params, "fuel", fuel);
        putIfPresent(params, "transmission", transmission);
        putIfPresent(params, "maxMileage", maxMileage);
        putIfPresent(params, "location", location);
        putIfPresent(params, "colour", colour);
        return params;
    }

    /**
     * Builds a browse URL for this filter.
     * @param without   a parameter to drop (used by the "remove filter" chips), or null
     * @param pageLimit how many cars to show (used by "Load more"), or null to leave it out
     */
    public String url(String without, Integer pageLimit) {
        var uri = UriComponentsBuilder.fromPath(PATH);
        filterParams().forEach((name, value) -> {
            if (!name.equals(without)) uri.queryParam(name, value);
        });
        if (!DEFAULT_SORT.equals(sort)) uri.queryParam("sort", sort);
        if (pageLimit != null) uri.queryParam("limit", pageLimit);
        return uri.build().encode().toUriString();
    }

    private static void putIfPresent(Map<String, Object> map, String key, Object value) {
        if (value != null) map.put(key, value);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}