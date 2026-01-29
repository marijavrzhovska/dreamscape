package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.aviationstack.AirlineDto;
import com.example.dreamscape_1.models.Airline;
import org.springframework.stereotype.Component;

@Component
public class AirlineMapper {

    public Airline toEntity(AirlineDto dto) {
        if (dto == null) {
            return null;
        }

        Airline airline = new Airline();
        airline.setIataCode(dto.getIata());
        airline.setIcaoCode(dto.getIcao());
        airline.setName(dto.getName());

        return airline;
    }

    public void updateEntity(Airline existing, Airline newData) {
        if (newData.getName() != null) {
            existing.setName(newData.getName());
        }
        if (newData.getIcaoCode() != null) {
            existing.setIcaoCode(newData.getIcaoCode());
        }
        if (newData.getCountry() != null) {
            existing.setCountry(newData.getCountry());
        }
        if (newData.getLogoUrl() != null) {
            existing.setLogoUrl(newData.getLogoUrl());
        }
    }
}