package com.example.dreamscape_1.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotelResponseDto {
    private Long id;
    private String name;
    private BigDecimal pricePerNight;
    private String city;
    private String imageUrl;
}