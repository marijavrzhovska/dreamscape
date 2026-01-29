package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.response.TaxiResponseDto;
import com.example.dreamscape_1.mapper.TaxiMapper;
import com.example.dreamscape_1.repository.TaxiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaxiService {

    @Autowired
    private TaxiRepository taxiRepository;

    @Autowired
    private TaxiMapper taxiMapper;

    public List<TaxiResponseDto> getAllTaxis() {
        return taxiRepository.findAll().stream()
                .map(taxiMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public TaxiResponseDto getTaxiById(Long id) {
        return taxiMapper.toResponseDto(
                taxiRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Taxi not found"))
        );
    }

    public List<TaxiResponseDto> getCheapestTaxis() {
        return taxiRepository.findAllByOrderByPriceAsc().stream()
                .map(taxiMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}