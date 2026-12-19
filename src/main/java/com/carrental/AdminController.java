package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BookingRepository bookingRepository;
    private final PaymentTransactionRepository paymentRepository;

    public AdminController(
            BookingRepository bookingRepository,
            PaymentTransactionRepository paymentRepository) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/bookings")
    public String adminBookings(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin-bookings";
    }

    @PostMapping("/booking/status")
    public String updateBookingStatus(
            @RequestParam Long bookingId,
            @RequestParam String status) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid booking"));

        if ("APPROVED".equals(status) || "REJECTED".equals(status)) {
            booking.setStatus(status);
            bookingRepository.save(booking);
        }

        return "redirect:/admin/bookings";
    }

    @GetMapping("/transactions")
    public String adminTransactions(Model model) {
        model.addAttribute("transactions", paymentRepository.findAll());
        return "admin-transactions";
    }
}