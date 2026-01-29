package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Airport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

    Optional<Airport> findByIataCode(String iataCode);

    Optional<Airport> findByIcaoCode(String icaoCode);

    List<Airport> findByCityContainingIgnoreCase(String city);

    List<Airport> findByCountryContainingIgnoreCase(String country);

    @Query("SELECT a FROM Airport a WHERE " +
            "LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.city) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.country) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.iataCode) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Airport> searchAirports(@Param("search") String search);

    boolean existsByIataCode(String iataCode);

    @Query("SELECT a FROM Airport a WHERE " +
            "a.latitude BETWEEN :latMin AND :latMax AND " +
            "a.longitude BETWEEN :lonMin AND :lonMax")
    List<Airport> findNearbyAirports(@Param("latMin") Double latMin,
                                     @Param("latMax") Double latMax,
                                     @Param("lonMin") Double lonMin,
                                     @Param("lonMax") Double lonMax);
}