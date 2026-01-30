package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.AirportInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AirportInfoService {

    private Map<String, AirportInfo> airportInfoMap;

    @PostConstruct
    void load() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        airportInfoMap = mapper.readValue(
                new ClassPathResource("airport-data.json").getInputStream(),
                new TypeReference<>() {}
        );
    }

    public Optional<AirportInfo> findByIata(String iata) {
        return Optional.ofNullable(airportInfoMap.get(iata));
    }
}
