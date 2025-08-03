package com.courier.backend.service;

import com.courier.backend.dto.ApiResponse;
import com.courier.backend.dto.LoginDto;
import com.courier.backend.dto.UserRegistrationDto;
import com.courier.backend.entity.User;
import com.courier.backend.repository.UserRepository;
import com.courier.backend.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public ApiResponse<Map<String, Object>> registerUser(UserRegistrationDto registrationDto) {
        try {
            // Validate password confirmation
            if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
                return ApiResponse.error("Passwords do not match");
            }

            // Check if email already exists
            if (userRepository.existsByEmail(registrationDto.getEmail())) {
                return ApiResponse.error("Email already exists");
            }

            // Create new user
            User user = new User();
            user.setCustomerName(registrationDto.getCustomerName());
            user.setEmail(registrationDto.getEmail());
            user.setMobileNumber(registrationDto.getMobileNumber());
            user.setCountryCode(registrationDto.getCountryCode());
            user.setAddress(registrationDto.getAddress());
            user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
            user.setRole(User.UserRole.CUSTOMER);
            user.setPreferences(registrationDto.getPreferences());
            
            // Generate unique customer ID
            String customerId = generateCustomerId();
            while (userRepository.existsByCustomerId(customerId)) {
                customerId = generateCustomerId();
            }
            user.setCustomerId(customerId);

            User savedUser = userRepository.save(user);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("customerId", savedUser.getCustomerId());
            responseData.put("customerName", savedUser.getCustomerName());
            responseData.put("email", savedUser.getEmail());

            return ApiResponse.success("Customer Registration successful.", responseData);

        } catch (Exception e) {
            return ApiResponse.error("Registration failed: " + e.getMessage());
        }
    }

    public ApiResponse<Map<String, Object>> login(LoginDto loginDto) {
        try {
            Optional<User> userOpt = userRepository.findByCustomerId(loginDto.getCustomerId());
            
            if (userOpt.isEmpty()) {
                return ApiResponse.error("Invalid Customer ID");
            }

            User user = userOpt.get();
            
            if (!user.getActive()) {
                return ApiResponse.error("Account is deactivated");
            }

            if (!passwordEncoder.matches(loginDto.getPassword(), user.getPassword())) {
                return ApiResponse.error("Invalid password");
            }

            String token = jwtUtil.generateToken(user.getCustomerId(), user.getRole().toString());

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", token);
            responseData.put("customerId", user.getCustomerId());
            responseData.put("customerName", user.getCustomerName());
            responseData.put("role", user.getRole().toString());
            responseData.put("email", user.getEmail());

            return ApiResponse.success("Login successful", responseData);

        } catch (Exception e) {
            return ApiResponse.error("Login failed: " + e.getMessage());
        }
    }

    public ApiResponse<User> getUserByCustomerId(String customerId) {
        try {
            Optional<User> userOpt = userRepository.findByCustomerId(customerId);
            if (userOpt.isEmpty()) {
                return ApiResponse.error("User not found");
            }
            return ApiResponse.success("User found", userOpt.get());
        } catch (Exception e) {
            return ApiResponse.error("Error fetching user: " + e.getMessage());
        }
    }

    public ApiResponse<Void> createOfficer(String email, String name, String mobile, String countryCode, String address) {
        try {
            if (userRepository.existsByEmail(email)) {
                return ApiResponse.error("Email already exists");
            }

            User officer = new User();
            officer.setCustomerName(name);
            officer.setEmail(email);
            officer.setMobileNumber(mobile);
            officer.setCountryCode(countryCode);
            officer.setAddress(address);
            officer.setPassword(passwordEncoder.encode("Officer@123")); // Default password
            officer.setRole(User.UserRole.OFFICER);
            
            String customerId = generateCustomerId();
            while (userRepository.existsByCustomerId(customerId)) {
                customerId = generateCustomerId();
            }
            officer.setCustomerId(customerId);

            userRepository.save(officer);
            return ApiResponse.success("Officer created successfully");

        } catch (Exception e) {
            return ApiResponse.error("Error creating officer: " + e.getMessage());
        }
    }

    private String generateCustomerId() {
        Random random = new Random();
        int length = random.nextInt(16) + 5; // Between 5 and 20 characters
        StringBuilder sb = new StringBuilder();
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        
        for (int i = 0; i < length; i++) {
            sb.append(characters.charAt(random.nextInt(characters.length())));
        }
        
        return sb.toString();
    }
}