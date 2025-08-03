package com.courier.backend.controller;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.BookingDto;
import com.courier.backend.entity.Booking;
import com.courier.backend.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createCustomerBooking(
            @PathVariable String customerId,
            @Valid @RequestBody BookingDto bookingDto) {
        
        ApiResponse<Map<String, Object>> response = bookingService.createBooking(bookingDto, customerId, false);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/officer/{customerId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createOfficerBooking(
            @PathVariable String customerId,
            @Valid @RequestBody BookingDto bookingDto) {
        
        ApiResponse<Map<String, Object>> response = bookingService.createBooking(bookingDto, customerId, true);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponse<Booking>> getBooking(@PathVariable String bookingId) {
        ApiResponse<Booking> response = bookingService.getBookingById(bookingId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<Booking>>> getCustomerBookings(@PathVariable String customerId) {
        ApiResponse<List<Booking>> response = bookingService.getCustomerBookings(customerId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<Page<Booking>>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        ApiResponse<Page<Booking>> response = bookingService.getAllBookings(page, size);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<ApiResponse<Void>> updateBookingStatus(
            @PathVariable String bookingId,
            @RequestParam Booking.BookingStatus status) {
        
        ApiResponse<Void> response = bookingService.updateBookingStatus(bookingId, status);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{bookingId}/pickup-dropoff")
    public ResponseEntity<ApiResponse<Void>> updatePickupDropoffTime(
            @PathVariable String bookingId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime pickupTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dropoffTime) {
        
        ApiResponse<Void> response = bookingService.updatePickupDropoffTime(bookingId, pickupTime, dropoffTime);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{bookingId}/customer/{customerId}")
    public ResponseEntity<ApiResponse<Void>> cancelCustomerBooking(
            @PathVariable String bookingId,
            @PathVariable String customerId) {
        
        ApiResponse<Void> response = bookingService.cancelBooking(bookingId, customerId, false);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{bookingId}/officer")
    public ResponseEntity<ApiResponse<Void>> cancelOfficerBooking(@PathVariable String bookingId) {
        ApiResponse<Void> response = bookingService.cancelBooking(bookingId, null, true);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/track/{bookingId}")
    public ResponseEntity<ApiResponse<Booking>> trackBooking(@PathVariable String bookingId) {
        ApiResponse<Booking> response = bookingService.getBookingById(bookingId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}