package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.request.FlightSearchRequestDto;
import com.example.dreamscape_1.dto.response.FlightResponseDto;
import com.example.dreamscape_1.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flights", description = "Flight management API (AirLabs)")
@CrossOrigin(origins = "*")
public class FlightController {

    private static final Logger logger =
            LoggerFactory.getLogger(FlightController.class);

    @Autowired
    private FlightService flightService;

    // =========================================
    // SEARCH FLIGHTS
    // =========================================

    @GetMapping("/search")
    @Operation(summary = "Search flights",
            description = "Search flights by departure, arrival, and date")
    public ResponseEntity<List<FlightResponseDto>> searchFlights(
            @RequestParam(required = false) String departureIata,
            @RequestParam(required = false) String arrivalIata,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate flightDate,
            @RequestParam(defaultValue = "100") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset
    ) {

        logger.info("Searching flights: dep={}, arr={}, date={}",
                departureIata, arrivalIata, flightDate);

        FlightSearchRequestDto searchRequest =
                new FlightSearchRequestDto();

        searchRequest.setDepartureIata(departureIata);
        searchRequest.setArrivalIata(arrivalIata);
        searchRequest.setFlightDate(flightDate);
        searchRequest.setLimit(limit);
        searchRequest.setOffset(offset);

        List<FlightResponseDto> flights =
                flightService.searchFlights(searchRequest);

        return ResponseEntity.ok(flights);
    }

    // =========================================
    // MANUAL SYNC FROM AIRLABS
    // =========================================

    @PostMapping("/sync")
    @Operation(summary = "Sync flights from AirLabs API", description = "Fetch and sync flights from AirLabs API")
    public ResponseEntity<String> syncFlights(
            @RequestParam String departureIata,
            @RequestParam String arrivalIata,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate flightDate,
            @RequestParam(defaultValue = "100") Integer limit
    ) {
        // Ако не е даден датум, користиме денешен
        if (flightDate == null) {
            flightDate = LocalDate.now();
        }

        logger.info("Syncing flights from AirLabs: {} -> {} on {}", departureIata, arrivalIata, flightDate);

        flightService.syncFlightsFromAPI(
                departureIata,
                arrivalIata,
                flightDate,
                limit
        );

        return ResponseEntity.ok("Flights synced successfully from AirLabs");
    }

    // =========================================
    // GET ALL FLIGHTS FROM DB
    // =========================================

    @GetMapping
    @Operation(summary = "Get all flights",
            description = "Get all flights stored in database")
    public ResponseEntity<List<FlightResponseDto>> getAllFlights() {

        logger.info("Getting all flights from DB");

        List<FlightResponseDto> flights =
                flightService.getAllFlights();

        return ResponseEntity.ok(flights);
    }
}
