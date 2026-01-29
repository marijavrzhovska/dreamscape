package com.example.dreamscape_1.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BookingRequestDto {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "User ID is required")
    private Long userId;

    private Long hotelId;
    private Integer hotelNights;

    private Long taxiId;

    @Min(value = 0, message = "Senior count cannot be negative")
    private Integer seniorCount = 0;

    @Min(value = 1, message = "At least one adult is required")
    @NotNull(message = "Adult count is required")
    private Integer adultCount;

    @Min(value = 0, message = "Child count cannot be negative")
    private Integer childCount = 0;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;

    @NotBlank(message = "Contact phone is required")
    private String contactPhone;
}