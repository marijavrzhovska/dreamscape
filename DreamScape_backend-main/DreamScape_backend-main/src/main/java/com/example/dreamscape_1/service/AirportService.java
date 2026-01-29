package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.response.AirportResponseDto;
import com.example.dreamscape_1.mapper.AirportMapper;
import com.example.dreamscape_1.models.Airport;
import com.example.dreamscape_1.repository.AirportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AirportService {

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private AirportMapper airportMapper;

    public void addAirports(List<Airport> airports) {
        for (Airport airport : airports) {
            airportRepository.findByIataCode(airport.getIataCode())
                    .orElseGet(() -> airportRepository.save(airport));
        }
    }

    public List<AirportResponseDto> getAllAirports() {
        return airportRepository.findAll().stream()
                .map(airportMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public AirportResponseDto getAirportById(Long id) {
        Airport airport = airportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Airport not found with id: " + id));

        return airportMapper.toResponseDto(airport);
    }

    public AirportResponseDto getAirportByIata(String iataCode) {
        Airport airport = airportRepository.findByIataCode(iataCode)
                .orElseThrow(() -> new RuntimeException("Airport not found with IATA code: " + iataCode));

        return airportMapper.toResponseDto(airport);
    }

    public List<AirportResponseDto> searchAirports(String search) {
        return airportRepository.searchAirports(search).stream()
                .map(airportMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<AirportResponseDto> getAirportsByCity(String city) {
        return airportRepository.findByCityContainingIgnoreCase(city).stream()
                .map(airportMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<AirportResponseDto> getAirportsByCountry(String country) {
        return airportRepository.findByCountryContainingIgnoreCase(country).stream()
                .map(airportMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}