package com.example.dreamscape_1.service;

import com.example.dreamscape_1.dto.airlabs.AirLabsFlightResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.beans.factory.annotation.Value;


@Service
public class AirLabsService {

    private static final Logger logger = LoggerFactory.getLogger(AirLabsService.class);
    private static final String BASE_URL = "https://airlabs.co/api/v9";

    @Value("${airlabs.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public AirLabsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public AirLabsFlightResponse getFlights(Integer limit, Integer offset) {

        String url = UriComponentsBuilder
                .fromHttpUrl(BASE_URL + "/flights")
                .queryParam("api_key", apiKey)
                .queryParam("limit", limit != null ? limit : 100)
                .queryParam("offset", offset != null ? offset : 0)
                .toUriString();

        logger.info("Fetching flights from AirLabs");

        return restTemplate.getForObject(url, AirLabsFlightResponse.class);
    }

    public AirLabsFlightResponse getFlightsByRoute(String depIata,
                                                   String arrIata,
                                                   Integer limit) {

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(BASE_URL + "/flights")
                .queryParam("api_key", apiKey)
                .queryParam("dep_iata", depIata)
                .queryParam("arr_iata", arrIata)
                .queryParam("limit", limit != null ? limit : 100);

        logger.info("Fetching flights {} -> {}", depIata, arrIata);

        return restTemplate.getForObject(builder.toUriString(),
                AirLabsFlightResponse.class);
    }
}
