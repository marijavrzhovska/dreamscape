package com.example.dreamscape_1.dto.response;

import lombok.Data;

@Data
public class TaxiResponseDto {
    private Long id;
    private String provider;
    private String type;
    private Float price;
    private String imageUrl;
    private String estimatedTime;
}
