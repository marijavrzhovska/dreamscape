package com.example.dreamscape_1.dto.response;

import com.example.dreamscape_1.models.FlightStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FlightResponseDto {

    private Long id;
    private String flightNumber;
    private String flightIata;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate flightDate;

    private FlightStatus flightStatus;

    private String airlineName;
    private String airlineIata;
    private String airlineLogoUrl;

    private String departureAirportName;
    private String departureAirportIata;
    private String departureCity;
    private String departureCountry;
    private String departureTerminal;
    private String departureGate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime departureScheduled;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime departureEstimated;

    private Integer departureDelay;

    private String arrivalAirportName;
    private String arrivalAirportIata;
    private String arrivalCity;
    private String arrivalCountry;
    private String arrivalTerminal;
    private String arrivalGate;
    private String arrivalBaggage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalScheduled;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalEstimated;

    private Integer arrivalDelay;

    private String aircraftType;

    private BigDecimal basePrice;
    private Integer availableSeats;

    private Integer durationMinutes;

    private String imageUrl;
}