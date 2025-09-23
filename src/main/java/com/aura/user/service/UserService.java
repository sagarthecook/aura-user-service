package com.aura.user.service;

import com.aura.user.dto.LoginRequest;
import com.aura.user.dto.LoginResponse;
import com.aura.user.dto.ProfileDTO;
import com.aura.user.dto.SignupRequest;
import com.aura.user.dto.SignupResponse;
import com.aura.user.entity.User;
import com.aura.user.repository.UserRepository;
import com.aura.user.util.JwtUtil;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public SignupResponse signup(SignupRequest signupRequest) {
        // Validate password confirmation
        if (!signupRequest.getPassword().equals(signupRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }
        
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByEmailAndIsActiveTrue(signupRequest.getEmail());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }
        
        // Create new user
        User user = new User();
        user.setFullName(signupRequest.getFullName());
        user.setEmail(signupRequest.getEmail());
        // Hash the password before storing it
        String hashedPassword = passwordEncoder.encode(signupRequest.getPassword());
        user.setPassword(hashedPassword);
        
        // Save user
        User savedUser = userRepository.save(user);
        
        // Return response
        return new SignupResponse(
            savedUser.getId(),
            savedUser.getFullName(),
            savedUser.getEmail(),
            savedUser.getIsActive(),
            savedUser.getCreatedAt()
        );
    }
    
    public LoginResponse login(LoginRequest loginRequest) {
        // Find user by email and active status
        Optional<User> userOptional = userRepository.findByEmailAndIsActiveTrue(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        User user = userOptional.get();
        
        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        // Update last login time
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getIsActive()
        );
        
        // Return login response with token
        return new LoginResponse(
            token
        );
    }
    
    public ProfileDTO getUserProfileFromToken(String token) {
        // Extract user information from token
        String email = jwtUtil.extractEmail(token);
        Long userId = jwtUtil.extractUserId(token);
        
        // Validate token
        if (!jwtUtil.validateToken(token, email)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        
        // Find user in database to get latest information
        Optional<User> userOptional = userRepository.findByEmailAndIsActiveTrue(email);
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User not found or inactive");
        }
        
        // Return user profile with the same token
        return new ProfileDTO(
            userId,
            userOptional.get().getFullName(),
            email,
            userOptional.get().getIsActive(),
            userOptional.get().getLastLoginAt()
        );
    }
    
    /**
     * Verify password for login functionality
     * @param rawPassword The plain text password
     * @param hashedPassword The hashed password from database
     * @return true if passwords match, false otherwise
     */
    public boolean verifyPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }
}