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

@RestController
@RequestMapping("/api/airports")
@Tag(name = "Airports", description = "Airport management API")
@CrossOrigin(origins = "*")
public class AirportController {

    private static final Logger logger = LoggerFactory.getLogger(AirportController.class);

    @Autowired
    private AirportService airportService;

    /**
     * Земи сите аеродроми
     * GET /api/airports
     */
    @GetMapping
    @Operation(summary = "Get all airports", description = "Get all airports from database")
    public ResponseEntity<List<AirportResponseDto>> getAllAirports() {
        logger.info("Getting all airports");
        List<AirportResponseDto> airports = airportService.getAllAirports();
        return ResponseEntity.ok(airports);
    }

    /**
     * Земи аеродром по ID
     * GET /api/airports/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get airport by ID", description = "Get airport details by ID")
    public ResponseEntity<AirportResponseDto> getAirportById(@PathVariable Long id) {
        logger.info("Getting airport by id: {}", id);
        AirportResponseDto airport = airportService.getAirportById(id);
        return ResponseEntity.ok(airport);
    }

    /**
     * Земи аеродром по IATA код
     * GET /api/airports/iata/{iataCode}
     */
    @GetMapping("/iata/{iataCode}")
    @Operation(summary = "Get airport by IATA code", description = "Get airport by IATA code (e.g., SKP)")
    public ResponseEntity<AirportResponseDto> getAirportByIata(@PathVariable String iataCode) {
        logger.info("Getting airport by IATA: {}", iataCode);
        AirportResponseDto airport = airportService.getAirportByIata(iataCode);
        return ResponseEntity.ok(airport);
    }

    /**
     * Пребарај аеродроми
     * GET /api/airports/search?q=Skopje
     */
    @GetMapping("/search")
    @Operation(summary = "Search airports", description = "Search airports by name, city, or IATA code")
    public ResponseEntity<List<AirportResponseDto>> searchAirports(
            @RequestParam(name = "q") String search
    ) {
        logger.info("Searching airports: {}", search);
        List<AirportResponseDto> airports = airportService.searchAirports(search);
        return ResponseEntity.ok(airports);
    }

    /**
     * Земи аеродроми по град
     * GET /api/airports/city/{city}
     */
    @GetMapping("/city/{city}")
    @Operation(summary = "Get airports by city", description = "Get all airports in a city")
    public ResponseEntity<List<AirportResponseDto>> getAirportsByCity(@PathVariable String city) {
        logger.info("Getting airports by city: {}", city);
        List<AirportResponseDto> airports = airportService.getAirportsByCity(city);
        return ResponseEntity.ok(airports);
    }

    /**
     * Земи аеродроми по земја
     * GET /api/airports/country/{country}
     */
    @GetMapping("/country/{country}")
    @Operation(summary = "Get airports by country", description = "Get all airports in a country")
    public ResponseEntity<List<AirportResponseDto>> getAirportsByCountry(@PathVariable String country) {
        logger.info("Getting airports by country: {}", country);
        List<AirportResponseDto> airports = airportService.getAirportsByCountry(country);
        return ResponseEntity.ok(airports);
    }
}