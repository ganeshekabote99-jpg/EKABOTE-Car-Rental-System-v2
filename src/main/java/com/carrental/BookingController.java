package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class BookingController {

    private final BookingRepository bookingRepository;
    private final PaymentTransactionRepository paymentRepository;

    public BookingController(
            BookingRepository bookingRepository,
            PaymentTransactionRepository paymentRepository) {

        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    // CUSTOMER BOOKINGS

    @GetMapping("/my-bookings")
    public String myBookings(Authentication authentication, Model model) {

        List<Booking> bookings =
                bookingRepository.findByCustomerEmail(authentication.getName());

        model.addAttribute("bookings", bookings);

        return "my-bookings";
    }

    // BOOK A CAR

    @GetMapping("/book")
    public String bookCar(
            @RequestParam("carName") String carName,
            Model model) {

        model.addAttribute("carName", carName);

        return "booking";
    }

    // CONFIRM BOOKING AND CALCULATE PRICE

    @PostMapping("/confirm-booking")
    public String confirmBooking(
            @RequestParam String carName,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate pickupDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime pickupTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate returnDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime returnTime,

            Authentication authentication,
            Model model) {

        LocalDate today = LocalDate.now();

        boolean invalidPickup = pickupDate.isBefore(today);

        boolean invalidReturn =
                returnDate.isBefore(pickupDate)
                || (returnDate.equals(pickupDate)
                    && !returnTime.isAfter(pickupTime));

        if (invalidPickup || invalidReturn) {

            model.addAttribute("carName", carName);
            model.addAttribute("error",
                    "Please select a future pickup date and a valid return date and time.");

            return "booking";
        }

        Booking booking = new Booking();

        booking.setCustomerEmail(authentication.getName());
        booking.setCarName(carName);
        booking.setPickupDate(pickupDate);
        booking.setPickupTime(pickupTime);
        booking.setReturnDate(returnDate);
        booking.setReturnTime(returnTime);

        // DAILY RENTAL PRICE

        double price = 1200;

        String name = carName.toLowerCase();

        if (name.contains("nexon")
                || name.contains("harrier")
                || name.contains("safari")
                || name.contains("punch")) {

            price = 2500;

        } else if (name.contains("sedan")) {

            price = 1800;

        } else if (name.contains("mpv")
                || name.contains("muv")
                || name.contains("ertiga")
                || name.contains("innova")) {

            price = 2200;

        } else if (name.contains("electric")
                || name.contains("ev")) {

            price = 2000;
        }

        booking.setPricePerDay(price);
        booking.calculatePrice();

        bookingRepository.save(booking);

        return "redirect:/my-bookings?success";
    }

    // CANCEL BOOKING

    @PostMapping("/cancel-booking")
    public String cancelBooking(
            @RequestParam Long id,
            Authentication authentication) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking != null
                && booking.getCustomerEmail()
                    .equalsIgnoreCase(authentication.getName())
                && "PENDING".equals(booking.getStatus())) {

            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);
        }

        return "redirect:/my-bookings";
    }

    // DEMO PAYMENT TRANSACTION

    @PostMapping("/pay-booking")
    public String payBooking(
            @RequestParam Long bookingId,
            @RequestParam String paymentMethod,
            Authentication authentication) {

        Booking booking =
                bookingRepository.findById(bookingId).orElse(null);

        if (booking == null
                || !booking.getCustomerEmail()
                    .equalsIgnoreCase(authentication.getName())
                || "CANCELLED".equals(booking.getStatus())) {

            return "redirect:/my-bookings";
        }

        if (!paymentMethod.equals("UPI")
                && !paymentMethod.equals("CARD")
                && !paymentMethod.equals("CASH")) {

            return "redirect:/my-bookings";
        }

        var existing = paymentRepository
                .findByBookingIdAndCustomerEmailAndStatus(
                        bookingId,
                        authentication.getName(),
                        "SUCCESS");

        if (existing.isEmpty()) {

            PaymentTransaction transaction =
                    new PaymentTransaction();

            transaction.setBookingId(booking.getId());

            transaction.setTransactionId(
                    "EKB-" +
                    UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase());

            transaction.setCustomerEmail(authentication.getName());
            transaction.setAmount(booking.getTotalAmount());
            transaction.setPaymentMethod(paymentMethod);
            transaction.setStatus("SUCCESS");
            transaction.setTransactionDate(LocalDateTime.now());

            paymentRepository.save(transaction);
        }

        return "redirect:/booking-receipt/" + bookingId;
    }

    // BOOKING RECEIPT

    @GetMapping("/booking-receipt/{id}")
    public String bookingReceipt(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null
                || !booking.getCustomerEmail()
                    .equalsIgnoreCase(authentication.getName())) {

            return "redirect:/my-bookings";
        }

        var transaction = paymentRepository
                .findByBookingIdAndCustomerEmailAndStatus(
                        id,
                        authentication.getName(),
                        "SUCCESS");

        model.addAttribute("booking", booking);
        model.addAttribute("transaction", transaction.orElse(null));

        return "booking-receipt";
    }

    // CUSTOMER TRANSACTION HISTORY

    @GetMapping("/my-transactions")
    public String myTransactions(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "transactions",
                paymentRepository
                    .findByCustomerEmailOrderByTransactionDateDesc(
                            authentication.getName()));

        return "my-transactions";
    }
}