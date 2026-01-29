package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ArrivalDto {

    @JsonProperty("airport")
    private String airport;

    @JsonProperty("timezone")
    private String timezone;

    @JsonProperty("iata")
    private String iata;

    @JsonProperty("icao")
    private String icao;

    @JsonProperty("terminal")
    private String terminal;

    @JsonProperty("gate")
    private String gate;

    @JsonProperty("baggage")
    private String baggage;

    @JsonProperty("delay")
    private Integer delay;

    @JsonProperty("scheduled")
    private String scheduled;

    @JsonProperty("estimated")
    private String estimated;

    @JsonProperty("actual")
    private String actual;

    @JsonProperty("estimated_runway")
    private String estimatedRunway;

    @JsonProperty("actual_runway")
    private String actualRunway;
}