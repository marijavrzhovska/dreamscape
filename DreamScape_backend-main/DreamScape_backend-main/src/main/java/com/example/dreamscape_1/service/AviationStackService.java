//package com.example.dreamscape_1.service;
//
//import com.example.dreamscape_1.dto.aviationstack.AviationStackFlightResponse;
//import jakarta.annotation.PostConstruct;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.web.util.UriComponentsBuilder;
//
//import java.time.LocalDate;
//
//@Service
//public class AviationStackService {
//
//    private static final Logger logger = LoggerFactory.getLogger(AviationStackService.class);
//    private static final String BASE_URL = "http://api.aviationstack.com/v1";
//
//    @Value("${aviationstack.api.key}")
//    private String apiKey;
//    @PostConstruct
//    public void validateApiKey() {
//        if (apiKey == null || apiKey.isBlank()) {
//            throw new IllegalStateException("AviationStack API key is missing");
//        }
//    }
//    private final RestTemplate restTemplate;
//
//    public AviationStackService(RestTemplate restTemplate) {
//        this.restTemplate = restTemplate;
//    }
//
//    public AviationStackFlightResponse getFlightByIataAndDate(String flightIata, LocalDate flightDate) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("flight_iata", flightIata)
//                .queryParam("flight_date", flightDate.toString())
//                .queryParam("limit", 1)
//                .toUriString();
//
//        logger.info("Fetching flight {} on {}", flightIata, flightDate);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flight {} on {}: {}", flightIata, flightDate, e.getMessage());
//            throw new RuntimeException("Failed to fetch flight by IATA and date", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlights(Integer limit, Integer offset) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("limit", limit != null ? limit : 100)
//                .queryParam("offset", offset != null ? offset : 0)
//                .toUriString();
//
//        logger.info("Fetching flights from AviationStack API");
//
//        try {
//            AviationStackFlightResponse response = restTemplate.getForObject(url, AviationStackFlightResponse.class);
//            logger.info("Successfully fetched {} flights", response != null && response.getData() != null ? response.getData().size() : 0);
//            return response;
//        } catch (Exception e) {
//            logger.error("Error fetching flights from AviationStack: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights from AviationStack API", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightsByDepartureAirport(String depIata, Integer limit) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("dep_iata", depIata)
//                .queryParam("limit", limit != null ? limit : 100)
//                .toUriString();
//
//        logger.info("Fetching flights from departure airport", depIata);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flights by departure airport: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights by departure airport", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightsByArrivalAirport(String arrIata, Integer limit) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("arr_iata", arrIata)
//                .queryParam("limit", limit != null ? limit : 100)
//                .toUriString();
//
//        logger.info("Fetching flights to arrival airport {}: {}", arrIata);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flights by arrival airport: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights by arrival airport", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightsByRoute(String depIata, String arrIata, LocalDate flightDate, Integer limit) {
//        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("dep_iata", depIata)
//                .queryParam("arr_iata", arrIata)
//                .queryParam("limit", limit != null ? limit : 100);
//
//        if (flightDate != null) {
//            builder.queryParam("flight_date", flightDate.toString());
//        }
//
//        String url = builder.toUriString();
//
//        logger.info("Fetching flights for route {} -> {} on {}: {}", depIata, arrIata, flightDate);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flights by route: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights by route", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightsByAirline(String airlineIata, Integer limit) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("airline_iata", airlineIata)
//                .queryParam("limit", limit != null ? limit : 100)
//                .toUriString();
//
//        logger.info("Fetching flights for airline {}: {}", airlineIata);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flights by airline: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights by airline", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightsByStatus(String flightStatus, Integer limit) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("flight_status", flightStatus)
//                .queryParam("limit", limit != null ? limit : 100)
//                .toUriString();
//
//        logger.info("Fetching flights with status {}: {}", flightStatus);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flights by status: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flights by status", e);
//        }
//    }
//
//    public AviationStackFlightResponse getFlightByIata(String flightIata) {
//        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/flights")
//                .queryParam("access_key", apiKey)
//                .queryParam("flight_iata", flightIata)
//                .queryParam("limit", 1)
//                .toUriString();
//
//        logger.info("Fetching flight {}: {}", flightIata);
//
//        try {
//            return restTemplate.getForObject(url, AviationStackFlightResponse.class);
//        } catch (Exception e) {
//            logger.error("Error fetching flight by IATA: {}", e.getMessage());
//            throw new RuntimeException("Failed to fetch flight by IATA", e);
//        }
//    }
//}