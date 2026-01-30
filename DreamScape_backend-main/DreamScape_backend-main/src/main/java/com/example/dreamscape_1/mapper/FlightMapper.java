package com.example.dreamscape_1.mapper;

import com.example.dreamscape_1.dto.aviationstack.*;
import com.example.dreamscape_1.dto.response.FlightResponseDto;
import com.example.dreamscape_1.models.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Random;

@Component
public class FlightMapper {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    private static final Random random = new Random();

    public Flight toEntity(FlightDataDto dto, Airline airline, Airport departureAirport, Airport arrivalAirport) {
        if (dto == null) {
            return null;
        }

        Flight flight = new Flight();

        if (dto.getFlight() != null) {
            flight.setFlightNumber(dto.getFlight().getNumber());
            flight.setFlightIata(dto.getFlight().getIata());
            flight.setFlightIcao(dto.getFlight().getIcao());
        }

        flight.setFlightDate(parseDate(dto.getFlightDate()));
        flight.setFlightStatus(FlightStatus.fromApiString(dto.getFlightStatus()));

        flight.setAirline(airline);

        flight.setDepartureAirport(departureAirport);
        flight.setArrivalAirport(arrivalAirport);

        if (dto.getDeparture() != null) {
            DepartureDto dep = dto.getDeparture();
            flight.setDepartureTimezone(dep.getTimezone());
            flight.setDepartureTerminal(dep.getTerminal());
            flight.setDepartureGate(dep.getGate());
            flight.setDepartureDelay(dep.getDelay());
            flight.setDepartureScheduled(parseDateTime(dep.getScheduled()));
            flight.setDepartureEstimated(parseDateTime(dep.getEstimated()));
            flight.setDepartureActual(parseDateTime(dep.getActual()));
            flight.setDepartureEstimatedRunway(parseDateTime(dep.getEstimatedRunway()));
            flight.setDepartureActualRunway(parseDateTime(dep.getActualRunway()));
        }

        if (dto.getArrival() != null) {
            ArrivalDto arr = dto.getArrival();
            flight.setArrivalTimezone(arr.getTimezone());
            flight.setArrivalTerminal(arr.getTerminal());
            flight.setArrivalGate(arr.getGate());
            flight.setArrivalBaggage(arr.getBaggage());
            flight.setArrivalDelay(arr.getDelay());
            flight.setArrivalScheduled(parseDateTime(arr.getScheduled()));
            flight.setArrivalEstimated(parseDateTime(arr.getEstimated()));
            flight.setArrivalActual(parseDateTime(arr.getActual()));
            flight.setArrivalEstimatedRunway(parseDateTime(arr.getEstimatedRunway()));
            flight.setArrivalActualRunway(parseDateTime(arr.getActualRunway()));
        }

        if (dto.getAircraft() != null) {
            AircraftDto aircraft = dto.getAircraft();
            flight.setAircraftRegistration(aircraft.getRegistration());
            flight.setAircraftIata(aircraft.getIata());
            flight.setAircraftIcao(aircraft.getIcao());
            flight.setAircraftIcao24(aircraft.getIcao24());
        }

        if (dto.getLive() != null) {
            LiveDto live = dto.getLive();
            flight.setLiveUpdated(parseDateTime(live.getUpdated()));
            flight.setLiveLatitude(live.getLatitude());
            flight.setLiveLongitude(live.getLongitude());
            flight.setLiveAltitude(live.getAltitude());
            flight.setLiveDirection(live.getDirection());
            flight.setLiveSpeedHorizontal(live.getSpeedHorizontal());
            flight.setLiveSpeedVertical(live.getSpeedVertical());
            flight.setLiveIsGround(live.getIsGround());
        }

        flight.setBasePrice(generateBasePrice(flight));
        flight.setAvailableSeats(generateAvailableSeats());

        flight.setApiSource("aviationstack");
        flight.setLastSyncedAt(LocalDateTime.now());

        return flight;
    }

