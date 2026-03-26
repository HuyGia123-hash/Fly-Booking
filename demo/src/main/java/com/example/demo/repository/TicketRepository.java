package com.example.demo.repository;

import com.example.demo.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    long countByFlight_FlightId(Integer flightId);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.flight.flightId = :flightId AND t.booking.status != 'Cancelled'")
    long countActiveTicketsByFlightId(@Param("flightId") Integer flightId);

    @Query("SELECT t.seatNumber FROM Ticket t WHERE t.flight.flightId = :flightId AND t.seatNumber IS NOT NULL AND t.booking.status != 'Cancelled'")
    List<String> findBookedSeatsByFlightId(@Param("flightId") Integer flightId);
}
