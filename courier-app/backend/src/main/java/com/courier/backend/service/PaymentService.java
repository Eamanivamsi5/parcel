package com.courier.backend.service;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.PaymentDto;
import com.courier.backend.entity.Booking;
import com.courier.backend.entity.Payment;
import com.courier.backend.repository.BookingRepository;
import com.courier.backend.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public ApiResponse<Map<String, Object>> processPayment(PaymentDto paymentDto) {
        try {
            // Find the booking
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(paymentDto.getBookingId());
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();

            // Check if payment already exists
            if (paymentRepository.existsByBooking(booking)) {
                return ApiResponse.error("Payment already processed for this booking");
            }

            // Validate card expiry
            if (!isCardValid(paymentDto.getExpiryDate())) {
                return ApiResponse.error("Card has expired");
            }

            // Create payment record
            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setTransactionAmount(booking.getParcelServiceCost());
            payment.setTransactionType(paymentDto.getTransactionType());
            payment.setCardNumber(maskCardNumber(paymentDto.getCardNumber()));
            payment.setCardholderName(paymentDto.getCardholderName());
            payment.setExpiryDate(paymentDto.getExpiryDate());
            payment.setTransactionDate(LocalDateTime.now());
            
            // Generate unique IDs
            payment.setPaymentId(generatePaymentId());
            payment.setTransactionId(generateTransactionId());
            payment.setInvoiceNumber(generateInvoiceNumber());

            // Simulate payment processing (in real system, this would integrate with payment gateway)
            boolean paymentSuccess = simulatePaymentProcessing();
            
            if (paymentSuccess) {
                payment.setTransactionStatus(Payment.TransactionStatus.SUCCESS);
                
                // Update booking status to BOOKED
                booking.setStatus(Booking.BookingStatus.BOOKED);
                bookingRepository.save(booking);
                
            } else {
                payment.setTransactionStatus(Payment.TransactionStatus.FAILED);
                return ApiResponse.error("Payment processing failed. Please check your card details and try again.");
            }

            Payment savedPayment = paymentRepository.save(payment);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("paymentId", savedPayment.getPaymentId());
            responseData.put("transactionId", savedPayment.getTransactionId());
            responseData.put("transactionDate", savedPayment.getTransactionDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
            responseData.put("transactionType", savedPayment.getTransactionType().toString());
            responseData.put("bookingId", booking.getBookingId());
            responseData.put("transactionAmount", savedPayment.getTransactionAmount());
            responseData.put("transactionStatus", savedPayment.getTransactionStatus().toString());
            responseData.put("invoiceNumber", savedPayment.getInvoiceNumber());

            return ApiResponse.success("Payment processed successfully", responseData);

        } catch (Exception e) {
            return ApiResponse.error("Payment processing failed: " + e.getMessage());
        }
    }

    public ApiResponse<Map<String, Object>> getInvoice(String bookingId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();
            Optional<Payment> paymentOpt = paymentRepository.findByBooking(booking);
            
            if (paymentOpt.isEmpty()) {
                return ApiResponse.error("Payment not found for this booking");
            }

            Payment payment = paymentOpt.get();

            Map<String, Object> invoiceData = new HashMap<>();
            invoiceData.put("bookingId", booking.getBookingId());
            invoiceData.put("paymentId", payment.getPaymentId());
            invoiceData.put("transactionId", payment.getTransactionId());
            invoiceData.put("invoiceNumber", payment.getInvoiceNumber());
            invoiceData.put("receiverName", booking.getReceiverName());
            invoiceData.put("receiverAddress", booking.getReceiverAddress());
            invoiceData.put("receiverPin", booking.getReceiverPin());
            invoiceData.put("receiverMobile", booking.getReceiverMobile());
            invoiceData.put("parcelWeight", booking.getParcelWeightInGram());
            invoiceData.put("parcelContentsDescription", booking.getParcelContentsDescription());
            invoiceData.put("parcelDeliveryType", booking.getParcelDeliveryType().toString());
            invoiceData.put("parcelPackingPreference", booking.getParcelPackingPreference().toString());
            invoiceData.put("parcelPickupTime", booking.getParcelPickupTime());
            invoiceData.put("parcelDropoffTime", booking.getParcelDropoffTime());
            invoiceData.put("parcelServiceCost", booking.getParcelServiceCost());
            invoiceData.put("parcelPaymentTime", booking.getParcelPaymentTime());
            invoiceData.put("customerName", booking.getCustomer().getCustomerName());
            invoiceData.put("customerEmail", booking.getCustomer().getEmail());

            return ApiResponse.success("Invoice retrieved successfully", invoiceData);

        } catch (Exception e) {
            return ApiResponse.error("Error retrieving invoice: " + e.getMessage());
        }
    }

    public ApiResponse<Map<String, Object>> markOfficePaymentComplete(String bookingId, String paymentId, String transactionId) {
        try {
            Optional<Booking> bookingOpt = bookingRepository.findByBookingId(bookingId);
            if (bookingOpt.isEmpty()) {
                return ApiResponse.error("Booking not found");
            }

            Booking booking = bookingOpt.get();

            if (booking.getStatus() != Booking.BookingStatus.ASSIGNED) {
                return ApiResponse.error("Booking is not in assigned status");
            }

            // Create payment record for office payment
            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setTransactionAmount(booking.getParcelServiceCost());
            payment.setTransactionType(Payment.TransactionType.DEBIT);
            payment.setTransactionStatus(Payment.TransactionStatus.SUCCESS);
            payment.setTransactionDate(LocalDateTime.now());
            payment.setPaymentId(paymentId != null ? paymentId : generatePaymentId());
            payment.setTransactionId(transactionId != null ? transactionId : generateTransactionId());
            payment.setInvoiceNumber(generateInvoiceNumber());

            paymentRepository.save(payment);

            // Update booking status to BOOKED
            booking.setStatus(Booking.BookingStatus.BOOKED);
            bookingRepository.save(booking);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("message", "Office payment completed and booking status updated to BOOKED");
            responseData.put("bookingId", bookingId);
            responseData.put("paymentId", payment.getPaymentId());
            responseData.put("transactionId", payment.getTransactionId());

            return ApiResponse.success("Office payment processed successfully", responseData);

        } catch (Exception e) {
            return ApiResponse.error("Error processing office payment: " + e.getMessage());
        }
    }

    private boolean isCardValid(String expiryDate) {
        try {
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = 2000 + Integer.parseInt(parts[1]);
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime cardExpiry = LocalDateTime.of(year, month, 1, 0, 0).plusMonths(1).minusDays(1);
            
            return cardExpiry.isAfter(now);
        } catch (Exception e) {
            return false;
        }
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() < 4) return cardNumber;
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    private boolean simulatePaymentProcessing() {
        // Simulate 95% success rate
        return Math.random() < 0.95;
    }

    private String generatePaymentId() {
        return "PAY" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    private String generateInvoiceNumber() {
        return "INV" + System.currentTimeMillis() + new Random().nextInt(1000);
    }
}