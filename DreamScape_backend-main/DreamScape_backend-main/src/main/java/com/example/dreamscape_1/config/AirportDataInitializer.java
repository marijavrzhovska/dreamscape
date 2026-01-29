package com.example.dreamscape_1.config;

import com.example.dreamscape_1.models.Airport;
import com.example.dreamscape_1.service.AirportService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AirportDataInitializer {

    @Bean
    public CommandLineRunner initAirports(AirportService airportService) {
        return args -> {
            Airport skp = new Airport("SKP", "LWSK", "Skopje International Airport", "Skopje", "North Macedonia", "Europe/Skopje");
            skp.setLatitude(41.9616);
            skp.setLongitude(21.6217);

            Airport vie = new Airport("VIE", "LOWW", "Vienna International Airport", "Vienna", "Austria", "Europe/Vienna");
            vie.setLatitude(48.1103);
            vie.setLongitude(16.5697);

            Airport beg = new Airport("BEG", "LYBE", "Belgrade Nikola Tesla Airport", "Belgrade", "Serbia", "Europe/Belgrade");
            beg.setLatitude(44.8186);
            beg.setLongitude(20.3090);

            Airport saW = new Airport("SAW", "LTFJ", "Sabiha Gökçen International Airport", "Istanbul", "Turkey", "Europe/Istanbul");
            saW.setLatitude(40.8986);
            saW.setLongitude(29.3092);

            Airport fco = new Airport("FCO", "LIRF", "Leonardo da Vinci–Fiumicino Airport", "Rome", "Italy", "Europe/Rome");
            fco.setLatitude(41.8003);
            fco.setLongitude(12.2389);

            airportService.addAirports(List.of(skp, vie, beg, saW, fco));
        };
    }
}
