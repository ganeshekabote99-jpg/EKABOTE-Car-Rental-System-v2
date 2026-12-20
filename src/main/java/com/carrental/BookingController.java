package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.Set;
import java.util.UUID;

@Controller
public class BookingController {
    private final BookingRepository bookings;
    private final PaymentTransactionRepository payments;
    private final CarRepository cars;
    private final TransactionHistoryService history;

    public BookingController(BookingRepository bookings, PaymentTransactionRepository payments,
                             CarRepository cars, TransactionHistoryService history) {
        this.bookings = bookings;
        this.payments = payments;
        this.cars = cars;
        this.history = history;
    }

    @GetMapping("/my-bookings")
    public String myBookings(Authentication auth, Model model) {
        model.addAttribute("bookings", bookings.findByCustomerEmail(auth.getName()));
        return "my-bookings";
    }

    private Car requireCar(Long id) {
        return cars.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
    }

    @GetMapping("/book")
    public String bookCar(@RequestParam Long carId, Model model) {
        model.addAttribute("car", requireCar(carId));
        return "booking";
    }

    @PostMapping("/confirm-booking")
    public String confirmBooking(@RequestParam Long carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime pickupTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime returnTime,
            Authentication auth, Model model) {
        Car car = requireCar(carId);
        if (LocalDateTime.of(pickupDate, pickupTime).isBefore(LocalDateTime.now())
                || !LocalDateTime.of(returnDate, returnTime).isAfter(LocalDateTime.of(pickupDate, pickupTime))) {
            model.addAttribute("car", car);
            model.addAttribute("error", "Choose a future pickup and a return after pickup.");
            return "booking";
        }
        Booking booking = new Booking();
        booking.setCustomerEmail(auth.getName());
        booking.setCarName(car.getFullName());
        booking.setPickupDate(pickupDate);
        booking.setPickupTime(pickupTime);
        booking.setReturnDate(returnDate);
        booking.setReturnTime(returnTime);
        booking.setPricePerDay(car.getDailyPrice());
        booking.calculatePrice();
        bookings.save(booking);
        return "redirect:/booking-receipt/" + booking.getId();
    }

    @PostMapping("/cancel-booking")
    public String cancelBooking(@RequestParam Long id, Authentication auth) {
        Booking booking = bookings.findById(id).orElse(null);
        if (booking != null && booking.getCustomerEmail().equals(auth.getName())
                && "PENDING".equals(booking.getStatus())) {
            booking.setStatus("CANCELLED");
            bookings.save(booking);
        }
        return "redirect:/my-bookings";
    }

    // This local simulation never contacts a payment provider.
    @Transactional
    @PostMapping("/pay-booking")
    public String payBooking(@RequestParam Long bookingId, @RequestParam String paymentMethod, Authentication auth) {
        Booking booking = bookings.findLockedById(bookingId).orElse(null);
        if (booking == null || !booking.getCustomerEmail().equals(auth.getName())
                || "CANCELLED".equals(booking.getStatus())
                || !Set.of("UPI", "CARD", "CASH").contains(paymentMethod)) return "redirect:/my-bookings";
        if (payments.findFirstByBookingIdAndCustomerEmailOrderByTransactionDateDesc(bookingId, auth.getName()).isEmpty()) {
            PaymentTransaction transaction = new PaymentTransaction();
            transaction.setBookingId(bookingId);
            transaction.setTransactionId("EKB-" + UUID.randomUUID().toString().toUpperCase());
            transaction.setCustomerEmail(auth.getName());
            transaction.setAmount(booking.getTotalAmount());
            transaction.setPaymentMethod(paymentMethod);
            transaction.setStatus("DEMO_RECORDED");
            transaction.setTransactionDate(LocalDateTime.now());
            payments.save(transaction);
        }
        return "redirect:/booking-receipt/" + bookingId;
    }

    @GetMapping("/booking-receipt/{id}")
    public String bookingReceipt(@PathVariable Long id, Authentication auth, Model model) {
        Booking booking = bookings.findById(id).orElse(null);
        if (booking == null || !booking.getCustomerEmail().equals(auth.getName())) return "redirect:/my-bookings";
        model.addAttribute("booking", booking);
        model.addAttribute("transaction", payments.findFirstByBookingIdAndCustomerEmailOrderByTransactionDateDesc(id, auth.getName()).orElse(null));
        return "booking-receipt";
    }

    @GetMapping("/my-transactions")
    public String myTransactions(Authentication auth, Model model) {
        model.addAttribute("transactions", history.entries(payments.findByCustomerEmailOrderByTransactionDateDesc(auth.getName())));
        return "my-transactions";
    }
}