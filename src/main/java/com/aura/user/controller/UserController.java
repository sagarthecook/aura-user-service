package com.aura.user.controller;

import com.aura.user.dto.ApiResponse;
import com.aura.user.dto.LoginRequest;
import com.aura.user.dto.LoginResponse;
import com.aura.user.dto.ProfileDTO;
import com.aura.user.dto.SignupRequest;
import com.aura.user.dto.SignupResponse;
import com.aura.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@Valid @RequestBody SignupRequest signupRequest) {
        try {
            SignupResponse response = userService.signup(signupRequest);
            ApiResponse<SignupResponse> apiResponse = ApiResponse.success(response, "User registered successfully");
            return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            ApiResponse<SignupResponse> apiResponse = ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            ApiResponse<SignupResponse> apiResponse = ApiResponse.error("An error occurred during signup");
            return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = userService.login(loginRequest);
            ApiResponse<LoginResponse> apiResponse = ApiResponse.success(response, "Login successful");
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            ApiResponse<LoginResponse> apiResponse = ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            ApiResponse<LoginResponse> apiResponse = ApiResponse.error("An error occurred during login");
            return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        ApiResponse<String> response = ApiResponse.success("User service is running", "Health check successful");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<ProfileDTO>> getUserProfile(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ApiResponse<ProfileDTO> apiResponse = ApiResponse.error("Authorization header missing or invalid");
                return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
            }
            
            String token = authHeader.substring(7);
            ProfileDTO userProfile = userService.getUserProfileFromToken(token);
            ApiResponse<ProfileDTO> apiResponse = ApiResponse.success(userProfile, "Profile retrieved successfully");
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } catch (Exception e) {
            ApiResponse<ProfileDTO> apiResponse = ApiResponse.error("Invalid token or user not found");
            return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
        }
    }
    
}