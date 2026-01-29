package com.example.dreamscape_1.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FlightSearchRequestDto {

    private String departureIata;
    private String arrivalIata;
    private LocalDate flightDate;
    private String airlineIata;
    private String flightStatus;
    private Integer limit;
    private Integer offset;

    public FlightSearchRequestDto() {
        this.limit = 100;
        this.offset = 0;
    }
}