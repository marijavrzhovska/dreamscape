package com.example.dreamscape_1.dto.request;

import lombok.Data;

@Data
public class AirportSearchRequestDto {

    private String search;
    private String country;
    private String iataCode;
    private Integer limit;
    private Integer offset;

    public AirportSearchRequestDto() {
        this.limit = 100;
        this.offset = 0;
    }
}