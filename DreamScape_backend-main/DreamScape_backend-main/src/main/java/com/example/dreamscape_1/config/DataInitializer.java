package com.example.dreamscape_1.config;

import com.example.dreamscape_1.models.*;
import com.example.dreamscape_1.repository.*;
import com.example.dreamscape_1.service.HotelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private TaxiRepository taxiRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AirlineRepository airlineRepository;

    @Autowired
    private AirportRepository airportRepository;

    @Override
    public void run(String... args) throws Exception {
//        if (hotelRepository.count() == 0) {
//            seedHotels();
//        } else {
//            logger.info("Hotels already exist, skipping seed data");
//        }
//
//        if (taxiRepository.count() == 0) {
//            seedTaxis();
//        } else {
//            logger.info("Taxis already exist, skipping seed data");
//        }
//
//        if(flightRepository.count() == 0) {
//            seedFlightsAndInfrastructure();
//        } else {
//            logger.info("Flight already exist, skipping seed data");
//        }
        if (hotelRepository.count() < 10) {
            seedManyHotels(200);
        }

        if (taxiRepository.count() < 10) {
            seedManyTaxis(200);
        }
    }
    private void seedManyHotels(int count) {
        logger.info("Generating {} hotels...", count);

        List<String> cities = List.of("Istanbul", "Barcelona", "Athens", "Rome", "Paris", "Berlin", "London", "Amsterdam", "Lisbon", "Prague");
        List<String> prefixes = List.of("Grand", "Royal", "Boutique", "Palace", "Central", "Elite", "Luxury", "Comfort", "Golden", "Skyline");
        List<String> suffixes = List.of("Hotel", "Resort", "Inn", "Suites", "Garden", "Plaza", "Palms", "Residence");

        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String city = cities.get(random.nextInt(cities.size()));
            String name = prefixes.get(random.nextInt(prefixes.size())) + " " +
                    suffixes.get(random.nextInt(suffixes.size())) + " " + city + " " + (i + 1);

            BigDecimal price = BigDecimal.valueOf(60 + (random.nextDouble() * 400)).setScale(2, BigDecimal.ROUND_HALF_UP);

            hotelRepository.save(createHotel(
                    name,
                    city,
                    "Country",
                    "Street Address " + i,
                    random.nextInt(3, 6),
                    price,
                    "Automatically generated description for " + name,
                    "WiFi, Breakfast, Parking",
                    3.5 + (random.nextDouble() * 1.5)
            ));
        }
        logger.info("Successfully seeded 200 hotels.");
    }

    private void seedManyTaxis(int count) {
        logger.info("Generating {} taxis...", count);

        List<String> providers = List.of("Uber", "Bolt", "Yellow Cab", "BiTaksi", "FreeNow", "Lyft", "Local Express");
        List<String> types = List.of("Standard", "Premium", "XL", "Economy", "Electric", "Van");

        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String provider = providers.get(random.nextInt(providers.size()));
            String type = types.get(random.nextInt(types.size()));
            BigDecimal price = BigDecimal.valueOf(10 + (random.nextDouble() * 90)).setScale(2, BigDecimal.ROUND_HALF_UP);
            int minutes = random.nextInt(5, 60);

            taxiRepository.save(createTaxi(
                    provider,
                    type,
                    price,
                    random.nextInt(4, 9),
                    "Fast and reliable " + type + " ride by " + provider,
                    minutes + " min"
            ));
        }
        logger.info("Successfully seeded 200 taxis.");
    }

