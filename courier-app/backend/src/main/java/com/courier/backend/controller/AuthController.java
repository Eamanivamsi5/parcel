package com.courier.backend.controller;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.LoginDto;
import com.courier.backend.dto.UserRegistrationDto;
import com.courier.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        ApiResponse<Map<String, Object>> response = userService.registerUser(registrationDto);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginDto loginDto) {
        ApiResponse<Map<String, Object>> response = userService.login(loginDto);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @PostMapping("/create-officer")
    public ResponseEntity<ApiResponse<Void>> createOfficer(
            @RequestParam String email,
            @RequestParam String name,
            @RequestParam String mobile,
            @RequestParam String countryCode,
            @RequestParam String address) {
        
        ApiResponse<Void> response = userService.createOfficer(email, name, mobile, countryCode, address);
        
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}