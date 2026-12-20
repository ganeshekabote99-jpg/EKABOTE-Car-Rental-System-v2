package com.carrental;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findFirstByBookingIdAndCustomerEmailOrderByTransactionDateDesc(Long bookingId, String customerEmail);
    List<PaymentTransaction> findByCustomerEmailOrderByTransactionDateDesc(String customerEmail);
}