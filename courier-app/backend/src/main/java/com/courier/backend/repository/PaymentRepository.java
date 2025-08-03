package com.courier.backend.repository;

import com.courier.backend.entity.Payment;
import com.courier.backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByPaymentId(String paymentId);
    
    Optional<Payment> findByTransactionId(String transactionId);
    
    Optional<Payment> findByInvoiceNumber(String invoiceNumber);
    
    Optional<Payment> findByBooking(Booking booking);
    
    List<Payment> findByTransactionStatus(Payment.TransactionStatus status);
    
    List<Payment> findByTransactionType(Payment.TransactionType type);
    
    @Query("SELECT p FROM Payment p WHERE p.booking.customer.customerId = :customerId ORDER BY p.transactionDate DESC")
    List<Payment> findByCustomerIdOrderByTransactionDateDesc(@Param("customerId") String customerId);
    
    boolean existsByBooking(Booking booking);
}