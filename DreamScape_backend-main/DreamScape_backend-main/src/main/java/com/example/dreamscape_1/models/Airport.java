package com.example.dreamscape_1.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "airports")
public class Airport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 3)
    private String iataCode;

    @Column(unique = true, length = 4)
    private String icaoCode;

    @Column(nullable = false)
    private String name;

    private String city;
    private String country;
    private String timezone;

    private Double latitude;
    private Double longitude;

    public Airport() {}

    public Airport(String iataCode, String icaoCode, String name, String city, String country, String timezone) {
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.name = name;
        this.city = city;
        this.country = country;
        this.timezone = timezone;
    }
}