package com.example.dreamscape_1.dto.response;

import com.example.dreamscape_1.models.BookingStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BookingResponseDto {

    private Long id;
    private String bookingReference;

    private String userFullName;
    private String userEmail;

    private FlightResponseDto flight;

    private String hotelName;
    private BigDecimal hotelPricePerNight;
    private Integer hotelNights;

    private String taxiProvider;
    private String taxiType;

    private Integer seniorCount;
    private Integer adultCount;
    private Integer childCount;
    private Integer totalPassengers;

    private BigDecimal flightPrice;
    private BigDecimal hotelPrice;
    private BigDecimal taxiPrice;
    private BigDecimal totalPrice;

    private String contactEmail;
    private String contactPhone;

    private BookingStatus status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bookingDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastModified;
}