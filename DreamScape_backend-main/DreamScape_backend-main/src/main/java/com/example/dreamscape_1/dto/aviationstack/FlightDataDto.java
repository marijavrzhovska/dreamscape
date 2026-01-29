package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FlightDataDto {

    @JsonProperty("flight_date")
    private String flightDate;

    @JsonProperty("flight_status")
    private String flightStatus;

    @JsonProperty("departure")
    private DepartureDto departure;

    @JsonProperty("arrival")
    private ArrivalDto arrival;

    @JsonProperty("airline")
    private AirlineDto airline;

    @JsonProperty("flight")
    private FlightInfoDto flight;

    @JsonProperty("aircraft")
    private AircraftDto aircraft;

    @JsonProperty("live")
    private LiveDto live;
}