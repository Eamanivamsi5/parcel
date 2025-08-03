package com.courier.backend.service;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.BookingDto;
import com.courier.backend.entity.Booking;
import com.courier.backend.entity.User;
import com.courier.backend.repository.BookingRepository;
import com.courier.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    // Cost calculation constants
    private static final BigDecimal BASE_RATE = new BigDecimal("50");
    private static final BigDecimal WEIGHT_CHARGE_PER_GRAM = new BigDecimal("0.02");
    private static final BigDecimal ADMIN_FEE = new BigDecimal("50");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private static final Map<Booking.DeliveryType, BigDecimal> DELIVERY_CHARGES = Map.of(
        Booking.DeliveryType.STANDARD, new BigDecimal("30"),
        Booking.DeliveryType.EXPRESS, new BigDecimal("80"),
        Booking.DeliveryType.SAME_DAY, new BigDecimal("150")
    );

    private static final Map<Booking.PackingPreference, BigDecimal> PACKING_CHARGES = Map.of(
        Booking.PackingPreference.BASIC, new BigDecimal("10"),
        Booking.PackingPreference.PREMIUM, new BigDecimal("30")
    );

    public ApiResponse<Map<String, Object>> createBooking(BookingDto bookingDto, String customerId, boolean isOfficerBooking) {
        try {
            Optional<User> customerOpt = userRepository.findByCustomerId(customerId);
            if (customerOpt.isEmpty()) {
                return ApiResponse.error("Customer not found");
            }

            User customer = customerOpt.get();

            // Calculate service cost
            BigDecimal serviceCost = calculateServiceCost(
                bookingDto.getParcelWeightInGram(),
                bookingDto.getParcelDeliveryType(),
                bookingDto.getParcelPackingPreference(),
                isOfficerBooking
            );

            // Create booking
            Booking booking = new Booking();
            booking.setCustomer(customer);
            booking.setReceiverName(bookingDto.getReceiverName());
            booking.setReceiverAddress(bookingDto.getReceiverAddress());
            booking.setReceiverPin(bookingDto.getReceiverPin());
            booking.setReceiverMobile(bookingDto.getReceiverMobile());
            booking.setParcelWeightInGram(bookingDto.getParcelWeightInGram());
            booking.setParcelContentsDescription(bookingDto.getParcelContentsDescription());
            booking.setParcelDeliveryType(bookingDto.getParcelDeliveryType());
            booking.setParcelPackingPreference(bookingDto.getParcelPackingPreference());
            booking.setParcelPickupTime(bookingDto.getParcelPickupTime());
            booking.setParcelDropoffTime(bookingDto.getParcelDropoffTime());
            booking.setParcelServiceCost(serviceCost);
            booking.setParcelPaymentTime(LocalDateTime.now());

            // Set status based on booking type
            if (isOfficerBooking) {
                booking.setStatus(Booking.BookingStatus.ASSIGNED);
            } else {
                booking.setStatus(Booking.BookingStatus.NEW);
            }

            // Generate unique booking ID
            String bookingId = generateBookingId();
            while (bookingRepository.findByBookingId(bookingId).isPresent()) {
                bookingId = generateBookingId();
            }
            booking.setBookingId(bookingId);

            Booking savedBooking = bookingRepository.save(booking);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("bookingId", savedBooking.getBookingId());
            responseData.put("serviceCost", savedBooking.getParcelServiceCost());
            responseData.put("status", savedBooking.getStatus().toString());

            String message = isOfficerBooking ? "Booking created successfully. Payment to be made at office." 
                                             : "Booking created successfully. Please proceed to payment.";
            
            return ApiResponse.success(message, responseData);

        } catch (Exception e) {
            return ApiResponse.error("Booking creation failed: " + e.getMessage());
        }
    }

    public ApiResponse<Booking> getBookingById(String bookingId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }
            return ApiResponse.success("Booking found", bookingOpt.get());
        } catch (Exception e) {
            return ApiResponse.error("Error fetching booking: " + e.getMessage());
        }
    }

    public ApiResponse<List<Booking>> getCustomerBookings(String customerId) {
        try {
            Optional<User> customerOpt = userRepository.findByCustomerId(customerId);
            if (customerOpt.isEmpty()) {
                return ApiResponse.error("Customer not found");
            }

            List<Booking> bookings = bookingRepository.findByCustomerOrderByCreatedAtDesc(customerOpt.get());
            return ApiResponse.success("Bookings retrieved successfully", bookings);

        } catch (Exception e) {
            return ApiResponse.error("Error fetching bookings: " + e.getMessage());
        }
    }

    public ApiResponse<Page<Booking>> getAllBookings(int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Booking> bookings = bookingRepository.findAllByOrderByCreatedAtDesc(pageable);
            return ApiResponse.success("All bookings retrieved successfully", bookings);
        } catch (Exception e) {
            return ApiResponse.error("Error fetching all bookings: " + e.getMessage());
        }
    }

    public ApiResponse<Void> updateBookingStatus(String bookingId, Booking.BookingStatus newStatus) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();
            
            // Validation for status transitions
            if (booking.getStatus() == Booking.BookingStatus.DELIVERED && 
                newStatus != Booking.BookingStatus.DELIVERED) {
                return ApiResponse.error("Cannot change status of delivered parcel");
            }

            if (booking.getStatus() == Booking.BookingStatus.IN_TRANSIT && 
                newStatus == Booking.BookingStatus.CANCELLED) {
                return ApiResponse.error("Cannot cancel parcel in transit");
            }

            booking.setStatus(newStatus);
            bookingRepository.save(booking);

            return ApiResponse.success("Booking status updated successfully");

        } catch (Exception e) {
            return ApiResponse.error("Error updating booking status: " + e.getMessage());
        }
    }

    public ApiResponse<Void> updatePickupDropoffTime(String bookingId, LocalDateTime pickupTime, LocalDateTime dropoffTime) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();
            booking.setParcelPickupTime(pickupTime);
            booking.setParcelDropoffTime(dropoffTime);
            bookingRepository.save(booking);

            return ApiResponse.success("Pickup and dropoff times updated successfully");

        } catch (Exception e) {
            return ApiResponse.error("Error updating pickup/dropoff times: " + e.getMessage());
        }
    }

    public ApiResponse<Void> cancelBooking(String bookingId, String customerId, boolean isOfficer) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();

            // Check ownership for customers
            if (!isOfficer && !booking.getCustomer().getCustomerId().equals(customerId)) {
                return ApiResponse.error("Unauthorized to cancel this booking");
            }

            // Check if booking can be cancelled
            if (booking.getStatus() == Booking.BookingStatus.DELIVERED || 
                booking.getStatus() == Booking.BookingStatus.IN_TRANSIT) {
                return ApiResponse.error("Cannot cancel delivered or in-transit bookings");
            }

            if (booking.getStatus() != Booking.BookingStatus.BOOKED) {
                return ApiResponse.error("Only booked parcels can be cancelled");
            }

            booking.setStatus(Booking.BookingStatus.CANCELLED);
            bookingRepository.save(booking);

            String message = isOfficer ? 
                "Booking cancelled successfully and Booking Amount will be refunded to the customer account within 5 working days" :
                "Booking cancelled successfully";

            return ApiResponse.success(message);

        } catch (Exception e) {
            return ApiResponse.error("Booking cancellation failed: " + e.getMessage());
        }
    }

    private BigDecimal calculateServiceCost(Integer weightInGrams, Booking.DeliveryType deliveryType, 
                                          Booking.PackingPreference packingPreference, boolean isOfficerBooking) {
        
        BigDecimal weightCharge = WEIGHT_CHARGE_PER_GRAM.multiply(new BigDecimal(weightInGrams));
        BigDecimal deliveryCharge = DELIVERY_CHARGES.get(deliveryType);
        BigDecimal packingCharge = PACKING_CHARGES.get(packingPreference);
        
        BigDecimal subtotal = BASE_RATE
            .add(weightCharge)
            .add(deliveryCharge)
            .add(packingCharge);
        
        // Add admin fee for officer bookings
        if (isOfficerBooking) {
            subtotal = subtotal.add(ADMIN_FEE);
        }
        
        // Apply tax
        BigDecimal tax = subtotal.multiply(TAX_RATE);
        BigDecimal total = subtotal.add(tax);
        
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private String generateBookingId() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("BK");
        for (int i = 0; i < 8; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}