    private BigDecimal generateBasePrice(Flight flight) {

        BigDecimal basePrice = BigDecimal.valueOf(150.00);

        if (flight.getDepartureScheduled() != null && flight.getArrivalScheduled() != null) {
            Duration duration = Duration.between(flight.getDepartureScheduled(), flight.getArrivalScheduled());
            long hours = duration.toHours();

            if (hours < 2) {
                basePrice = BigDecimal.valueOf(80 + random.nextInt(40));
            } else if (hours < 4) {
                basePrice = BigDecimal.valueOf(120 + random.nextInt(80));
            } else if (hours < 8) {
                basePrice = BigDecimal.valueOf(200 + random.nextInt(150));
            } else {
                basePrice = BigDecimal.valueOf(350 + random.nextInt(250));
            }
        }

        return basePrice;
    }

    private Integer generateAvailableSeats() {
        return 50 + random.nextInt(151);
    }

    public FlightResponseDto toResponseDto(Flight flight) {
        if (flight == null) {
            return null;
        }

        FlightResponseDto dto = new FlightResponseDto();

        dto.setId(flight.getId());
        dto.setFlightNumber(flight.getFlightNumber());
        dto.setFlightIata(flight.getFlightIata());
        dto.setFlightDate(flight.getFlightDate());
        dto.setFlightStatus(flight.getFlightStatus());

        if (flight.getAirline() != null) {
            dto.setAirlineName(flight.getAirline().getName());
            dto.setAirlineIata(flight.getAirline().getIataCode());
            dto.setAirlineLogoUrl(flight.getAirline().getLogoUrl());
        }

        if (flight.getDepartureAirport() != null) {
            dto.setDepartureAirportName(flight.getDepartureAirport().getName());
            dto.setDepartureAirportIata(flight.getDepartureAirport().getIataCode());
            dto.setDepartureCity(flight.getDepartureAirport().getCity());
            dto.setDepartureCountry(flight.getDepartureAirport().getCountry());
        }
        dto.setDepartureTerminal(flight.getDepartureTerminal());
        dto.setDepartureGate(flight.getDepartureGate());
        dto.setDepartureScheduled(flight.getDepartureScheduled());
        dto.setDepartureEstimated(flight.getDepartureEstimated());
        dto.setDepartureDelay(flight.getDepartureDelay());

        if (flight.getArrivalAirport() != null) {
            dto.setArrivalAirportName(flight.getArrivalAirport().getName());
            dto.setArrivalAirportIata(flight.getArrivalAirport().getIataCode());
            dto.setArrivalCity(flight.getArrivalAirport().getCity());
            dto.setArrivalCountry(flight.getArrivalAirport().getCountry());
        }
        dto.setArrivalTerminal(flight.getArrivalTerminal());
        dto.setArrivalGate(flight.getArrivalGate());
        dto.setArrivalBaggage(flight.getArrivalBaggage());
        dto.setArrivalScheduled(flight.getArrivalScheduled());
        dto.setArrivalEstimated(flight.getArrivalEstimated());
        dto.setArrivalDelay(flight.getArrivalDelay());

        dto.setAircraftType(flight.getAircraftIata());

        dto.setBasePrice(flight.getBasePrice());
        dto.setAvailableSeats(flight.getAvailableSeats());
        dto.setImageUrl(flight.getImageUrl());

        if (flight.getDepartureScheduled() != null && flight.getArrivalScheduled() != null) {
            Duration duration = Duration.between(flight.getDepartureScheduled(), flight.getArrivalScheduled());
            dto.setDurationMinutes((int) duration.toMinutes());
        }

        return dto;
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, ISO_FORMATTER);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(dateTimeStr.substring(0, 19));
            } catch (Exception ex) {
                return null;
            }
        }
    }
    public void updateEntity(Flight existing, FlightDataDto dto, Airline airline, Airport departureAirport, Airport arrivalAirport) {
        if (dto.getFlight() != null) {
            if (dto.getFlight().getNumber() != null) existing.setFlightNumber(dto.getFlight().getNumber());
            if (dto.getFlight().getIata() != null) existing.setFlightIata(dto.getFlight().getIata());
            if (dto.getFlight().getIcao() != null) existing.setFlightIcao(dto.getFlight().getIcao());
        }

        if (dto.getFlightDate() != null) existing.setFlightDate(parseDate(dto.getFlightDate()));
        if (dto.getFlightStatus() != null) existing.setFlightStatus(FlightStatus.fromApiString(dto.getFlightStatus()));

        if (airline != null) existing.setAirline(airline);
        if (departureAirport != null) existing.setDepartureAirport(departureAirport);
        if (arrivalAirport != null) existing.setArrivalAirport(arrivalAirport);

        if (dto.getDeparture() != null) {
            DepartureDto dep = dto.getDeparture();
            if (dep.getTimezone() != null) existing.setDepartureTimezone(dep.getTimezone());
            if (dep.getTerminal() != null) existing.setDepartureTerminal(dep.getTerminal());
            if (dep.getGate() != null) existing.setDepartureGate(dep.getGate());
            if (dep.getDelay() != null) existing.setDepartureDelay(dep.getDelay());
            existing.setDepartureScheduled(parseDateTime(dep.getScheduled()));
            existing.setDepartureEstimated(parseDateTime(dep.getEstimated()));
            existing.setDepartureActual(parseDateTime(dep.getActual()));
            existing.setDepartureEstimatedRunway(parseDateTime(dep.getEstimatedRunway()));
            existing.setDepartureActualRunway(parseDateTime(dep.getActualRunway()));
        }

        if (dto.getArrival() != null) {
            ArrivalDto arr = dto.getArrival();
            if (arr.getTimezone() != null) existing.setArrivalTimezone(arr.getTimezone());
            if (arr.getTerminal() != null) existing.setArrivalTerminal(arr.getTerminal());
            if (arr.getGate() != null) existing.setArrivalGate(arr.getGate());
            if (arr.getBaggage() != null) existing.setArrivalBaggage(arr.getBaggage());
            if (arr.getDelay() != null) existing.setArrivalDelay(arr.getDelay());
            existing.setArrivalScheduled(parseDateTime(arr.getScheduled()));
            existing.setArrivalEstimated(parseDateTime(arr.getEstimated()));
            existing.setArrivalActual(parseDateTime(arr.getActual()));
            existing.setArrivalEstimatedRunway(parseDateTime(arr.getEstimatedRunway()));
            existing.setArrivalActualRunway(parseDateTime(arr.getActualRunway()));
        }

        if (dto.getAircraft() != null) {
            AircraftDto aircraft = dto.getAircraft();
            if (aircraft.getRegistration() != null) existing.setAircraftRegistration(aircraft.getRegistration());
            if (aircraft.getIata() != null) existing.setAircraftIata(aircraft.getIata());
            if (aircraft.getIcao() != null) existing.setAircraftIcao(aircraft.getIcao());
            if (aircraft.getIcao24() != null) existing.setAircraftIcao24(aircraft.getIcao24());
        }

        if (dto.getLive() != null) {
            LiveDto live = dto.getLive();
            existing.setLiveUpdated(parseDateTime(live.getUpdated()));
            existing.setLiveLatitude(live.getLatitude());
            existing.setLiveLongitude(live.getLongitude());
            existing.setLiveAltitude(live.getAltitude());
            existing.setLiveDirection(live.getDirection());
            existing.setLiveSpeedHorizontal(live.getSpeedHorizontal());
            existing.setLiveSpeedVertical(live.getSpeedVertical());
            existing.setLiveIsGround(live.getIsGround());
        }

        existing.setBasePrice(generateBasePrice(existing));
        existing.setAvailableSeats(generateAvailableSeats());
        existing.setLastSyncedAt(LocalDateTime.now());
    }
}