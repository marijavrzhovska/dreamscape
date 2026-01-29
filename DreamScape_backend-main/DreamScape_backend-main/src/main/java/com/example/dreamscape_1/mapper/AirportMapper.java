package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.aviationstack.ArrivalDto;
import com.example.dreamscape_1.dto.aviationstack.DepartureDto;
import com.example.dreamscape_1.dto.response.AirportResponseDto;
import com.example.dreamscape_1.models.Airport;
import org.springframework.stereotype.Component;

@Component
public class AirportMapper {

    public Airport departureToEntity(DepartureDto dto) {
        if (dto == null) {
            return null;
        }

        Airport airport = new Airport();
        airport.setIataCode(dto.getIata());
        airport.setIcaoCode(dto.getIcao());
        airport.setName(dto.getAirport());
        airport.setTimezone(dto.getTimezone());

        return airport;
    }

    public Airport arrivalToEntity(ArrivalDto dto) {
        if (dto == null) {
            return null;
        }

        Airport airport = new Airport();
        airport.setIataCode(dto.getIata());
        airport.setIcaoCode(dto.getIcao());
        airport.setName(dto.getAirport());
        airport.setTimezone(dto.getTimezone());

        return airport;
    }

    public AirportResponseDto toResponseDto(Airport airport) {
        if (airport == null) {
            return null;
        }

        AirportResponseDto dto = new AirportResponseDto();
        dto.setId(airport.getId());
        dto.setIataCode(airport.getIataCode());
        dto.setIcaoCode(airport.getIcaoCode());
        dto.setName(airport.getName());
        dto.setCity(airport.getCity());
        dto.setCountry(airport.getCountry());
        dto.setTimezone(airport.getTimezone());
        dto.setLatitude(airport.getLatitude());
        dto.setLongitude(airport.getLongitude());

        return dto;
    }

    public void updateEntity(Airport existing, Airport newData) {
        if (newData.getName() != null) {
            existing.setName(newData.getName());
        }
        if (newData.getIcaoCode() != null) {
            existing.setIcaoCode(newData.getIcaoCode());
        }
        if (newData.getCity() != null) {
            existing.setCity(newData.getCity());
        }
        if (newData.getCountry() != null) {
            existing.setCountry(newData.getCountry());
        }
        if (newData.getTimezone() != null) {
            existing.setTimezone(newData.getTimezone());
        }
        if (newData.getLatitude() != null) {
            existing.setLatitude(newData.getLatitude());
        }
        if (newData.getLongitude() != null) {
            existing.setLongitude(newData.getLongitude());
        }
    }
}