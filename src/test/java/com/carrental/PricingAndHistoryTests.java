package com.carrental;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ui.ExtendedModelMap;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingAndHistoryTests {
    @Test void catalogHasAllExpectedPricesAndUniqueNames() throws Exception {
        var expected = List.of(2500,2800,2200,1800,2300,2800,2200,2600,2700,
            3250,3800,5150,5500,4500,4200,3600,3200,3600,3050,5500,5500,8500,
            3900,4400,3600,5500,3000,3800,2950,4000,4000,4000,4500,4700,5250,
            5500,4950,3500,4550,3800,3200,4500,2800,5000,7000,8000,6500);
        try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(
                new ClassPathResource("car-catalog.csv").getInputStream(), StandardCharsets.UTF_8))) {
            var rows = reader.lines().skip(1).map(s -> s.split(",")).toList();
            assertEquals(47, rows.size());
            assertEquals(47, rows.stream().map(r -> r[0] + " " + r[1]).distinct().count());
            assertEquals(expected, rows.stream().map(r -> Integer.valueOf(r[4])).toList());
        }
    }

    @Test void bookingRetainsRateAndRoundsUpPartialDays() {
        Booking b = new Booking();
        b.setPricePerDay(2500);
        b.setPickupDate(LocalDate.of(2030, 1, 1)); b.setPickupTime(LocalTime.NOON);
        b.setReturnDate(LocalDate.of(2030, 1, 2)); b.setReturnTime(LocalTime.of(13, 0));
        b.calculatePrice();
        assertEquals(2, b.getTotalDays());
        assertEquals(5000, b.getTotalAmount());
    }

    @Test void customerHistoryUsesAuthenticatedEmailAndResolvesCar() {
        var payments = mock(PaymentTransactionRepository.class);
        var bookings = mock(BookingRepository.class);
        var cars = mock(CarRepository.class);
        var auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.getName()).thenReturn("customer@example.test");
        when(payments.findByCustomerEmailOrderByTransactionDateDesc("customer@example.test")).thenReturn(List.of());
        var controller = new BookingController(bookings, payments, cars, new TransactionHistoryService(bookings));
        var model = new ExtendedModelMap();
        assertEquals("my-transactions", controller.myTransactions(auth, model));
        assertEquals(List.of(), model.get("transactions"));
        verify(payments).findByCustomerEmailOrderByTransactionDateDesc("customer@example.test");
        verify(payments, never()).findAll();
    }
}