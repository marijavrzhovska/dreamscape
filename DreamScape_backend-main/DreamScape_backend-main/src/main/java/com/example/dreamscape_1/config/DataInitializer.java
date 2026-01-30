package com.example.dreamscape_1.config;

import com.example.dreamscape_1.models.Hotel;
import com.example.dreamscape_1.models.Taxi;
import com.example.dreamscape_1.repository.HotelRepository;
import com.example.dreamscape_1.repository.TaxiRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private TaxiRepository taxiRepository;

    @Override
    public void run(String... args) throws Exception {
        if (hotelRepository.count() == 0) {
            seedHotels();
        } else {
            logger.info("Hotels already exist, skipping seed data");
        }

        if (taxiRepository.count() == 0) {
            seedTaxis();
        } else {
            logger.info("Taxis already exist, skipping seed data");
        }
    }

    private void seedHotels() {
        logger.info("Seeding hotels...");

        Hotel[] hotels = {
                createHotel("Grand Hotel Paris", "Paris", "France", "123 Champs-Élysées", 5,
                        BigDecimal.valueOf(250.00), "Luxury 5-star hotel in central Paris",
                        "WiFi, Pool, Spa, Restaurant, Gym", 4.8),

                createHotel("Hotel Rome Central", "Rome", "Italy", "45 Via Veneto", 4,
                        BigDecimal.valueOf(180.00), "Modern hotel near Trevi Fountain",
                        "WiFi, Breakfast, Bar, Concierge", 4.5),

                createHotel("Barcelona Beach Resort", "Barcelona", "Spain", "78 Passeig Marítim", 5,
                        BigDecimal.valueOf(220.00), "Beachfront resort with amazing views",
                        "WiFi, Pool, Beach Access, Restaurant, Spa", 4.7),

                createHotel("London Bridge Inn", "London", "UK", "12 Tower Bridge Road", 3,
                        BigDecimal.valueOf(120.00), "Cozy hotel near Tower Bridge",
                        "WiFi, Breakfast, 24h Reception", 4.2),

                createHotel("Berlin City Hotel", "Berlin", "Germany", "34 Alexanderplatz", 4,
                        BigDecimal.valueOf(150.00), "Modern hotel in city center",
                        "WiFi, Gym, Restaurant, Conference Rooms", 4.4),

                createHotel("Amsterdam Canal View", "Amsterdam", "Netherlands", "56 Prinsengracht", 4,
                        BigDecimal.valueOf(190.00), "Beautiful canal-side hotel",
                        "WiFi, Breakfast, Bike Rental, Bar", 4.6),

                createHotel("Vienna Imperial", "Vienna", "Austria", "89 Ringstrasse", 5,
                        BigDecimal.valueOf(280.00), "Historic luxury hotel",
                        "WiFi, Spa, Fine Dining, Concierge, Valet", 4.9),

                createHotel("Prague Castle Inn", "Prague", "Czech Republic", "23 Hradčany", 3,
                        BigDecimal.valueOf(100.00), "Charming hotel near Prague Castle",
                        "WiFi, Breakfast, Tour Desk", 4.3),

                createHotel("Lisbon Ocean Hotel", "Lisbon", "Portugal", "67 Avenida da Liberdade", 4,
                        BigDecimal.valueOf(160.00), "Stylish hotel with ocean views",
                        "WiFi, Pool, Restaurant, Rooftop Bar", 4.5),

                createHotel("Athens Acropolis View", "Athens", "Greece", "45 Plaka", 4,
                        BigDecimal.valueOf(140.00), "Hotel with Acropolis views",
                        "WiFi, Breakfast, Rooftop Terrace", 4.4)
        };

        for (Hotel hotel : hotels) {
            hotelRepository.save(hotel);
        }

        logger.info("Seeded {} hotels", hotels.length);
    }

    private void seedTaxis() {
        logger.info("Seeding taxis...");

        Taxi[] taxis = {
                createTaxi("Uber", "Standard", BigDecimal.valueOf(25.00), 4,
                        "Comfortable standard ride", 4.6),

                createTaxi("Uber", "Premium", BigDecimal.valueOf(45.00), 4,
                        "Luxury sedan experience", 4.8),

                createTaxi("Uber", "XL", BigDecimal.valueOf(55.00), 6,
                        "Spacious SUV for groups", 4.7),

                createTaxi("Bolt", "Economy", BigDecimal.valueOf(20.00), 4,
                        "Budget-friendly option", 4.4),

                createTaxi("Bolt", "Comfort", BigDecimal.valueOf(35.00), 4,
                        "More spacious vehicles", 4.5),

                createTaxi("Local Taxi", "Standard", BigDecimal.valueOf(30.00), 4,
                        "Licensed local taxi service", 4.3),

                createTaxi("Local Taxi", "Van", BigDecimal.valueOf(60.00), 8,
                        "Large van for groups or luggage", 4.4),

                createTaxi("FreeNow", "Green", BigDecimal.valueOf(28.00), 4,
                        "Eco-friendly hybrid vehicles", 4.6),

                createTaxi("Private Transfer", "Luxury", BigDecimal.valueOf(80.00), 4,
                        "Premium chauffeur service", 4.9),

                createTaxi("Shared Shuttle", "Shared", BigDecimal.valueOf(15.00), 12,
                        "Shared airport shuttle service", 4.1)
        };

        for (Taxi taxi : taxis) {
            taxiRepository.save(taxi);
        }

        logger.info("Seeded {} taxis", taxis.length);
    }

    private Hotel createHotel(String name, String city, String country, String address,
                              Integer stars, BigDecimal price, String description,
                              String amenities, Double rating) {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setPricePerNight(price);
        return hotel;
    }

    private Taxi createTaxi(String provider, String type, BigDecimal price,
                            Integer capacity, String description, Double rating) {
        Taxi taxi = new Taxi();
        taxi.setProvider(provider);
        taxi.setType(type);
        taxi.setPrice(price);
        return taxi;
    }
}
