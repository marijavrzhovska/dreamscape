package com.example.dreamscape_1.dto.response;

import lombok.Data;

@Data
public class AirportResponseDto {

    private Long id;
    private String iataCode;
    private String icaoCode;
    private String name;
    private String city;
    private String country;
    private String timezone;
    private Double latitude;
    private Double longitude;
}