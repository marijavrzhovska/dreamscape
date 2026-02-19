//package com.example.dreamscape_1.service;
//
//import com.example.dreamscape_1.dto.AirportInfo;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.Optional;
//
//@Service
//public class AviationStackAirportService {
//
//    @Value("${aviationstack.api.key}")
//    private String apiKey;
//
//    private final RestTemplate restTemplate;
//    private final ObjectMapper objectMapper;
//
//    public AviationStackAirportService() {
//        this.restTemplate = new RestTemplate();
//        this.objectMapper = new ObjectMapper();
//    }
//
//    /**
//     * Fetch airport info by IATA code from AviationStack API.
//     *
//     * @param iata IATA code of the airport
//     * @return Optional<AirportInfo> if found
//     */
//    public Optional<AirportInfo> getAirportByIata(String iata) {
//        if (iata == null || iata.isEmpty()) {
//            return Optional.empty();
//        }
//
//        try {
//            String url = "http://api.aviationstack.com/v1/airports?access_key=" + apiKey + "&iata_code=" + iata;
//
//            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
//
//            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
//                return Optional.empty();
//            }
//
//            JsonNode root = objectMapper.readTree(response.getBody());
//            JsonNode data = root.path("data");
//
//            if (data.isArray() && data.size() > 0) {
//                JsonNode airportNode = data.get(0);
//
//                AirportInfo info = new AirportInfo();
//                info.setIata(iata);
//                info.setCity(airportNode.path("city").asText(null));
//                info.setCountry(airportNode.path("country_name").asText(null));
//                info.setTimezone(airportNode.path("timezone").asText(null));
//
//                return Optional.of(info);
//            }
//
//        } catch (Exception e) {
//            System.err.println("Error fetching airport info for " + iata + ": " + e.getMessage());
//        }
//
//        return Optional.empty();
//    }
//}
