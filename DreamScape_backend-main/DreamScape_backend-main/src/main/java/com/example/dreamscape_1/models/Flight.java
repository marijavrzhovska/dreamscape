package com.example.dreamscape_1.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "flights")
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String flightNumber;

    @Column(nullable = true)
    private String flightIata;

    private String flightIcao;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = true)
    private LocalDate flightDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private FlightStatus flightStatus;

    //CascadeType.PERSIST,
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE})
    @JoinColumn(name = "airline_id")
    private Airline airline;

    //CascadeType.PERSIST,
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE})
    @JoinColumn(name = "departure_airport_id")
    private Airport departureAirport;

    private String departureTimezone;
    private String departureTerminal;
    private String departureGate;
    private Integer departureDelay;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureScheduled;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureEstimated;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureActual;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureEstimatedRunway;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime departureActualRunway;

    //CascadeType.PERSIST,
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE})
    @JoinColumn(name = "arrival_airport_id")
    private Airport arrivalAirport;

    private String arrivalTimezone;
    private String arrivalTerminal;
    private String arrivalGate;
    private String arrivalBaggage;
    private Integer arrivalDelay;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalScheduled;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalEstimated;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalActual;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalEstimatedRunway;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalActualRunway;

    private String aircraftRegistration;
    private String aircraftIata;
    private String aircraftIcao;
    private String aircraftIcao24;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime liveUpdated;

    private Double liveLatitude;
    private Double liveLongitude;
    private Double liveAltitude;
    private Double liveDirection;
    private Double liveSpeedHorizontal;
    private Double liveSpeedVertical;
    private Boolean liveIsGround;

    private BigDecimal basePrice;
    private Integer availableSeats;
    private String imageUrl;

    private String apiSource;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastSyncedAt;

    public Flight() {
    }

    public Flight(String flightIata, Airline airline, Airport departureAirport,
                  Airport arrivalAirport, LocalDate flightDate, FlightStatus status, String apiSource) {
        this.flightIata = flightIata;
        this.airline = airline;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.flightDate = flightDate;
        this.flightStatus = status;
        this.apiSource = apiSource; // динамички
        this.lastSyncedAt = LocalDateTime.now();
    }

    public void markAsSynced(String apiSource) {
        this.apiSource = apiSource;
        this.lastSyncedAt = LocalDateTime.now();
    }
}
