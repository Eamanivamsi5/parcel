package com.courier.backend.service;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.entity.Booking;
import com.courier.backend.entity.Feedback;
import com.courier.backend.entity.User;
import com.courier.backend.repository.BookingRepository;
import com.courier.backend.repository.FeedbackRepository;
import com.courier.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    public ApiResponse<Void> addFeedback(String bookingId, String customerId, String feedbackDescription, Integer rating) {
        try {
            // Validate input
            if (rating < 1 || rating > 5) {
                return ApiResponse.error("Rating must be between 1 and 5");
            }

            // Find booking
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();

            // Check if booking is delivered
            if (booking.getStatus() != Booking.BookingStatus.DELIVERED) {
                return ApiResponse.error("Feedback can only be added for delivered parcels");
            }

            // Find customer
            Optional<User> customerOpt = userRepository.findByCustomerId(customerId);
            if (customerOpt.isEmpty()) {
                return ApiResponse.error("Customer not found");
            }

            User customer = customerOpt.get();

            // Check if customer owns the booking
            if (!booking.getCustomer().getId().equals(customer.getId())) {
                return ApiResponse.error("You can only add feedback for your own bookings");
            }

            // Check if feedback already exists
            if (feedbackRepository.existsByBookingAndCustomer(booking, customer)) {
                return ApiResponse.error("Feedback already exists for this booking");
            }

            // Create feedback
            Feedback feedback = new Feedback();
            feedback.setBooking(booking);
            feedback.setCustomer(customer);
            feedback.setFeedbackDescription(feedbackDescription);
            feedback.setRating(rating);

            feedbackRepository.save(feedback);

            return ApiResponse.success("Feedback added successfully");

        } catch (Exception e) {
            return ApiResponse.error("Error adding feedback: " + e.getMessage());
        }
    }

    public ApiResponse<List<Feedback>> getCustomerFeedbacks(String customerId) {
        try {
            Optional<User> customerOpt = userRepository.findByCustomerId(customerId);
            if (customerOpt.isEmpty()) {
                return ApiResponse.error("Customer not found");
            }

            List<Feedback> feedbacks = feedbackRepository.findByCustomerForDeliveredParcelsOrderByCreatedAtDesc(customerOpt.get());
            return ApiResponse.success("Customer feedbacks retrieved successfully", feedbacks);

        } catch (Exception e) {
            return ApiResponse.error("Error retrieving customer feedbacks: " + e.getMessage());
        }
    }

    public ApiResponse<List<Feedback>> getAllFeedbacks() {
        try {
            List<Feedback> feedbacks = feedbackRepository.findAllForDeliveredParcelsOrderByCreatedAtDesc();
            return ApiResponse.success("All feedbacks retrieved successfully", feedbacks);

        } catch (Exception e) {
            return ApiResponse.error("Error retrieving all feedbacks: " + e.getMessage());
        }
    }

    public ApiResponse<List<Feedback>> getFeedbacksForBooking(String bookingId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            List<Feedback> feedbacks = feedbackRepository.findByBooking(bookingOpt.get());
            return ApiResponse.success("Booking feedbacks retrieved successfully", feedbacks);

        } catch (Exception e) {
            return ApiResponse.error("Error retrieving booking feedbacks: " + e.getMessage());
        }
    }
}