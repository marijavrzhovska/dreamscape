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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
            seedManyHotels(50);
        }

        if (taxiRepository.count() < 10) {
            seedManyTaxis(50);
        }
    }
    private void seedManyHotels(int count) {
        logger.info("Generating {} hotels...", count);

        // Американски градови (IATA коментари)
        List<String> cities = List.of(
                "Atlanta",      // ATL
                "Los Angeles",  // LAX
                "Chicago",      // ORD
                "Dallas",       // DFW
                "Denver",       // DEN
                "New York",     // JFK / LGA
                "San Francisco",// SFO
                "Las Vegas",    // LAS
                "Seattle",      // SEA
                "Miami",        // MIA
                "Phoenix",      // PHX
                "Houston",      // IAH
                "Boston",       // BOS
                "Minneapolis",  // MSP
                "Detroit",      // DTW
                "Fort Lauderdale", // FLL
                "Philadelphia", // PHL
                "Baltimore",    // BWI
                "Salt Lake City", // SLC
                "Orlando"       // MCO
        );

        List<String> prefixes = List.of("Grand", "Royal", "Boutique", "Palace", "Central", "Elite", "Luxury", "Comfort", "Golden", "Skyline");
        List<String> suffixes = List.of("Hotel", "Resort", "Inn", "Suites", "Garden", "Plaza", "Palms", "Residence");

        Map<String, String> cityImages = new HashMap<>();
        cityImages.put("Atlanta", "https://upload.wikimedia.org/wikipedia/commons/d/dd/DSC33127%2C_Bellagio_Hotel_and_Casino%2C_Las_Vegas%2C_Nevada%2C_USA_%2814157567431%29.jpg");
        cityImages.put("Los Angeles", "https://upload.wikimedia.org/wikipedia/commons/a/aa/USA-San_Jose-De_Anza_Hotel-5.jpg");
        cityImages.put("Chicago", "https://upload.wikimedia.org/wikipedia/commons/1/14/Miami_Beach%2C_Florida%2C_USA_%2840611804413%29.jpg");
        cityImages.put("Dallas", "https://upload.wikimedia.org/wikipedia/commons/f/f3/USA-San_Jose-Sainte_Claire_Hotel-4.jpg");
        cityImages.put("Denver", "https://upload.wikimedia.org/wikipedia/commons/e/eb/Hotel_Diamond%2C_Chico%2C_CA_USA_-_panoramio_%28cropped%29.jpg");
        cityImages.put("New York", "https://upload.wikimedia.org/wikipedia/commons/6/6e/USA-San_Jose-De_Anza_Hotel-4.jpg");
        cityImages.put("San Francisco", "https://upload.wikimedia.org/wikipedia/commons/e/e2/USA-San_Jose-Montgomery_Hotel-2.jpg");
        cityImages.put("Las Vegas", "https://upload.wikimedia.org/wikipedia/commons/5/55/USA-San_Jose-De_Anza_Hotel-2.jpg");
        cityImages.put("Seattle", "https://upload.wikimedia.org/wikipedia/commons/f/fc/Miami_Beach%2C_Florida%2C_USA_%2833585473188%29.jpg");
        cityImages.put("Miami", "https://upload.wikimedia.org/wikipedia/commons/8/81/USA-St._Helena-Hotel_St._Helena.jpg");
        cityImages.put("Phoenix", "https://upload.wikimedia.org/wikipedia/commons/1/12/USA-San_Jose-Hotel_Metropole-3.jpg");
        cityImages.put("Houston", "https://upload.wikimedia.org/wikipedia/commons/5/59/Facade_of_St._James_Hotel_-_Selma_-_Alabama_-_USA_%2834306135511%29.jpg");
        cityImages.put("Boston", "https://upload.wikimedia.org/wikipedia/commons/c/cc/China_%26_the_USA_flags_at_Peace_Hotel%2C_Shanghai_%282024%29_-_img_01.jpg");
        cityImages.put("Minneapolis", "https://upload.wikimedia.org/wikipedia/commons/6/6a/San_Diego_%28California%2C_USA%29%2C_Embarcadero_--_2012_--_5444.jpg");
        cityImages.put("Detroit", "https://upload.wikimedia.org/wikipedia/commons/9/94/Amboy_%28California%2C_USA%29_--_2012_--_5703.jpg");
        cityImages.put("Fort Lauderdale", "https://upload.wikimedia.org/wikipedia/commons/d/dd/Las_Vegas_%28Nevada%2C_USA%29%2C_The_Strip_--_2012_--_6215.jpg");
        cityImages.put("Philadelphia", "https://upload.wikimedia.org/wikipedia/commons/5/58/Los_Angeles_%28California%2C_USA%29%2C_Westin_Bonaventure_Hotel_--_2012_--_5255.jpg");
        cityImages.put("Baltimore", "https://upload.wikimedia.org/wikipedia/commons/2/2a/USA_Los-Angeles_Ambassador-Hotel.jpg");
        cityImages.put("Salt Lake City", "https://upload.wikimedia.org/wikipedia/commons/a/a1/USA_-_Miami_Beach%2C_Greenview_Hotel_-_panoramio.jpg");
        cityImages.put("Orlando", "https://upload.wikimedia.org/wikipedia/commons/0/01/Las_Vegas%2C_Platinum_Hotel_01.jpg");

        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String city = cities.get(random.nextInt(cities.size()));
            String name = prefixes.get(random.nextInt(prefixes.size())) + " " +
                    suffixes.get(random.nextInt(suffixes.size())) + " " + city + " " + (i + 1);

            BigDecimal price = BigDecimal.valueOf(60 + (random.nextDouble() * 400)).setScale(2, BigDecimal.ROUND_HALF_UP);
            int rooms = random.nextInt(3, 6); // 3-5 stars
            double rating = 3.5 + (random.nextDouble() * 1.5);

            String imageUrl = cityImages.getOrDefault(city, "https://upload.wikimedia.org/wikipedia/commons/6/6e/Atlanta_skyline_morning.jpg");

            hotelRepository.save(new Hotel(
                    null,
                    name,
                    price,
                    city,
                    imageUrl
            ));
        }
        logger.info("Successfully seeded {} hotels.", count);
    }



    private void seedManyTaxis(int count) {
        logger.info("Generating {} taxis...", count);

        List<String> providers = List.of("Uber", "Bolt", "Yellow Cab", "BiTaksi", "FreeNow", "Lyft", "Local Express");
        List<String> types = List.of("Standard", "Premium", "XL", "Economy", "Electric", "Van");

        // Мапа за слики по тип на такси
        Map<String, String> typeImages = new HashMap<>();
        typeImages.put("Standard", "https://upload.wikimedia.org/wikipedia/commons/6/6b/Ford_C-Max_Hybrid_%28NYC_Taxi%29_%2814883376377%29.jpg");
        typeImages.put("Premium", "https://upload.wikimedia.org/wikipedia/commons/3/35/%28USA-New_York%29_NYC_Medallion_Cab_Toyota_RAV4_NY-Taxi-Y202490C_2024-06-15.jpg");
        typeImages.put("XL", "https://upload.wikimedia.org/wikipedia/commons/4/4e/%28USA-New_York%29_NYC_Medallion_Cab_Toyota_Camry_NY-Taxi-8C59B_2024-06-14.jpg");
        typeImages.put("Economy", "https://upload.wikimedia.org/wikipedia/commons/3/32/Manhattan%2C_New_York_-_USA_%286911906576%29.jpg");
        typeImages.put("Electric", "https://upload.wikimedia.org/wikipedia/commons/5/53/Hyundai_Ioniq_Electric_AE_EV_FL_taxi_%283%29.jpg");
        typeImages.put("Van", "https://upload.wikimedia.org/wikipedia/commons/f/f6/%28USA-New_York%29_NYC_Medallion_Cab_Toyota_Sienna_NY-Taxi-Y100406C_2024-06-14.jpg");

        Random random = new Random();

        for (int i = 0; i < count; i++) {
            String provider = providers.get(random.nextInt(providers.size()));
            String type = types.get(random.nextInt(types.size()));
            BigDecimal price = BigDecimal.valueOf(10 + (random.nextDouble() * 90))
                    .setScale(2, BigDecimal.ROUND_HALF_UP);
            int etaMinutes = random.nextInt(5, 60);

            String imageUrl = typeImages.getOrDefault(type,
                    "https://example.com/images/default_taxi.jpg");

            taxiRepository.save(new Taxi(
                    null,
                    provider,
                    type,
                    price,
                    imageUrl,
                    etaMinutes + " min"
            ));
        }

        logger.info("Successfully seeded {} taxis.", count);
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
        Flight flight = new Flight(iata, airline, dep, arr, date, FlightStatus.ACTIVE, "airlabs"); // додадено apiSource
        flight.setFlightNumber(number);
        flight.setDepartureScheduled(date.atTime(depHour, 0));
        flight.setArrivalScheduled(date.atTime(arrHour, 0));
        flight.setBasePrice(price);
        flight.setAvailableSeats(seats);
        return flight;
    }

}
