package com.example.dreamscape_1.dto.aviationstack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AviationStackFlightResponse {

    @JsonProperty("pagination")
    private PaginationDto pagination;

    @JsonProperty("data")
    private List<FlightDataDto> data;
}