package com.smartcars.testdrive;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** Bookings for the current visitor. TODO: move to a database table keyed by user. */
@Component
@SessionScope
public class TestDrives {

    public record Booking(long id, long carId, String car, LocalDate date, String time, String location, String status) {}

    private static final String SHOWROOM = "SmartCars Victoria Island";
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public TestDrives() { // sample data
        add(3, "Porsche 911 Carrera S", LocalDate.now().plusDays(7), "10:30", "SCHEDULED");
        add(4, "Tesla Model S Plaid", LocalDate.now().plusDays(11), "15:00", "SCHEDULED");
        add(8, "Lexus LX 600", LocalDate.now().minusDays(60), "12:00", "COMPLETED");
    }

    private void add(long carId, String car, LocalDate date, String time, String status) {
        bookings.add(new Booking(nextId++, carId, car, date, time, SHOWROOM, status));
    }

    public synchronized List<Booking> all() {
        return bookings.stream().sorted(Comparator.comparing(Booking::date).reversed()).toList();
    }

    public synchronized void book(long carId, String car, LocalDate date, String time) {
        add(carId, car, date, time, "SCHEDULED");
    }

    public synchronized void reschedule(long id, long carId, String car, LocalDate date, String time) {
        bookings.replaceAll(b -> b.id() == id && b.status().equals("SCHEDULED")
                ? new Booking(id, carId, car, date, time, b.location(), b.status()) : b);
    }

    public synchronized void cancel(long id) {
        bookings.replaceAll(b -> b.id() == id && b.status().equals("SCHEDULED")
                ? new Booking(id, b.carId(), b.car(), b.date(), b.time(), b.location(), "CANCELLED") : b);
    }
}
