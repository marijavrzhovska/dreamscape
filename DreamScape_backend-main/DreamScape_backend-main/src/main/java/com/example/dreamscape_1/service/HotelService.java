package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.response.HotelResponseDto;
import com.example.dreamscape_1.mapper.HotelMapper;
import com.example.dreamscape_1.repository.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private HotelMapper hotelMapper;

    public List<HotelResponseDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<HotelResponseDto> getHotelsByCity(String city) {
        return hotelRepository.findByCityContainingIgnoreCase(city).stream()
                .map(hotelMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public HotelResponseDto getHotelById(Long id) {
        return hotelMapper.toResponseDto(
                hotelRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Hotel not found"))
        );
    }
}