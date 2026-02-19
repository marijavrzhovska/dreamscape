package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.response.AirportResponseDto;
import com.example.dreamscape_1.service.AirportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = {"*", "*"})
@RestController
@RequestMapping("/api/airports")
@Tag(name = "Airports", description = "Airport management API")
public class AirportController {

    private static final Logger logger = LoggerFactory.getLogger(AirportController.class);

    @Autowired
    private AirportService airportService;

    @GetMapping
    @Operation(summary = "Get all airports", description = "Get all airports from database")
    public ResponseEntity<List<AirportResponseDto>> getAllAirports() {
        logger.info("Getting all airports");
        List<AirportResponseDto> airports = airportService.getAllAirports();
        return ResponseEntity.ok(airports);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get airport by ID", description = "Get airport details by ID")
    public ResponseEntity<AirportResponseDto> getAirportById(@PathVariable Long id) {
        logger.info("Getting airport by id: {}", id);
        AirportResponseDto airport = airportService.getAirportById(id);
        return ResponseEntity.ok(airport);
    }

    @GetMapping("/iata/{iataCode}")
    @Operation(summary = "Get airport by IATA code", description = "Get airport by IATA code (e.g., SKP)")
    public ResponseEntity<AirportResponseDto> getAirportByIata(@PathVariable String iataCode) {
        logger.info("Getting airport by IATA: {}", iataCode);
        AirportResponseDto airport = airportService.getAirportByIata(iataCode);
        return ResponseEntity.ok(airport);
    }

    @GetMapping("/search")
    @Operation(summary = "Search airports", description = "Search airports by name, city, or IATA code")
    public ResponseEntity<List<AirportResponseDto>> searchAirports(
            @RequestParam(name = "q") String search
    ) {
        logger.info("Searching airports: {}", search);
        List<AirportResponseDto> airports = airportService.searchAirports(search);
        return ResponseEntity.ok(airports);
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Get airports by city", description = "Get all airports in a city")
    public ResponseEntity<List<AirportResponseDto>> getAirportsByCity(@PathVariable String city) {
        logger.info("Getting airports by city: {}", city);
        List<AirportResponseDto> airports = airportService.getAirportsByCity(city);
        return ResponseEntity.ok(airports);
    }

    @GetMapping("/country/{country}")
    @Operation(summary = "Get airports by country", description = "Get all airports in a country")
    public ResponseEntity<List<AirportResponseDto>> getAirportsByCountry(@PathVariable String country) {
        logger.info("Getting airports by country: {}", country);
        List<AirportResponseDto> airports = airportService.getAirportsByCountry(country);
        return ResponseEntity.ok(airports);
    }
}