//    private void seedHotels() {
//        logger.info("Seeding hotels...");
//
//        Hotel[] hotels = {
//                createHotel("Grand Hotel Paris", "Paris", "France", "123 Champs-Élysées", 5,
//                        BigDecimal.valueOf(250.00), "Luxury 5-star hotel in central Paris",
//                        "WiFi, Pool, Spa, Restaurant, Gym", 4.8),
//
//                createHotel("Hotel Rome Central", "Rome", "Italy", "45 Via Veneto", 4,
//                        BigDecimal.valueOf(180.00), "Modern hotel near Trevi Fountain",
//                        "WiFi, Breakfast, Bar, Concierge", 4.5),
//
//                createHotel("Barcelona Beach Resort", "Barcelona", "Spain", "78 Passeig Marítim", 5,
//                        BigDecimal.valueOf(220.00), "Beachfront resort with amazing views",
//                        "WiFi, Pool, Beach Access, Restaurant, Spa", 4.7),
//
//                createHotel("Barcelona Beach Resort 2", "Barcelona", "Spain", "78 Passeig Marítim", 5,
//                        BigDecimal.valueOf(120.00), "Beachfront resort with amazing views",
//                        "WiFi, Pool, Beach Access, Restaurant, Spa", 4.7),
//
//                createHotel("London Bridge Inn", "London", "UK", "12 Tower Bridge Road", 3,
//                        BigDecimal.valueOf(120.00), "Cozy hotel near Tower Bridge",
//                        "WiFi, Breakfast, 24h Reception", 4.2),
//
//                createHotel("Berlin City Hotel", "Berlin", "Germany", "34 Alexanderplatz", 4,
//                        BigDecimal.valueOf(150.00), "Modern hotel in city center",
//                        "WiFi, Gym, Restaurant, Conference Rooms", 4.4),
//
//                createHotel("Amsterdam Canal View", "Amsterdam", "Netherlands", "56 Prinsengracht", 4,
//                        BigDecimal.valueOf(190.00), "Beautiful canal-side hotel",
//                        "WiFi, Breakfast, Bike Rental, Bar", 4.6),
//
//                createHotel("Vienna Imperial", "Vienna", "Austria", "89 Ringstrasse", 5,
//                        BigDecimal.valueOf(280.00), "Historic luxury hotel",
//                        "WiFi, Spa, Fine Dining, Concierge, Valet", 4.9),
//
//                createHotel("Prague Castle Inn", "Prague", "Czech Republic", "23 Hradčany", 3,
//                        BigDecimal.valueOf(100.00), "Charming hotel near Prague Castle",
//                        "WiFi, Breakfast, Tour Desk", 4.3),
//
//                createHotel("Lisbon Ocean Hotel", "Lisbon", "Portugal", "67 Avenida da Liberdade", 4,
//                        BigDecimal.valueOf(160.00), "Stylish hotel with ocean views",
//                        "WiFi, Pool, Restaurant, Rooftop Bar", 4.5),
//
//                createHotel("Athens Acropolis View", "Athens", "Greece", "45 Plaka", 4,
//                        BigDecimal.valueOf(140.00), "Hotel with Acropolis views",
//                        "WiFi, Breakfast, Rooftop Terrace", 4.4),
//
//                createHotel("Sultanahmet Palace Hotel", "Istanbul", "Turkey", "Torun Sk. No:19, Sultanahmet", 4,
//                        BigDecimal.valueOf(185.50), "Boutique hotel with stunning views of the Blue Mosque and Sea of Marmara",
//                        "WiFi, Turkish Breakfast, Spa, Terrace Restaurant", 4.6
//                )
//        };
//
//        for (Hotel hotel : hotels) {
//            hotelRepository.save(hotel);
//        }
//
//        logger.info("Seeded {} hotels", hotels.length);
//    }
//
//    private void seedTaxis() {
//        logger.info("Seeding taxis...");
//
//        Taxi[] taxis = {
//                createTaxi("Uber", "Standard", BigDecimal.valueOf(25.00), 4,
//                        "Comfortable standard ride", "1h"),
//
//                createTaxi("Uber", "Premium", BigDecimal.valueOf(45.00), 4,
//                        "Luxury sedan experience", "30min"),
//
//                createTaxi("Uber", "XL", BigDecimal.valueOf(55.00), 6,
//                        "Spacious SUV for groups", "32min"),
//
//                createTaxi("Bolt", "Economy", BigDecimal.valueOf(20.00), 4,
//                        "Budget-friendly option", "40min"),
//
//                createTaxi("Bolt", "Comfort", BigDecimal.valueOf(35.00), 4,
//                        "More spacious vehicles", "35"),
//
//                createTaxi("Local Taxi", "Standard", BigDecimal.valueOf(30.00), 4,
//                        "Licensed local taxi service", "1hour20min"),
//
//                createTaxi("Local Taxi", "Van", BigDecimal.valueOf(60.00), 8,
//                        "Large van for groups or luggage", "55min"),
//
//                createTaxi("FreeNow", "Green", BigDecimal.valueOf(28.00), 4,
//                        "Eco-friendly hybrid vehicles", "35min"),
//
//                createTaxi("Private Transfer", "Luxury", BigDecimal.valueOf(80.00), 4,
//                        "Premium chauffeur service", "20min"),
//
//                createTaxi("Shared Shuttle", "Shared", BigDecimal.valueOf(15.00), 12,
//                        "Shared airport shuttle service", "75min")
//        };
//
//        for (Taxi taxi : taxis) {
//            taxiRepository.save(taxi);
//        }
//
//        logger.info("Seeded {} taxis", taxis.length);
//    }
//    private void seedFlightsAndInfrastructure() {
//        logger.info("Seeding Airlines, Airports and Flights...");
//
//        // Use a method that checks the DB before saving
//        Airline tk = findOrCreateAirline("TK", "THY", "Turkish Airlines", "Turkey");
//        Airline lh = findOrCreateAirline("LH", "DLH", "Lufthansa", "Germany");
//
//        Airport ist = findOrCreateAirport("IST", "LTFM", "Istanbul Airport", "Istanbul", "Turkey", "Europe/Istanbul", 41.275, 28.751);
//        Airport fra = findOrCreateAirport("FRA", "EDDF", "Frankfurt Airport", "Frankfurt", "Germany", "Europe/Berlin", 50.037, 8.562);
//        Airport jfk = findOrCreateAirport("JFK", "KJFK", "John F. Kennedy International", "New York", "USA", "America/New_York", 40.641, -73.778);
//
//        // Now create flights using the managed entities above
//        Flight f1 = createFlight("TK1507", "1507", tk, ist, fra, LocalDate.now().plusDays(1), 10, 13, BigDecimal.valueOf(250.00), 150);
//        Flight f2 = createFlight("LH400", "400", lh, fra, jfk, LocalDate.now().plusDays(2), 14, 17, BigDecimal.valueOf(650.00), 220);
//
//        flightRepository.save(f1);
//        flightRepository.save(f2);
//    }

    private Airline findOrCreateAirline(String iata, String icao, String name, String country) {
        return airlineRepository.findByIataCode(iata)
                .orElseGet(() -> airlineRepository.save(new Airline(iata, icao, name)));
    }

    private Airport findOrCreateAirport(String iata, String icao, String name, String city, String country, String tz, Double lat, Double lon) {
        return airportRepository.findByIataCode(iata)
                .orElseGet(() -> {
                    Airport a = new Airport(iata, icao, name, city, country, tz);
                    a.setLatitude(lat);
                    a.setLongitude(lon);
                    return airportRepository.save(a);
                });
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
                            Integer capacity, String description, String estimatedTime) {
        Taxi taxi = new Taxi();
        taxi.setProvider(provider);
        taxi.setType(type);
        taxi.setPrice(price);
        taxi.setEstimatedTime(estimatedTime);
        return taxi;
    }


    private Flight createFlight(String iata, String number, Airline airline, Airport dep, Airport arr,
                                LocalDate date, int depHour, int arrHour, BigDecimal price, Integer seats) {
        Flight flight = new Flight(iata, airline, dep, arr, date, FlightStatus.ACTIVE);
        flight.setFlightNumber(number);
        flight.setDepartureScheduled(date.atTime(depHour, 0));
        flight.setArrivalScheduled(date.atTime(arrHour, 0));
        flight.setBasePrice(price);
        flight.setAvailableSeats(seats);
        return flight;
    }

}
