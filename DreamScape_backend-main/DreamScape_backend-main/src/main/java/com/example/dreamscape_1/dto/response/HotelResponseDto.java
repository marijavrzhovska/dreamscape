package com.example.dreamscape_1.dto.response;

import lombok.Data;

@Data
public class HotelResponseDto {
    private Long id;
    private String name;
    private Float pricePerNight;
    private String city;
    private String imageUrl;
}