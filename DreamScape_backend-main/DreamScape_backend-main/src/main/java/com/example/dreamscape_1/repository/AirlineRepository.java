package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Airline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirlineRepository extends JpaRepository<Airline, Long> {

    Optional<Airline> findByIataCode(String iataCode);

    Optional<Airline> findByIcaoCode(String icaoCode);

    List<Airline> findByNameContainingIgnoreCase(String name);

    List<Airline> findByCountryContainingIgnoreCase(String country);

    @Query("SELECT a FROM Airline a WHERE " +
            "LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.iataCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.icaoCode) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Airline> searchAirlines(@Param("search") String search);

    boolean existsByIataCode(String iataCode);
}