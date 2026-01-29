package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FlightInfoDto {

    @JsonProperty("number")
    private String number;

    @JsonProperty("iata")
    private String iata;

    @JsonProperty("icao")
    private String icao;

    @JsonProperty("codeshared")
    private CodesharedDto codeshared;
}