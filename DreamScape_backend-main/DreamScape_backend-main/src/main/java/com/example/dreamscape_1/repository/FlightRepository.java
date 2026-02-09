package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Flight;
import com.example.dreamscape_1.models.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightIata(String flightIata);

    List<Flight> findByFlightStatus(FlightStatus status);

    List<Flight> findByFlightDate(LocalDate flightDate);

    @Query("SELECT f FROM Flight f ORDER BY f.basePrice ASC")
    List<Flight> findTopCheapFlights(Pageable pageable);

    @Query("SELECT f FROM Flight f WHERE f.departureAirport.iataCode = :iataCode")
    List<Flight> findByDepartureAirportIata(@Param("iataCode") String iataCode);

    @Query("SELECT f FROM Flight f WHERE f.arrivalAirport.iataCode = :iataCode")
    List<Flight> findByArrivalAirportIata(@Param("iataCode") String iataCode);

    @Query("SELECT f FROM Flight f WHERE f.airline.iataCode = :airlineIata")
    List<Flight> findByAirlineIata(@Param("airlineIata") String airlineIata);

    @Query("SELECT f FROM Flight f WHERE f.departureAirport.iataCode = :depIata " +
            "AND f.arrivalAirport.iataCode = :arrIata " +
            "AND f.flightDate = :date")
    List<Flight> findFlightsByRoute(@Param("depIata") String departureIata,
                                    @Param("arrIata") String arrivalIata,
                                    @Param("date") LocalDate date);

    @Query("SELECT f FROM Flight f WHERE f.departureAirport.iataCode = :depIata " +
            "AND f.arrivalAirport.iataCode = :arrIata " +
            "AND f.flightDate = :date " +
            "AND f.flightStatus = :status")
    List<Flight> findFlightsByRouteAndStatus(@Param("depIata") String departureIata,
                                             @Param("arrIata") String arrivalIata,
                                             @Param("date") LocalDate date,
                                             @Param("status") FlightStatus status);

    @Query("SELECT f FROM Flight f WHERE f.flightStatus = 'ACTIVE' " +
            "AND f.liveLatitude IS NOT NULL AND f.liveLongitude IS NOT NULL")
    List<Flight> findActiveFlights();

    @Query("SELECT f FROM Flight f WHERE f.flightIata = :flightIata AND f.flightDate = :date")
    Optional<Flight> findByFlightIataAndDate(@Param("flightIata") String flightIata,
                                             @Param("date") LocalDate date);

    @Query("SELECT f FROM Flight f WHERE f.departureScheduled >= :now " +
            "AND f.departureScheduled <= :endTime " +
            "AND f.flightStatus = 'SCHEDULED'")
    List<Flight> findUpcomingFlights(@Param("now") LocalDateTime now,
                                     @Param("endTime") LocalDateTime endTime);

    @Query("SELECT f FROM Flight f WHERE LOWER(f.departureAirport.city) LIKE LOWER(CONCAT('%', :city, '%'))")
    List<Flight> findByDepartureCity(@Param("city") String city);

    @Query("SELECT f FROM Flight f WHERE LOWER(f.arrivalAirport.city) LIKE LOWER(CONCAT('%', :city, '%'))")
    List<Flight> findByArrivalCity(@Param("city") String city);

    @Query("SELECT f FROM Flight f WHERE f.departureAirport.iataCode = :depIata " +
            "AND f.arrivalAirport.iataCode = :arrIata " +
            "AND f.basePrice IS NOT NULL " +
            "ORDER BY f.basePrice ASC")
    List<Flight> findCheapestFlights(@Param("depIata") String departureIata,
                                     @Param("arrIata") String arrivalIata);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM Flight f " +
            "WHERE f.flightIata = :flightIata AND f.flightDate = :date")
    boolean existsByFlightIataAndDate(@Param("flightIata") String flightIata,
                                      @Param("date") LocalDate date);

    @Query("DELETE FROM Flight f WHERE f.flightDate < :date")
    void deleteOldFlights(@Param("date") LocalDate date);
}