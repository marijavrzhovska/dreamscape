package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.request.FlightSearchRequestDto;
import com.example.dreamscape_1.dto.response.FlightResponseDto;
import com.example.dreamscape_1.models.FlightStatus;
import com.example.dreamscape_1.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flights", description = "Flight management API")
@CrossOrigin(origins = "*")
public class FlightController {

    private static final Logger logger = LoggerFactory.getLogger(FlightController.class);

    @Autowired
    private FlightService flightService;

    /**
     * Пребарај летови
     * GET /api/flights/search?departureIata=SKP&arrivalIata=VIE&flightDate=2024-02-15
     */
    @GetMapping("/search")
    @Operation(summary = "Search flights", description = "Search flights by departure, arrival, and date")
    public ResponseEntity<List<FlightResponseDto>> searchFlights(
            @RequestParam(required = false) String departureIata,
            @RequestParam(required = false) String arrivalIata,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate flightDate,
            @RequestParam(required = false) String airlineIata,
            @RequestParam(required = false) String flightStatus,
            @RequestParam(defaultValue = "100") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset
    ) {
        logger.info("Searching flights: dep={}, arr={}, date={}", departureIata, arrivalIata, flightDate);

        FlightSearchRequestDto searchRequest = new FlightSearchRequestDto();
        searchRequest.setDepartureIata(departureIata);
        searchRequest.setArrivalIata(arrivalIata);
        searchRequest.setFlightDate(flightDate);
        searchRequest.setAirlineIata(airlineIata);
        searchRequest.setFlightStatus(flightStatus);
        searchRequest.setLimit(limit);
        searchRequest.setOffset(offset);

        List<FlightResponseDto> flights = flightService.searchFlights(searchRequest);

        return ResponseEntity.ok(flights);
    }

    /**
     * Синхронизирај летови од AviationStack API
     * POST /api/flights/sync?departureIata=SKP&arrivalIata=VIE&flightDate=2024-02-15
     */
    @PostMapping("/sync")
    @Operation(summary = "Sync flights from API", description = "Fetch and sync flights from AviationStack API")
    public ResponseEntity<String> syncFlights(
            @RequestParam(required = false) String departureIata,
            @RequestParam(required = false) String arrivalIata,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate flightDate,
            @RequestParam(defaultValue = "100") Integer limit
    ) {
        logger.info("Syncing flights from API: dep={}, arr={}, date={}", departureIata, arrivalIata, flightDate);

        flightService.syncFlightsFromAPI(departureIata, arrivalIata, flightDate, limit);

        return ResponseEntity.ok("Flights synced successfully");
    }

    /**
     * Земи сите летови од базата
     * GET /api/flights
     */
    @GetMapping
    @Operation(summary = "Get all flights", description = "Get all flights from database")
    public ResponseEntity<List<FlightResponseDto>> getAllFlights() {
        logger.info("Getting all flights");
        List<FlightResponseDto> flights = flightService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    /**
     * Земи лет по ID
     * GET /api/flights/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get flight by ID", description = "Get flight details by ID")
    public ResponseEntity<FlightResponseDto> getFlightById(@PathVariable Long id) {
        logger.info("Getting flight by id: {}", id);
        FlightResponseDto flight = flightService.getFlightById(id);
        return ResponseEntity.ok(flight);
    }

    /**
     * Земи летови по статус
     * GET /api/flights/status/{status}
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get flights by status", description = "Get flights by flight status")
    public ResponseEntity<List<FlightResponseDto>> getFlightsByStatus(
            @PathVariable String status
    ) {
        logger.info("Getting flights by status: {}", status);
        FlightStatus flightStatus = FlightStatus.fromApiString(status);
        List<FlightResponseDto> flights = flightService.getFlightsByStatus(flightStatus);
        return ResponseEntity.ok(flights);
    }

    /**
     * Земи активни летови (во воздух)
     * GET /api/flights/active
     */
    @GetMapping("/active")
    @Operation(summary = "Get active flights", description = "Get flights currently in the air")
    public ResponseEntity<List<FlightResponseDto>> getActiveFlights() {
        logger.info("Getting active flights");
        List<FlightResponseDto> flights = flightService.getActiveFlights();
        return ResponseEntity.ok(flights);
    }

    /**
     * Земи најевтини летови за рута
     * GET /api/flights/cheapest?departureIata=SKP&arrivalIata=VIE&limit=10
     */
    @GetMapping("/cheapest")
    @Operation(summary = "Get cheapest flights", description = "Get cheapest flights for a route")
    public ResponseEntity<List<FlightResponseDto>> getCheapestFlights(
            @RequestParam String departureIata,
            @RequestParam String arrivalIata,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        logger.info("Getting cheapest flights: {} -> {}", departureIata, arrivalIata);
        List<FlightResponseDto> flights = flightService.getCheapestFlights(departureIata, arrivalIata, limit);
        return ResponseEntity.ok(flights);
    }
    // ne mozhe da se koristi poradi free plan na aviationstack **********************************************
    @PostMapping("/sync-single")
    @Operation(summary = "Sync single flight from API", description = "Fetch and sync a single flight by IATA code and date")
    public ResponseEntity<FlightResponseDto> syncSingleFlight(
            @RequestParam String flightIata,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate flightDate
    ) {
        logger.info("Syncing single flight: {} on {}", flightIata, flightDate);

        FlightResponseDto flight = flightService.syncSingleFlight(flightIata, flightDate);

        if (flight == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }

        return ResponseEntity.ok(flight);
    }

    /**
     * Избриши стари летови
     * DELETE /api/flights/old?beforeDate=2024-01-01
     */
    @DeleteMapping("/old")
    @Operation(summary = "Delete old flights", description = "Delete flights older than specified date")
    public ResponseEntity<String> deleteOldFlights(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beforeDate
    ) {
        logger.info("Deleting flights older than: {}", beforeDate);
        flightService.deleteOldFlights(beforeDate);
        return ResponseEntity.ok("Old flights deleted successfully");
    }
}