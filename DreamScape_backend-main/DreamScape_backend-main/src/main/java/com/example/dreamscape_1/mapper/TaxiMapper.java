package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.response.TaxiResponseDto;
import com.example.dreamscape_1.models.Taxi;
import org.springframework.stereotype.Component;

@Component
public class TaxiMapper {

    public TaxiResponseDto toResponseDto(Taxi taxi) {
        if (taxi == null) {
            return null;
        }

        TaxiResponseDto dto = new TaxiResponseDto();
        dto.setId(taxi.getId());
        dto.setProvider(taxi.getProvider());
        dto.setType(taxi.getType());
        dto.setPrice(taxi.getPrice());
        dto.setImageUrl(taxi.getImageUrl());
        dto.setEstimatedTime(taxi.getEstimatedTime());

        return dto;
    }
}