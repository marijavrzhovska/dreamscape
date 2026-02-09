package com.example.dreamscape_1.controller;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.dreamscape_1.models.Flight;
import com.example.dreamscape_1.models.Hotel;
import com.example.dreamscape_1.models.Taxi;
import com.example.dreamscape_1.repository.HotelRepository;
import com.example.dreamscape_1.repository.TaxiRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import com.example.dreamscape_1.repository.UserRepository;
import com.example.dreamscape_1.repository.FlightRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final TaxiRepository taxiRepository;

    public ChatController(FlightRepository flightRepository,
                          HotelRepository hotelRepository,
                          TaxiRepository taxiRepository) {
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.taxiRepository = taxiRepository;
    }

    @Operation(summary = "Ask GPT4All model a question")
    @PostMapping
    public Map<String,String> chat(@RequestBody Map<String,String> body) throws JsonProcessingException {
        String userMessage = body.get("message");

        List<Flight> flights = flightRepository.findAll();
        List<Hotel> hotels = hotelRepository.findAll();
        List<Taxi> taxis = taxiRepository.findAll();
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        String flightsJson = mapper.writeValueAsString(flights.stream().limit(5).toList());
        String hotelsJson = mapper.writeValueAsString(hotels.stream().limit(5).toList());
        String taxisJson = mapper.writeValueAsString(taxis.stream().limit(5).toList());

        String prompt = "User asked: " + userMessage + "\n" +
                "Flights: " + flightsJson + "\n" +
                "Hotels: " + hotelsJson + "\n" +
                "Taxis: " + taxisJson;

        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> requestToPython = Map.of("prompt", prompt);

        Map<String, String> responseFromPython = restTemplate.postForObject(
                "http://localhost:5001/chat",
                requestToPython,
                Map.class
        );
        return Map.of("reply", responseFromPython.get("response"));
    }
}
