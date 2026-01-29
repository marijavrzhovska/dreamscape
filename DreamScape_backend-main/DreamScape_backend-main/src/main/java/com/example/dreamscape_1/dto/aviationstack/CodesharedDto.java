package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CodesharedDto {

    @JsonProperty("airline_name")
    private String airlineName;

    @JsonProperty("airline_iata")
    private String airlineIata;

    @JsonProperty("airline_icao")
    private String airlineIcao;

    @JsonProperty("flight_number")
    private String flightNumber;

    @JsonProperty("flight_iata")
    private String flightIata;

    @JsonProperty("flight_icao")
    private String flightIcao;
}