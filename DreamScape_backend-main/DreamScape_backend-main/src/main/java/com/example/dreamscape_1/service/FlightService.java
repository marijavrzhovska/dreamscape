package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.AirportInfo;
import com.example.dreamscape_1.dto.airlabs.AirLabsFlightDto;
import com.example.dreamscape_1.dto.airlabs.AirLabsFlightResponse;
import com.example.dreamscape_1.dto.aviationstack.AviationStackFlightResponse;
import com.example.dreamscape_1.dto.aviationstack.FlightDataDto;
import com.example.dreamscape_1.dto.request.FlightSearchRequestDto;
import com.example.dreamscape_1.dto.response.FlightResponseDto;
import com.example.dreamscape_1.mapper.AirlineMapper;
import com.example.dreamscape_1.mapper.AirportMapper;
import com.example.dreamscape_1.mapper.FlightMapper;
import com.example.dreamscape_1.models.Airline;
import com.example.dreamscape_1.models.Airport;
import com.example.dreamscape_1.models.Flight;
import com.example.dreamscape_1.models.FlightStatus;
import com.example.dreamscape_1.repository.AirlineRepository;
import com.example.dreamscape_1.repository.AirportRepository;
import com.example.dreamscape_1.repository.FlightRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class FlightService {

    private static final Logger logger = LoggerFactory.getLogger(FlightService.class);

    @Autowired
    private AirLabsAirportService airLabsAirportService;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private AirlineRepository airlineRepository;

    @Autowired
    private AirLabsService airLabsService;

    @Autowired
    private FlightMapper flightMapper;

    @Transactional
    public List<Flight> syncFlightsFromAPI(String depIata,
                                           String arrIata,
                                           LocalDate flightDate,
                                           Integer limit) {

        logger.info("Syncing flights from AirLabs {} -> {}", depIata, arrIata);

        AirLabsFlightResponse response =
                airLabsService.getFlightsByRoute(depIata, arrIata, limit);
        if (response == null) {
            logger.warn("AirLabs response is null!");
        } else if (response.getResponse() == null || response.getResponse().isEmpty()) {
            logger.warn("AirLabs response is empty: {}", response);
        } else {
            logger.info("AirLabs returned {} flights", response.getResponse().size());
        }

//        if (response == null || response.getResponse() == null) {
//            logger.warn("No flights returned from AirLabs");
//            return new ArrayList<>();
//        }

        List<Flight> savedFlights = new ArrayList<>();

        for (AirLabsFlightDto dto : response.getResponse()) {

            try {
                Flight flight = processAirLabsFlight(dto);
                if (flight != null) {
                    savedFlights.add(flight);
                }
            } catch (Exception e) {
                logger.error("Error processing flight {}", dto.getFlightIata(), e);
            }
        }

        return savedFlights;
    }

    private Flight processAirLabsFlight(AirLabsFlightDto dto) {

        if (dto.getFlightIata() == null) return null;

        LocalDate flightDate = LocalDate.now();

        Optional<Flight> existing =
                flightRepository.findByFlightIataAndDate(dto.getFlightIata(), flightDate);

        Flight flight;

        Airline airline = findOrCreateAirline(dto.getAirlineIata());
        Airport depAirport = findOrCreateAirport(dto.getDepIata());
        Airport arrAirport = findOrCreateAirport(dto.getArrIata());

        if (existing.isPresent()) {
            flight = existing.get();
        } else {
            flight = new Flight();
            flight.setFlightIata(dto.getFlightIata());
            flight.setFlightDate(flightDate);
        }

        flight.setAirline(airline);
        flight.setDepartureAirport(depAirport);
        flight.setArrivalAirport(arrAirport);

        if (dto.getStatus() != null) {
            try {
                flight.setFlightStatus(
                        FlightStatus.valueOf(dto.getStatus().toUpperCase())
                );
            } catch (Exception ignored) {}
        }

        if (flight.getBasePrice() == null) {
            double randomPrice = ThreadLocalRandom.current().nextDouble(50, 500);
            flight.setBasePrice(BigDecimal.valueOf(randomPrice).setScale(2, BigDecimal.ROUND_HALF_UP));
        }

        if (flight.getAvailableSeats() == null) {
            int randomSeats = ThreadLocalRandom.current().nextInt(50, 301);
            flight.setAvailableSeats(randomSeats);
        }

        logger.info("Saving flight: {} {} -> {} with {} seats and price {}",
                dto.getFlightIata(), dto.getDepIata(), dto.getArrIata(),
                flight.getAvailableSeats(), flight.getBasePrice());

        return flightRepository.save(flight);
    }

    private Airline findOrCreateAirline(String airlineIata) {
        if (airlineIata == null || airlineIata.isBlank()) return null;

        return airlineRepository.findByIataCode(airlineIata)
                .orElseGet(() -> {
                    Airline airline = new Airline();
                    airline.setIataCode(airlineIata);

                    airline.setName(airlineIata);

                    return airlineRepository.save(airline);
                });
    }

    private Airport findOrCreateAirport(String airportIata) {
        if (airportIata == null || airportIata.isBlank()) {
            return null;
        }

        Optional<Airport> existingOpt = airportRepository.findByIataCode(airportIata);

        if (existingOpt.isPresent()) {
            Airport existing = existingOpt.get();

            if (existing.getCity() == null || existing.getCountry() == null || existing.getTimezone() == null) {
                airLabsAirportService.getAirportByIata(airportIata)
                        .ifPresent(info -> {
                            existing.setName(info.getIata());
                            existing.setCity(info.getCity());
                            existing.setCountry(info.getCountry());
                            existing.setTimezone(info.getTimezone());
                            airportRepository.save(existing);
                        });
            }

            return existing;
        }

        Airport airport = new Airport();
        airport.setIataCode(airportIata);

        airLabsAirportService.getAirportByIata(airportIata)
                .ifPresent(info -> {
                    airport.setName(info.getIata());
                    airport.setCity(info.getCity());
                    airport.setCountry(info.getCountry());
                    airport.setTimezone(info.getTimezone());
                });

        return airportRepository.save(airport);
    }

    @Transactional(readOnly = true)
    public List<FlightResponseDto> searchFlights(FlightSearchRequestDto searchRequest) {

        List<Flight> flights =
                flightRepository.findFlightsByRoute(
                        searchRequest.getDepartureIata(),
                        searchRequest.getArrivalIata(),
                        searchRequest.getFlightDate()
                );

        if (flights.isEmpty()) {
            flights = syncFlightsFromAPI(
                    searchRequest.getDepartureIata(),
                    searchRequest.getArrivalIata(),
                    searchRequest.getFlightDate(),
                    searchRequest.getLimit()
            );
        }

        return flights.stream()
                .map(flightMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FlightResponseDto> getAllFlights() {
        return flightRepository.findAll()
                .stream()
                .map(flightMapper::toResponseDto)
                .toList();
    }
}
