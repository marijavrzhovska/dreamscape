package com.example.dreamscape_1.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "taxis")
public class Taxi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider;
    private String type;
    private BigDecimal price;
    private String imageUrl;
    private String estimatedTime;

    public Taxi() {}

    public Taxi(Long id, String provider, String type, BigDecimal price, String imageUrl, String estimatedTime) {
        this.id = id;
        this.provider = provider;
        this.type = type;
        this.price = price;
        this.imageUrl = imageUrl;
        this.estimatedTime = estimatedTime;
    }
}
