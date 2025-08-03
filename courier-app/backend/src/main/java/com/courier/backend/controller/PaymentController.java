package com.courier.backend.controller;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.PaymentDto;
import com.courier.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processPayment(@Valid @RequestBody PaymentDto paymentDto) {
        ApiResponse<Map<String, Object>> response = paymentService.processPayment(paymentDto);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/invoice/{bookingId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getInvoice(@PathVariable String bookingId) {
        ApiResponse<Map<String, Object>> response = paymentService.getInvoice(bookingId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/office-payment/{bookingId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markOfficePaymentComplete(
            @PathVariable String bookingId,
            @RequestParam(required = false) String paymentId,
            @RequestParam(required = false) String transactionId) {
        
        ApiResponse<Map<String, Object>> response = paymentService.markOfficePaymentComplete(bookingId, paymentId, transactionId);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}