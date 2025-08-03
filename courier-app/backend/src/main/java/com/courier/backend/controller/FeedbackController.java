package com.courier.backend.controller;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.entity.Feedback;
import com.courier.backend.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<Void>> addFeedback(
            @RequestParam String bookingId,
            @RequestParam String customerId,
            @RequestParam String feedbackDescription,
            @RequestParam Integer rating) {
        
        ApiResponse<Void> response = feedbackService.addFeedback(bookingId, customerId, feedbackDescription, rating);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getCustomerFeedbacks(@PathVariable String customerId) {
        ApiResponse<List<Feedback>> response = feedbackService.getCustomerFeedbacks(customerId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Feedback>>> getAllFeedbacks() {
        ApiResponse<List<Feedback>> response = feedbackService.getAllFeedbacks();
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getFeedbacksForBooking(@PathVariable String bookingId) {
        ApiResponse<List<Feedback>> response = feedbackService.getFeedbacksForBooking(bookingId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}