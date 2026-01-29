package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.response.TaxiResponseDto;
import com.example.dreamscape_1.service.TaxiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taxis")
@Tag(name = "Taxis", description = "Taxi management API")
@CrossOrigin(origins = "*")
public class TaxiController {

    private static final Logger logger = LoggerFactory.getLogger(TaxiController.class);

    @Autowired
    private TaxiService taxiService;

    /**
     * Земи сите такси
     * GET /api/taxis
     */
    @GetMapping
    @Operation(summary = "Get all taxis", description = "Get all available taxis")
    public ResponseEntity<List<TaxiResponseDto>> getAllTaxis() {
        logger.info("Getting all taxis");
        List<TaxiResponseDto> taxis = taxiService.getAllTaxis();
        return ResponseEntity.ok(taxis);
    }

    /**
     * Земи такси по ID
     * GET /api/taxis/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get taxi by ID", description = "Get taxi details by ID")
    public ResponseEntity<TaxiResponseDto> getTaxiById(@PathVariable Long id) {
        logger.info("Getting taxi by id: {}", id);
        TaxiResponseDto taxi = taxiService.getTaxiById(id);
        return ResponseEntity.ok(taxi);
    }

    /**
     * Земи најевтини такси
     * GET /api/taxis/cheapest
     */
    @GetMapping("/cheapest")
    @Operation(summary = "Get cheapest taxis", description = "Get taxis sorted by price (cheapest first)")
    public ResponseEntity<List<TaxiResponseDto>> getCheapestTaxis() {
        logger.info("Getting cheapest taxis");
        List<TaxiResponseDto> taxis = taxiService.getCheapestTaxis();
        return ResponseEntity.ok(taxis);
    }
}
