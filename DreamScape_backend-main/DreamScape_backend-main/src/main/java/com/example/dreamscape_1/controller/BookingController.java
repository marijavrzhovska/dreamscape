package com.example.dreamscape_1.controller;

import com.example.dreamscape_1.dto.request.BookingRequestDto;
import com.example.dreamscape_1.dto.response.BookingResponseDto;
import com.example.dreamscape_1.models.BookingStatus;
import com.example.dreamscape_1.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Booking management API")
@CrossOrigin(origins = "*")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create booking", description = "Create a new booking")
    public ResponseEntity<BookingResponseDto> createBooking(
            @Valid @RequestBody BookingRequestDto requestDto
    ) {
        logger.info("Creating new booking for user {} and flight {}",
                requestDto.getUserId(), requestDto.getFlightId());

        BookingResponseDto booking = bookingService.createBooking(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID", description = "Get booking details by ID")
    public ResponseEntity<BookingResponseDto> getBookingById(@PathVariable Long id) {
        logger.info("Getting booking by id: {}", id);
        BookingResponseDto booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Get booking by reference", description = "Get booking by reference number")
    public ResponseEntity<BookingResponseDto> getBookingByReference(@PathVariable String reference) {
        logger.info("Getting booking by reference: {}", reference);
        BookingResponseDto booking = bookingService.getBookingByReference(reference);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get bookings by user", description = "Get all bookings for a user")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByUser(@PathVariable Long userId) {
        logger.info("Getting bookings for user: {}", userId);
        List<BookingResponseDto> bookings = bookingService.getBookingsByUserId(userId);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping
    @Operation(summary = "Get all bookings", description = "Get all bookings")
    public ResponseEntity<List<BookingResponseDto>> getAllBookings() {
        logger.info("Getting all bookings");
        List<BookingResponseDto> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get bookings by status", description = "Get bookings by status")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByStatus(@PathVariable String status) {
        logger.info("Getting bookings by status: {}", status);
        BookingStatus bookingStatus = BookingStatus.valueOf(status.toUpperCase());
        List<BookingResponseDto> bookings = bookingService.getBookingsByStatus(bookingStatus);
        return ResponseEntity.ok(bookings);
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "Confirm booking", description = "Confirm a pending booking")
    public ResponseEntity<BookingResponseDto> confirmBooking(@PathVariable Long id) {
        logger.info("Confirming booking: {}", id);
        BookingResponseDto booking = bookingService.confirmBooking(id);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel booking", description = "Cancel a booking")
    public ResponseEntity<BookingResponseDto> cancelBooking(@PathVariable Long id) {
        logger.info("Cancelling booking: {}", id);
        BookingResponseDto booking = bookingService.cancelBooking(id);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/search")
    @Operation(summary = "Search bookings", description = "Search bookings by reference, user name, or email")
    public ResponseEntity<List<BookingResponseDto>> searchBookings(
            @RequestParam(name = "q") String search
    ) {
        logger.info("Searching bookings: {}", search);
        List<BookingResponseDto> bookings = bookingService.searchBookings(search);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadBookingPdf(@PathVariable Long id) {
        logger.info("Downloading PDF for booking id: {}", id);

        BookingResponseDto booking = bookingService.getBookingById(id);
        byte[] pdfBytes = bookingService.generateBookingPdf(booking);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Booking_" + booking.getBookingReference() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(pdfBytes);
    }
}