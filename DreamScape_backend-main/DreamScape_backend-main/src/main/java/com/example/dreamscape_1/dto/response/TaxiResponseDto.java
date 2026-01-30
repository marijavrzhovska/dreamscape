package com.example.dreamscape_1.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TaxiResponseDto {
    private Long id;
    private String provider;
    private String type;
    private BigDecimal price;
    private String imageUrl;
    private String estimatedTime;
}
