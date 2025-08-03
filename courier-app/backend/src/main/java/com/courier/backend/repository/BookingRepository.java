package com.courier.backend.repository;

import com.courier.backend.entity.Booking;
import com.courier.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    Optional<Booking> findByBookingId(String bookingId);
    
    List<Booking> findByCustomer(User customer);
    
    List<Booking> findByCustomerOrderByCreatedAtDesc(User customer);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    Page<Booking> findByCustomerOrderByCreatedAtDesc(User customer, Pageable pageable);
    
    Page<Booking> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT b FROM Booking b WHERE b.customer.customerId = :customerId ORDER BY b.createdAt DESC")
    List<Booking> findByCustomerCustomerIdOrderByCreatedAtDesc(@Param("customerId") String customerId);
    
    @Query("SELECT b FROM Booking b WHERE b.bookingId = :bookingId AND b.customer = :customer")
    Optional<Booking> findByBookingIdAndCustomer(@Param("bookingId") String bookingId, @Param("customer") User customer);
    
    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.customer = :customer")
    List<Booking> findByStatusAndCustomer(@Param("status") Booking.BookingStatus status, @Param("customer") User customer);
    
    @Query("SELECT b FROM Booking b WHERE b.createdAt BETWEEN :startDate AND :endDate ORDER BY b.createdAt DESC")
    List<Booking> findByCreatedAtBetweenOrderByCreatedAtDesc(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT b FROM Booking b WHERE b.customer = :customer AND b.status = :status ORDER BY b.createdAt DESC")
    Page<Booking> findByCustomerAndStatusOrderByCreatedAtDesc(@Param("customer") User customer, @Param("status") Booking.BookingStatus status, Pageable pageable);
    
    @Query("SELECT b FROM Booking b WHERE b.status = :status ORDER BY b.createdAt DESC")
    Page<Booking> findByStatusOrderByCreatedAtDesc(@Param("status") Booking.BookingStatus status, Pageable pageable);
    
    long countByCustomer(User customer);
    
    long countByStatus(Booking.BookingStatus status);
}