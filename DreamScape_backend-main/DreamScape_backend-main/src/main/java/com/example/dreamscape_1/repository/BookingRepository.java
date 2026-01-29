package com.example.dreamscape_1.repository;

import com.example.dreamscape_1.models.Booking;
import com.example.dreamscape_1.models.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.bookingDate DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status = :status ORDER BY b.bookingDate DESC")
    List<Booking> findByUserIdAndStatus(@Param("userId") Long userId,
                                        @Param("status") BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.flight.id = :flightId")
    List<Booking> findByFlightId(@Param("flightId") Long flightId);

    List<Booking> findByContactEmailContainingIgnoreCase(String email);

    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :startDate AND :endDate ORDER BY b.bookingDate DESC")
    List<Booking> findByBookingDateBetween(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    List<Booking> findByStatusOrderByBookingDateDesc(BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE " +
            "LOWER(b.bookingReference) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(b.user.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(b.user.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(b.contactEmail) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Booking> searchBookings(@Param("search") String search);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.status = 'CONFIRMED'")
    Double getTotalRevenue();

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE " +
            "b.status = 'CONFIRMED' AND " +
            "b.bookingDate BETWEEN :startDate AND :endDate")
    Double getRevenueForPeriod(@Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate);
}