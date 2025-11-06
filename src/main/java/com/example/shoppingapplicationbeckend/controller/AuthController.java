package com.example.shoppingapplicationbeckend.controller;

import com.example.shoppingapplicationbeckend.security.jwt.JwtUtils;
import com.example.shoppingapplicationbeckend.security.jwt.UserPrincipal;
import com.example.shoppingapplicationbeckend.service.UserService;
import com.example.shoppingapplicationbeckend.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserService userService;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

            JwtResponse jwtResponse = new JwtResponse(jwt,
                                                   userDetails.getId(),
                                                   userDetails.getUsername(),
                                                   userDetails.getEmail(),
                                                   userDetails.getAuthorities());
            
            return ResponseEntity.ok(ApiResponse.success("Login successful", jwtResponse));
        } catch (Exception e) {
            e.printStackTrace(); // Add logging to see the actual error
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid username or password: " + e.getMessage()));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<MessageResponse>> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            // Check if username exists
            if (userService.userExistsByUsername(signUpRequest.getUsername())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Username is already taken!"));
            }

            // Check if email exists
            if (userService.userExistsByEmail(signUpRequest.getEmail())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Email is already in use!"));
            }

            // Create new user with plain text password (NOT RECOMMENDED FOR PRODUCTION)
            userService.registerUser(
                signUpRequest.getUsername(),
                signUpRequest.getEmail(),
                signUpRequest.getPassword()  // Plain text password - no encoding
            );

            MessageResponse response = new MessageResponse("User registered successfully!");
            return ResponseEntity.ok(ApiResponse.success("Registration completed", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }
}