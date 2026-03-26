package com.example.demo.repository;

import com.example.demo.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Integer> {
    
    @Query("SELECT f FROM Flight f WHERE " +
           "(f.route.departureAirport.airportCode = :dep OR f.route.departureAirport.city = :dep) AND " +
           "(f.route.arrivalAirport.airportCode = :arr OR f.route.arrivalAirport.city = :arr)")
    Page<Flight> findByDepartureAndArrivalPaginated(@Param("dep") String dep, @Param("arr") String arr, Pageable pageable);

    @Query("SELECT f FROM Flight f WHERE " +
           "(f.route.departureAirport.airportCode = :dep OR f.route.departureAirport.city = :dep) AND " +
           "(f.route.arrivalAirport.airportCode = :arr OR f.route.arrivalAirport.city = :arr)")
    List<Flight> findByDepartureAndArrival(@Param("dep") String dep, @Param("arr") String arr);

    List<Flight> findByRoute_DepartureAirportCityAndRoute_ArrivalAirportCity(String departureCity, String arrivalCity);
}
