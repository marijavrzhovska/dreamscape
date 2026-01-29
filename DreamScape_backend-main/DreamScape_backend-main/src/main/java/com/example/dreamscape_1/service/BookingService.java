package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.request.BookingRequestDto;
import com.example.dreamscape_1.dto.response.BookingResponseDto;
import com.example.dreamscape_1.mapper.BookingMapper;
import com.example.dreamscape_1.models.*;
import com.example.dreamscape_1.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private TaxiRepository taxiRepository;

    @Autowired
    private BookingMapper bookingMapper;

    @Transactional
    public BookingResponseDto createBooking(BookingRequestDto requestDto) {
        logger.info("Creating new booking for user {} and flight {}", requestDto.getUserId(), requestDto.getFlightId());

        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + requestDto.getUserId()));

        Flight flight = flightRepository.findById(requestDto.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + requestDto.getFlightId()));

        Hotel hotel = null;
        if (requestDto.getHotelId() != null) {
            hotel = hotelRepository.findById(requestDto.getHotelId())
                    .orElseThrow(() -> new RuntimeException("Hotel not found with id: " + requestDto.getHotelId()));
        }

        Taxi taxi = null;
        if (requestDto.getTaxiId() != null) {
            taxi = taxiRepository.findById(requestDto.getTaxiId())
                    .orElseThrow(() -> new RuntimeException("Taxi not found with id: " + requestDto.getTaxiId()));
        }

        Booking booking = bookingMapper.toEntity(requestDto, user, flight, hotel, taxi);

        Booking savedBooking = bookingRepository.save(booking);

        logger.info("Booking created successfully with reference: {}", savedBooking.getBookingReference());

        return bookingMapper.toResponseDto(savedBooking);
    }

    public BookingResponseDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));

        return bookingMapper.toResponseDto(booking);
    }

    public BookingResponseDto getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new RuntimeException("Booking not found with reference: " + reference));

        return bookingMapper.toResponseDto(booking);
    }

    public List<BookingResponseDto> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<BookingResponseDto> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatusOrderByBookingDateDesc(status).stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingResponseDto confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setLastModified(LocalDateTime.now());

        Booking updated = bookingRepository.save(booking);
        logger.info("Booking {} confirmed", booking.getBookingReference());

        return bookingMapper.toResponseDto(updated);
    }

    @Transactional
    public BookingResponseDto cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setLastModified(LocalDateTime.now());

        Booking updated = bookingRepository.save(booking);
        logger.info("Booking {} cancelled", booking.getBookingReference());

        return bookingMapper.toResponseDto(updated);
    }

    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<BookingResponseDto> searchBookings(String search) {
        return bookingRepository.searchBookings(search).stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}