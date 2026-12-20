package com.carrental;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionHistoryService {
    private final BookingRepository bookings;
    public TransactionHistoryService(BookingRepository bookings) { this.bookings = bookings; }

    public record Entry(String transactionId, Long bookingId, String carName, double amount,
                        String paymentMethod, String status, java.time.LocalDateTime transactionDate,
                        String customerEmail) {}

    public List<Entry> entries(List<PaymentTransaction> transactions) {
        var ids = transactions.stream().map(PaymentTransaction::getBookingId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        var names = bookings.findAllById(ids).stream()
                .collect(Collectors.toMap(Booking::getId, b -> b.getCarName() == null ? "Car unavailable" : b.getCarName()));
        return transactions.stream().map(t -> new Entry(t.getTransactionId(), t.getBookingId(),
                names.getOrDefault(t.getBookingId(), "Booking unavailable"), t.getAmount(),
                t.getPaymentMethod(), "SUCCESS".equals(t.getStatus()) ? "Legacy SUCCESS (unverified)" : t.getStatus(),
                t.getTransactionDate(), t.getCustomerEmail())).toList();
    }
}