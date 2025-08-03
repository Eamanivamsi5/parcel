package com.courier.backend.repository;

import com.courier.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByCustomerId(String customerId);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByCustomerIdAndPassword(String customerId, String password);
    
    boolean existsByEmail(String email);
    
    boolean existsByCustomerId(String customerId);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByActiveTrue();
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true")
    List<User> findActiveUsersByRole(@Param("role") User.UserRole role);
    
    @Query("SELECT u FROM User u WHERE u.customerName LIKE %:name% AND u.active = true")
    List<User> findByCustomerNameContaining(@Param("name") String name);
}