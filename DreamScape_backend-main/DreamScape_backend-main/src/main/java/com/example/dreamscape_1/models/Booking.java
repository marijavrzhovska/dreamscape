package com.example.dreamscape_1.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bookingReference;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    private Integer hotelNights;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "taxi_id")
    private Taxi taxi;

    @Column(nullable = false)
    private Integer seniorCount = 0;

    @Column(nullable = false)
    private Integer adultCount = 1;

    @Column(nullable = false)
    private Integer childCount = 0;

    private BigDecimal flightPrice;
    private BigDecimal hotelPrice;
    private BigDecimal taxiPrice;
    private BigDecimal totalPrice;

    private String contactEmail;
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastModified;

    public Booking() {
        this.bookingDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
        this.bookingReference = "DSC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastModified = LocalDateTime.now();
    }

    public void calculateTotalPrice() {
        this.totalPrice = BigDecimal.ZERO;

        if (this.flightPrice != null) {
            this.totalPrice = this.totalPrice.add(this.flightPrice);
        }

        if (this.hotelPrice != null && this.hotelNights != null) {
            BigDecimal totalHotelPrice = this.hotelPrice.multiply(BigDecimal.valueOf(this.hotelNights));
            this.totalPrice = this.totalPrice.add(totalHotelPrice);
        }

        if (this.taxiPrice != null) {
            this.totalPrice = this.totalPrice.add(this.taxiPrice);
        }
    }
}