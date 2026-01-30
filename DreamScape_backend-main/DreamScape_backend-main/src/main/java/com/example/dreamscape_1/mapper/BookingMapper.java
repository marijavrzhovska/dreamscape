package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.request.BookingRequestDto;
import com.example.dreamscape_1.dto.response.BookingResponseDto;
import com.example.dreamscape_1.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class BookingMapper {

    @Autowired
    private FlightMapper flightMapper;

    public Booking toEntity(BookingRequestDto dto, User user, Flight flight, Hotel hotel, Taxi taxi) {
        if (dto == null) {
            return null;
        }

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setFlight(flight);
        booking.setHotel(hotel);
        booking.setTaxi(taxi);

        booking.setSeniorCount(dto.getSeniorCount());
        booking.setAdultCount(dto.getAdultCount());
        booking.setChildCount(dto.getChildCount());

        booking.setContactEmail(dto.getContactEmail());
        booking.setContactPhone(dto.getContactPhone());

        if (dto.getHotelNights() != null) {
            booking.setHotelNights(dto.getHotelNights());
        }

        calculatePrices(booking);

        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingDate(LocalDateTime.now());
        booking.setLastModified(LocalDateTime.now());

        return booking;
    }

    public BookingResponseDto toResponseDto(Booking booking) {
        if (booking == null) {
            return null;
        }

        BookingResponseDto dto = new BookingResponseDto();

        dto.setId(booking.getId());
        dto.setBookingReference(booking.getBookingReference());

        if (booking.getUser() != null) {
            dto.setUserFullName(booking.getUser().getFullName());
            dto.setUserEmail(booking.getUser().getEmail());
        }

        if (booking.getFlight() != null) {
            dto.setFlight(flightMapper.toResponseDto(booking.getFlight()));
        }

        if (booking.getHotel() != null) {
            dto.setHotelName(booking.getHotel().getName());
            dto.setHotelPricePerNight(booking.getHotel().getPricePerNight());
            dto.setHotelNights(booking.getHotelNights());
        }

        if (booking.getTaxi() != null) {
            dto.setTaxiProvider(booking.getTaxi().getProvider());
            dto.setTaxiType(booking.getTaxi().getType());
        }

        dto.setSeniorCount(booking.getSeniorCount());
        dto.setAdultCount(booking.getAdultCount());
        dto.setChildCount(booking.getChildCount());
        dto.setTotalPassengers(
                (booking.getSeniorCount() != null ? booking.getSeniorCount() : 0) +
                        (booking.getAdultCount() != null ? booking.getAdultCount() : 0) +
                        (booking.getChildCount() != null ? booking.getChildCount() : 0)
        );

        dto.setFlightPrice(booking.getFlightPrice());
        dto.setHotelPrice(booking.getHotelPrice());
        dto.setTaxiPrice(booking.getTaxiPrice());
        dto.setTotalPrice(booking.getTotalPrice());

        dto.setContactEmail(booking.getContactEmail());
        dto.setContactPhone(booking.getContactPhone());

        dto.setStatus(booking.getStatus());
        dto.setBookingDate(booking.getBookingDate());
        dto.setLastModified(booking.getLastModified());

        return dto;
    }

    private void calculatePrices(Booking booking) {
        int totalPassengers = booking.getSeniorCount() + booking.getAdultCount() + booking.getChildCount();

        if (booking.getFlight() != null && booking.getFlight().getBasePrice() != null) {
            BigDecimal basePrice = booking.getFlight().getBasePrice();
            BigDecimal flightPrice = basePrice.multiply(BigDecimal.valueOf(totalPassengers));
            booking.setFlightPrice(flightPrice);
        } else {
            booking.setFlightPrice(BigDecimal.ZERO);
        }

        if (booking.getHotel() != null && booking.getHotelNights() != null && booking.getHotelNights() > 0) {
            BigDecimal hotelPricePerNight = booking.getHotel().getPricePerNight();
            BigDecimal hotelPrice = hotelPricePerNight.multiply(BigDecimal.valueOf(booking.getHotelNights()));
            booking.setHotelPrice(hotelPrice);
        } else {
            booking.setHotelPrice(BigDecimal.ZERO);
        }

        if (booking.getTaxi() != null) {
            booking.setTaxiPrice(booking.getTaxi().getPrice());
        } else {
            booking.setTaxiPrice(BigDecimal.ZERO);
        }

        BigDecimal totalPrice = booking.getFlightPrice()
                .add(booking.getHotelPrice())
                .add(booking.getTaxiPrice());
        booking.setTotalPrice(totalPrice);
    }
}