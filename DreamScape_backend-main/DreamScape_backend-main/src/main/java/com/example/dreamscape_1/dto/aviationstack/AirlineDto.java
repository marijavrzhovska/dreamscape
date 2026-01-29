package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AirlineDto {

    @JsonProperty("name")
    private String name;

    @JsonProperty("iata")
    private String iata;

    @JsonProperty("icao")
    private String icao;
}