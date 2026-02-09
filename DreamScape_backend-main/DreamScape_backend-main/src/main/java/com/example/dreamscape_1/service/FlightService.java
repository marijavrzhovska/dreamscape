package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.AirportInfo;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FlightService {

    @Autowired
    private AirportInfoService airportInfoService;
    @Autowired
    private AviationStackAirportService  aviationStackAirportService;
    private static final Logger logger = LoggerFactory.getLogger(FlightService.class);

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Autowired
    private AirlineRepository airlineRepository;

    @Autowired
    private AviationStackService aviationStackService;

    @Autowired
    private FlightMapper flightMapper;

    @Autowired
    private AirportMapper airportMapper;

    @Autowired
    private AirlineMapper airlineMapper;
    // ne mozhe da se koristi poradi free plan na aviationstack ****************************************************
    @Transactional
    public FlightResponseDto syncSingleFlight(String flightIata, LocalDate flightDate) {
        logger.info("Syncing single flight from API: {} on {}", flightIata, flightDate);

        if (flightIata == null || flightIata.isEmpty() || flightDate == null) {
            logger.warn("Invalid flight IATA or date, skipping sync");
            return null;
        }

        AviationStackFlightResponse apiResponse;
        try {
            apiResponse = aviationStackService.getFlightByIataAndDate(flightIata, flightDate);
        } catch (Exception e) {
            logger.error("Error fetching flight {} from API: {}", flightIata, e.getMessage(), e);
            return null;
        }

        if (apiResponse == null || apiResponse.getData() == null || apiResponse.getData().isEmpty()) {
            logger.warn("No flight data found for {} on {}", flightIata, flightDate);
            return null;
        }

        FlightDataDto flightData = apiResponse.getData().get(0);

        try {
            Flight flight = processFlightData(flightData);
            if (flight != null) {
                return flightMapper.toResponseDto(flight);
            }
        } catch (Exception e) {
            logger.error("Error processing flight {}: {}", flightIata, e.getMessage(), e);
        }

        return null;
    }

    @Transactional
    public List<Flight> syncFlightsFromAPI(String depIata, String arrIata, LocalDate flightDate, Integer limit) {
        logger.info("Syncing flights from API for route {} -> {} on {}", depIata, arrIata, flightDate);

        AviationStackFlightResponse apiResponse;

        try {
            if (depIata != null && arrIata != null) {
                apiResponse = aviationStackService.getFlightsByRoute(depIata, arrIata, flightDate, limit);
            } else if (depIata != null) {
                apiResponse = aviationStackService.getFlightsByDepartureAirport(depIata, limit);
            } else if (arrIata != null) {
                apiResponse = aviationStackService.getFlightsByArrivalAirport(arrIata, limit);
            } else {
                apiResponse = aviationStackService.getFlights(limit, 0);
            }
        } catch (Exception e) {
            logger.error("Error calling AviationStack API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch flights from API: " + e.getMessage(), e);
        }

        if (apiResponse == null || apiResponse.getData() == null || apiResponse.getData().isEmpty()) {
            logger.warn("No flights found in API response");
            return new ArrayList<>();
        }

        List<Flight> savedFlights = new ArrayList<>();

        for (FlightDataDto flightData : apiResponse.getData()) {
            try {
                Flight flight = processFlightData(flightData);
                if (flight != null) {
                    savedFlights.add(flight);
                }
            } catch (Exception e) {
                logger.error("Error processing flight data: {}", e.getMessage(), e);

            }
        }

        logger.info("Successfully synced {} flights", savedFlights.size());
        return savedFlights;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private Flight processFlightData(FlightDataDto flightData) {
        if (flightData == null || flightData.getFlight() == null) {
            logger.warn("Flight data or flight info is null, skipping");
            return null;
        }

        String flightIata = flightData.getFlight().getIata();
        if (flightIata == null || flightIata.isEmpty()) {
            logger.warn("Flight IATA is null or empty, skipping");
            return null;
        }

        LocalDate flightDate;
        try {
            flightDate = LocalDate.parse(flightData.getFlightDate());
        } catch (Exception e) {
            logger.error("Error parsing flight date: {}", flightData.getFlightDate(), e);
            return null;
        }

        try {
            Airline airline = findOrCreateAirline(flightData.getAirline());
            if (airline == null) {
                logger.warn("Could not create airline for flight {}, skipping", flightIata);
                return null;
            }

            Airport departureAirport = findOrCreateAirport(
                    airportMapper.departureToEntity(flightData.getDeparture())
            );
            if (departureAirport == null) {
                logger.warn("Could not create departure airport for flight {}, skipping", flightIata);
                return null;
            }

            Airport arrivalAirport = findOrCreateAirport(
                    airportMapper.arrivalToEntity(flightData.getArrival())
            );
            if (arrivalAirport == null) {
                logger.warn("Could not create arrival airport for flight {}, skipping", flightIata);
                return null;
            }

            Optional<Flight> existingOpt = flightRepository.findByFlightIataAndDate(flightIata, flightDate);
            Flight flight;

            if (existingOpt.isPresent()) {
                flight = existingOpt.get();
                flightMapper.updateEntity(flight, flightData, airline, departureAirport, arrivalAirport);
                logger.info("Updating existing flight: {}", flightIata);
            } else {
                flight = flightMapper.toEntity(flightData, airline, departureAirport, arrivalAirport);
                logger.info("Creating new flight: {}", flightIata);
            }

            return flightRepository.save(flight);

        } catch (Exception e) {
            logger.error("Error processing flight {}: {}", flightIata, e.getMessage(), e);
            throw e;
        }
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private Airline findOrCreateAirline(com.example.dreamscape_1.dto.aviationstack.AirlineDto airlineDto) {
        if (airlineDto == null || airlineDto.getIata() == null || airlineDto.getIata().isEmpty()) {
            logger.warn("Airline DTO or IATA is null/empty");
            return null;
        }

        try {
            Optional<Airline> existing = airlineRepository.findByIataCode(airlineDto.getIata());

            if (existing.isPresent()) {
                Airline existingAirline = existing.get();
                Airline newData = airlineMapper.toEntity(airlineDto);
                airlineMapper.updateEntity(existingAirline, newData);
                return airlineRepository.save(existingAirline);
            } else {
                Airline newAirline = airlineMapper.toEntity(airlineDto);
                return airlineRepository.save(newAirline);
            }
        } catch (Exception e) {
            logger.error("Error finding/creating airline {}: {}", airlineDto.getIata(), e.getMessage());
            return null;
        }
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private Airport findOrCreateAirport(Airport airport) {
        if (airport == null || airport.getIataCode() == null || airport.getIataCode().isEmpty()) {
            logger.warn("Airport or IATA code is null/empty");
            return null;
        }

        try {
            Optional<AirportInfo> infoOpt = airportInfoService.findByIata(airport.getIataCode());

            if (infoOpt.isEmpty()) {
                infoOpt = aviationStackAirportService.getAirportByIata(airport.getIataCode());
            }

            infoOpt.ifPresent(info -> {
                airport.setCity(info.getCity());
                airport.setCountry(info.getCountry());
                airport.setTimezone(info.getTimezone());
            });

            Optional<Airport> existingOpt = airportRepository.findByIataCode(airport.getIataCode());

            if (existingOpt.isPresent()) {
                Airport existingAirport = existingOpt.get();
                airportMapper.updateEntity(existingAirport, airport);
                return airportRepository.save(existingAirport);
            } else {
                return airportRepository.save(airport);
            }

        } catch (Exception e) {
            logger.error("Error finding/creating airport {}: {}", airport.getIataCode(), e.getMessage(), e);
            return null;
        }
    }


    @Transactional(readOnly = true)
    public List<FlightResponseDto> searchFlights(FlightSearchRequestDto searchRequest) {
        logger.info("Searching flights: dep={}, arr={}, date={}",
                searchRequest.getDepartureIata(),
                searchRequest.getArrivalIata(),
                searchRequest.getFlightDate());

        List<Flight> flights;

        if (searchRequest.getDepartureIata() != null && searchRequest.getArrivalIata() != null && searchRequest.getFlightDate() != null) {
            flights = flightRepository.findFlightsByRoute(
                    searchRequest.getDepartureIata(),
                    searchRequest.getArrivalIata(),
                    searchRequest.getFlightDate()
            );
        } else if (searchRequest.getDepartureIata() != null) {
            flights = flightRepository.findByDepartureAirportIata(searchRequest.getDepartureIata());
        } else if (searchRequest.getArrivalIata() != null) {
            flights = flightRepository.findByArrivalAirportIata(searchRequest.getArrivalIata());
        } else {
            flights = flightRepository.findAll();
        }

        if (flights.isEmpty()) {
            logger.info("No flights found in local database, fetching from API");
            flights = syncFlightsFromAPI(
                    searchRequest.getDepartureIata(),
                    searchRequest.getArrivalIata(),
                    searchRequest.getFlightDate(),
                    searchRequest.getLimit()
            );
        }

        return flights.stream()
                .map(flightMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FlightResponseDto getFlightById(Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));

        return flightMapper.toResponseDto(flight);
    }

    @Transactional(readOnly = true)
    public List<FlightResponseDto> getAllFlights() {
        return flightRepository.findAll().stream()
                .map(flightMapper::toResponseDto)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<FlightResponseDto> getFlightsByStatus(FlightStatus status) {
        return flightRepository.findByFlightStatus(status).stream()
                .map(flightMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FlightResponseDto> getActiveFlights() {
        return flightRepository.findActiveFlights().stream()
                .map(flightMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FlightResponseDto> getCheapestFlights(String depIata, String arrIata, Integer limit) {
        List<Flight> flights = flightRepository.findCheapestFlights(depIata, arrIata);

        return flights.stream()
                .limit(limit != null ? limit : 10)
                .map(flightMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteOldFlights(LocalDate beforeDate) {
        logger.info("Deleting flights older than {}", beforeDate);
        flightRepository.deleteOldFlights(beforeDate);
    }
}