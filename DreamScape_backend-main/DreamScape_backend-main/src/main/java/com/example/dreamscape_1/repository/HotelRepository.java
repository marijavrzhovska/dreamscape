package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByCityContainingIgnoreCase(String city);

    List<Hotel> findByNameContainingIgnoreCase(String name);

    @Query("SELECT h FROM Hotel h ORDER BY h.pricePerNight ASC")
    List<Hotel> findTopCheapHotels(Pageable pageable);

    @Query("SELECT h FROM Hotel h WHERE h.pricePerNight BETWEEN :minPrice AND :maxPrice")
    List<Hotel> findByPriceRange(@Param("minPrice") Float minPrice,
                                 @Param("maxPrice") Float maxPrice);

    @Query("SELECT h FROM Hotel h WHERE LOWER(h.city) LIKE LOWER(CONCAT('%', :city, '%')) ORDER BY h.pricePerNight ASC")
    List<Hotel> findByCityOrderByPrice(@Param("city") String city);

    @Query("SELECT h FROM Hotel h WHERE " +
            "LOWER(h.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(h.city) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Hotel> searchHotels(@Param("search") String search);
}