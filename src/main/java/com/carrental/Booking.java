package com.carrental;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerEmail;
    private String carName;

    private LocalDate pickupDate;
    private LocalTime pickupTime;

    private LocalDate returnDate;
    private LocalTime returnTime;

    private double pricePerDay;
    private long totalDays;
    private double totalAmount;

    private String status = "PENDING";

    public void calculatePrice() {
        long seconds = Duration.between(LocalDateTime.of(pickupDate, pickupTime),
                LocalDateTime.of(returnDate, returnTime)).getSeconds();
        totalDays = Math.max(1, (seconds + 86399) / 86400);
        totalAmount = totalDays * pricePerDay;
    }

    public Long getId() { return id; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }

    public LocalDate getPickupDate() { return pickupDate; }
    public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }

    public LocalTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalTime pickupTime) { this.pickupTime = pickupTime; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public LocalTime getReturnTime() { return returnTime; }
    public void setReturnTime(LocalTime returnTime) { this.returnTime = returnTime; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    public long getTotalDays() { return totalDays; }

    public double getTotalAmount() { return totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}