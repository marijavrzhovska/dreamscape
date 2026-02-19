package com.example.dreamscape_1.dto.airlabs;

import com.example.dreamscape_1.dto.airlabs.AirLabsFlightDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AirLabsFlightResponse {

    @JsonProperty("response")
    private List<AirLabsFlightDto> response;

    public AirLabsFlightResponse() {
    }

    public List<AirLabsFlightDto> getResponse() {
        return response;
    }

    public void setResponse(List<AirLabsFlightDto> response) {
        this.response = response;
    }

    @Override
    public String toString() {
        return "AirLabsFlightResponse{" +
                "response=" + response +
                '}';
    }
}
