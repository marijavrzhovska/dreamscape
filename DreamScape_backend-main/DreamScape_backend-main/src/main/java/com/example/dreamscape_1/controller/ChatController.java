package com.example.dreamscape_1.controller;
import com.example.dreamscape_1.models.Airport;
import com.example.dreamscape_1.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.dreamscape_1.models.Flight;
import com.example.dreamscape_1.models.Hotel;
import com.example.dreamscape_1.models.Taxi;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import org.springframework.data.domain.Pageable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final TaxiRepository taxiRepository;
    private final AirportRepository airportRepository;

    public ChatController(FlightRepository flightRepository,
                          HotelRepository hotelRepository,
                          TaxiRepository taxiRepository,
                          AirportRepository airportRepository) {
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.taxiRepository = taxiRepository;
        this.airportRepository = airportRepository;
    }

    @Operation(summary = "Ask Mistral model a question")
    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) throws JsonProcessingException {
        String userMessage = body.get("message");
        if (userMessage == null) {
            userMessage = body.get("Message");
        }

        List<Flight> flights = flightRepository.findTopCheapFlights(PageRequest.of(0, 45));
        List<Hotel> hotels = hotelRepository.findTopCheapHotels(PageRequest.of(0, 45));
        List<Taxi> taxis = taxiRepository.findTopCheapTaxis(PageRequest.of(0, 45));

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        String flightsJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
                flights.stream().map(f -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("number", f.getFlightNumber() != null ? f.getFlightNumber() : "N/A");
                    m.put("airline", (f.getAirline() != null) ? f.getAirline().getName() : "Unknown");
                    m.put("arrival", (f.getArrivalAirport() != null) ? f.getArrivalAirport().getName() : "Unknown");
                    m.put("departure", (f.getDepartureAirport() != null) ? f.getDepartureAirport().getName() : "Unknown");
                    m.put("price", f.getBasePrice() != null ? f.getBasePrice() : "Call for price");
                    m.put("runway", f.getDepartureActualRunway() != null ? f.getDepartureActualRunway().toString() : "N/A");
                    m.put("availableSeats", f.getAvailableSeats() != null ? f.getAvailableSeats() : "N/A");
                    m.put("date", f.getDepartureEstimated() != null ? f.getDepartureEstimated() : "N/A");
                    return m;
                }).toList()
        );

        String hotelsJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
                hotels.stream().map(h -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", h.getName() != null ? h.getName() : "Unnamed Hotel");
                    m.put("price", h.getPricePerNight());
                    m.put("city", h.getCity() != null ? h.getCity() : "Unknown City");
                    return m;
                }).toList()
        );

        String taxisJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
                taxis.stream().map(t -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("company", t.getProvider() != null ? t.getProvider() : "Unknown Provider");
                    m.put("pricePerKm", t.getPrice());
                    m.put("type", t.getType());
                    m.put("estimatedTime", t.getEstimatedTime());
                    return m;
                }).toList()
        );

        String prompt = "[INST] Use the provided context to answer the user's question. If the answer is not in the context, say you don't know.\n\n" +
                "<context>\n" +
                "HOTELS: " + hotelsJson + "\n" +
                "FLIGHTS: " + flightsJson + "\n" +
                "TAXIS: " + taxisJson + "\n" +
                "</context>\n\n" +
                "<question>\n" + userMessage + "\n" +
                "</question> [/INST]";

        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> requestToPython = new HashMap<>();
        requestToPython.put("prompt", prompt);

        try {
            Map<String, Object> responseFromPython = restTemplate.postForObject(
                    "http://localhost:5001/chat",
                    requestToPython,
                    Map.class
            );

            String answer = (responseFromPython != null && responseFromPython.containsKey("response"))
                    ? responseFromPython.get("response").toString()
                    : "No response from AI model.";

            return Map.of("reply", answer);
        } catch (Exception e) {
            return Map.of("reply", "Error connecting to AI service: " + e.getMessage());
        }
    }
}

//
//
//public Map<String,String> chat(@RequestBody Map<String,String> body) throws JsonProcessingException {
//    String userMessage = body.get("message");
////        List<Flight> flights = flightRepository.findTopCheapFlights( PageRequest.of(0, 5));
////        List<Hotel> hotels = hotelRepository.findTopCheapHotels(PageRequest.of(0, 5));
////        List<Taxi> taxis = taxiRepository.findTopCheapTaxis(PageRequest.of(0, 5));
////
////        ObjectMapper mapper = new ObjectMapper();
////        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
////        mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
////
////        String flightsJson = mapper.writeValueAsString(flights);
////        String hotelsJson = mapper.writeValueAsString(hotels);
////        String taxisJson = mapper.writeValueAsString(taxis);
////
////        String prompt = "User asked: " + userMessage + "\n" +
////                "Top 5 Flights: " + flightsJson + "\n" +
////                "Top 5 Hotels: " + hotelsJson + "\n" +
////                "Top 5 Taxis: " + taxisJson;
////
////
////        RestTemplate restTemplate = new RestTemplate();
////        Map<String, String> requestToPython = Map.of("prompt", prompt);
//    List<Flight> flights = flightRepository.findTopCheapFlights(PageRequest.of(0, 5));
//    List<Hotel> hotels = hotelRepository.findTopCheapHotels(PageRequest.of(0, 5));
//    List<Taxi> taxis = taxiRepository.findTopCheapTaxis(PageRequest.of(0, 5));
//
//    ObjectMapper mapper = new ObjectMapper();
//
//    String flightsJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
//            flights.stream().map(f -> Map.of(
//                    "number", f.getFlightNumber(),
//                    "airline", f.getAirline().getName(),
//                    "arrivalAirport", f.getArrivalAirport().getName(),
//                    "departureAirport", f.getDepartureAirport().getName(),
//                    "departureActualRunway", f.getDepartureActualRunway(),
//                    "price", f.getBasePrice()
//            )).toList()
//    );
//
//    String hotelsJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
//            hotels.stream().map(h -> Map.of(
//                    "name", h.getName(),
//                    "price", h.getPricePerNight(),
//                    "city", h.getCity()
//            )).toList()
//    );
//
//    String taxisJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(
//            taxis.stream().map(t -> Map.of(
//                    "company", t.getProvider(),
//                    "pricePerKm", t.getPrice()
//            )).toList()
//    );
//
//    String prompt = "[INST] Use the provided context to answer the user's question. If the answer is not in the context, say you don't know.\n\n" +
//            "<context>\n" +
//            "HOTELS: " + hotelsJson + "\n" +
//            "FLIGHTS: " + flightsJson + "\n" +
//            "TAXIS: " + taxisJson + "\n" +
//            "</context>\n\n" +
//            "<question>\n" + userMessage + "\n" +
//            "</question> [/INST]";
//    RestTemplate restTemplate = new RestTemplate();
//    Map<String, String> requestToPython = Map.of("prompt", prompt);
//    Map<String, String> responseFromPython = restTemplate.postForObject(
//            "http://localhost:5001/chat",
//            requestToPython,
//            Map.class
//    );
//    return Map.of("reply", responseFromPython.get("response"));
//}