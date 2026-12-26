package com.smartcars.payments;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * The current user's payments and saved cards.
 * TODO: sample data; replace with a repository filled from verified Paystack transactions.
 */
@Service
public class PaymentHistory {

    public record Payment(String reference, String car, LocalDate date, String method, long amount, String status) {}

    public record SavedCard(String brand, String last4, String holder, String expiry) {}

    private static final List<Payment> PAYMENTS = List.of(
            new Payment("PSK_5UMFY", "Lexus LX 600", LocalDate.of(2026, 11, 12), "Bank transfer", 163_650_000L, "PAID"),
            new Payment("PSK_5UQDZ", "Toyota Camry XSE", LocalDate.of(2026, 8, 3), "USSD", 41_637_500L, "PAID"),
            new Payment("PSK_5UYA1", "Tesla Model S Plaid", LocalDate.of(2026, 11, 16), "Card", 152_900_000L, "PENDING"),
            new Payment("PSK_5V663", "Ford F-150 Raptor", LocalDate.of(2026, 5, 21), "USSD", 106_137_500L, "REFUNDED"));

    public List<Payment> payments() { return PAYMENTS; }

    public List<SavedCard> cards() { return List.of(new SavedCard("VISA", "4081", "DAVID OSAS", "12/28")); }

    public Optional<Payment> find(String reference) {
        return PAYMENTS.stream().filter(p -> p.reference().equals(reference)).findFirst();
    }

    public long totalPaid() {
        return PAYMENTS.stream().filter(p -> p.status().equals("PAID")).mapToLong(Payment::amount).sum();
    }

    public long refunds() {
        return PAYMENTS.stream().filter(p -> p.status().equals("REFUNDED")).count();
    }
}
