package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final BookingRepository bookings;
    private final PaymentTransactionRepository payments;
    private final CarRepository cars;
    private final TransactionHistoryService history;

    public AdminController(BookingRepository bookings, PaymentTransactionRepository payments,
                           CarRepository cars, TransactionHistoryService history) {
        this.bookings = bookings;
        this.payments = payments;
        this.cars = cars;
        this.history = history;
    }

    @GetMapping("/bookings")
    public String adminBookings(Model model) {
        model.addAttribute("bookings", bookings.findAll());
        return "admin-booking";
    }

    @PostMapping("/booking/status")
    public String updateBookingStatus(@RequestParam Long bookingId, @RequestParam String status) {
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if ("APPROVED".equals(status) || "REJECTED".equals(status)) {
            booking.setStatus(status);
            bookings.save(booking);
        }
        return "redirect:/admin/bookings";
    }

    @GetMapping("/transactions")
    public String adminTransactions(Model model) {
        model.addAttribute("transactions", history.entries(payments.findAll()));
        return "admin-transactions";
    }

    @GetMapping("/cars")
    public String manageCars(Model model) {
        model.addAttribute("cars", cars.findAllByOrderByIdAsc());
        return "admin-cars";
    }

    @PostMapping("/cars/price")
    public String updatePrice(@RequestParam Long carId, @RequestParam long dailyPrice, RedirectAttributes flash) {
        if (dailyPrice < 1 || dailyPrice > 1000000) {
            flash.addFlashAttribute("error", "Enter a daily price between ₹1 and ₹10,00,000.");
        } else {
            Car car = cars.findById(carId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            car.setDailyPrice(dailyPrice);
            cars.save(car);
            flash.addFlashAttribute("message", "Daily price updated.");
        }
        return "redirect:/admin/cars";
    }
}