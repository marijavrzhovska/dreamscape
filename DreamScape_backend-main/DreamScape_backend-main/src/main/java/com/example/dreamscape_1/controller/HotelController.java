package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.response.HotelResponseDto;
import com.example.dreamscape_1.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@Tag(name = "Hotels", description = "Hotel management API")
@CrossOrigin(origins = "*")
public class HotelController {

    private static final Logger logger = LoggerFactory.getLogger(HotelController.class);

    @Autowired
    private HotelService hotelService;

    /**
     * Земи сите хотели
     * GET /api/hotels
     */
    @GetMapping
    @Operation(summary = "Get all hotels", description = "Get all hotels")
    public ResponseEntity<List<HotelResponseDto>> getAllHotels() {
        logger.info("Getting all hotels");
        List<HotelResponseDto> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(hotels);
    }

    /**
     * Земи хотел по ID
     * GET /api/hotels/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Get hotel details by ID")
    public ResponseEntity<HotelResponseDto> getHotelById(@PathVariable Long id) {
        logger.info("Getting hotel by id: {}", id);
        HotelResponseDto hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(hotel);
    }

    /**
     * Земи хотели по град
     * GET /api/hotels/city/{city}
     */
    @GetMapping("/city/{city}")
    @Operation(summary = "Get hotels by city", description = "Get all hotels in a city")
    public ResponseEntity<List<HotelResponseDto>> getHotelsByCity(@PathVariable String city) {
        logger.info("Getting hotels by city: {}", city);
        List<HotelResponseDto> hotels = hotelService.getHotelsByCity(city);
        return ResponseEntity.ok(hotels);
    }
}