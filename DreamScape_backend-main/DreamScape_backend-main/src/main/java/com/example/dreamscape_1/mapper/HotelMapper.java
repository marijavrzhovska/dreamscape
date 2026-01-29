package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.response.HotelResponseDto;
import com.example.dreamscape_1.models.Hotel;
import org.springframework.stereotype.Component;

@Component
public class HotelMapper {

    public HotelResponseDto toResponseDto(Hotel hotel) {
        if (hotel == null) {
            return null;
        }

        HotelResponseDto dto = new HotelResponseDto();
        dto.setId(hotel.getId());
        dto.setName(hotel.getName());
        dto.setPricePerNight(hotel.getPricePerNight());
        dto.setCity(hotel.getCity());
        dto.setImageUrl(hotel.getImageUrl());

        return dto;
    }
}