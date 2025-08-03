package com.courier.backend.repository;

import com.courier.backend.entity.Feedback;
import com.courier.backend.entity.Booking;
import com.courier.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    List<Feedback> findByCustomer(User customer);
    
    List<Feedback> findByBooking(Booking booking);
    
    Optional<Feedback> findByBookingAndCustomer(Booking booking, User customer);
    
    @Query("SELECT f FROM Feedback f WHERE f.booking.status = 'DELIVERED' ORDER BY f.createdAt DESC")
    List<Feedback> findAllForDeliveredParcelsOrderByCreatedAtDesc();
    
    @Query("SELECT f FROM Feedback f WHERE f.customer = :customer AND f.booking.status = 'DELIVERED' ORDER BY f.createdAt DESC")
    List<Feedback> findByCustomerForDeliveredParcelsOrderByCreatedAtDesc(@Param("customer") User customer);
    
    @Query("SELECT f FROM Feedback f WHERE f.rating = :rating ORDER BY f.createdAt DESC")
    List<Feedback> findByRatingOrderByCreatedAtDesc(@Param("rating") Integer rating);
    
    boolean existsByBookingAndCustomer(Booking booking, User customer);
}