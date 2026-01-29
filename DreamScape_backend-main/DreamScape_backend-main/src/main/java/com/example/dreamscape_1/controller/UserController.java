package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.request.UserRegistrationDto;
import com.example.dreamscape_1.dto.response.UserResponseDto;
import com.example.dreamscape_1.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User management API")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * Регистрирај нов корисник
     * POST /api/users/register
     */
    @PostMapping("/register")
    @Operation(summary = "Register user", description = "Register a new user")
    public ResponseEntity<UserResponseDto> registerUser(
            @Valid @RequestBody UserRegistrationDto registrationDto
    ) {
        logger.info("Registering new user: {}", registrationDto.getEmail());
        UserResponseDto user = userService.registerUser(registrationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * Земи корисник по ID
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        logger.info("Getting user by id: {}", id);
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Земи корисник по email
     * GET /api/users/email/{email}
     */
    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email", description = "Get user by email address")
    public ResponseEntity<UserResponseDto> getUserByEmail(@PathVariable String email) {
        logger.info("Getting user by email: {}", email);
        UserResponseDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    /**
     * Земи сите корисници
     * GET /api/users
     */
    @GetMapping
    @Operation(summary = "Get all users", description = "Get all users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        logger.info("Getting all users");
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Деактивирај корисник
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate user", description = "Deactivate a user account")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id) {
        logger.info("Deactivating user: {}", id);
        userService.deactivateUser(id);
        return ResponseEntity.ok("User deactivated successfully");
    }
}