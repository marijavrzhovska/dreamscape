package com.example.dreamscape_1.models;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "airlines")
public class Airline {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = false, nullable = true, length = 2)
    private String iataCode;

    @Column(unique = false, length = 3)
    private String icaoCode;

    @Column(nullable = true)
    private String name;

    private String country;
    private String logoUrl;

    public Airline() {}

    public Airline(String iataCode, String icaoCode, String name) {
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.name = name;
    }

}