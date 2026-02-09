package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Taxi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface TaxiRepository extends JpaRepository<Taxi, Long> {

    List<Taxi> findByProviderContainingIgnoreCase(String provider);

    List<Taxi> findByTypeContainingIgnoreCase(String type);

    @Query("SELECT t FROM Taxi t ORDER BY t.price ASC")
    List<Taxi> findTopCheapTaxis(Pageable pageable);

    @Query("SELECT t FROM Taxi t WHERE t.price BETWEEN :minPrice AND :maxPrice")
    List<Taxi> findByPriceRange(@Param("minPrice") Float minPrice,
                                @Param("maxPrice") Float maxPrice);

    List<Taxi> findAllByOrderByPriceAsc();

    @Query("SELECT t FROM Taxi t WHERE " +
            "LOWER(t.provider) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(t.type) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Taxi> searchTaxis(@Param("search") String search);
}
