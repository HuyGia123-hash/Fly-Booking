package com.example.demo.service;

import com.example.demo.model.Flight;
import com.example.demo.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlightService {

    @Autowired
    private FlightRepository flightRepository;

    public Page<Flight> searchFlights(String departure, String arrival, LocalDate date, BigDecimal maxPrice, List<String> timeSlot, List<String> brand, String sort, Pageable pageable) {
        List<Flight> flights = flightRepository.findByDepartureAndArrival(departure, arrival);
        
        boolean holiday = date != null && isHoliday(date);

        List<Flight> filtered = flights.stream()
            .filter(f -> date == null || f.getDepartureTime().toLocalDate().equals(date))
            .peek(f -> {
                if (holiday) f.setBasePrice(f.getBasePrice().multiply(new BigDecimal("1.2")));
            })
            .filter(f -> maxPrice == null || f.getBasePrice().compareTo(maxPrice) <= 0)
            .filter(f -> {
                if (timeSlot == null || timeSlot.isEmpty()) return true;
                int hour = f.getDepartureTime().getHour();
                if (timeSlot.contains("morning") && hour >= 6 && hour < 12) return true;
                if (timeSlot.contains("afternoon") && hour >= 12 && hour < 18) return true;
                if (timeSlot.contains("evening") && (hour >= 18 || hour < 6)) return true;
                return false;
            })
            .filter(f -> {
                if (brand == null || brand.isEmpty()) return true;
                return brand.contains(f.getAirplane().getManufacturer());
            })
            .sorted((f1, f2) -> {
                if ("price_asc".equals(sort)) return f1.getBasePrice().compareTo(f2.getBasePrice());
                if ("time_asc".equals(sort)) return f1.getDepartureTime().compareTo(f2.getDepartureTime());
                return 0;
            })
            .toList();

        // Manual pagination for the stream results
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        
        if (start > filtered.size()) {
            return new PageImpl<>(List.of(), pageable, filtered.size());
        }
        
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    public Page<Flight> getAllFlights(Pageable pageable) {
        return flightRepository.findAll(pageable);
    }

    public void updateFlightStatuses() {
        List<Flight> flights = flightRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        for (Flight f : flights) {
            if ("Scheduled".equals(f.getStatus()) && f.getDepartureTime().isBefore(now)) {
                f.setStatus("Departed");
                flightRepository.save(f);
            }
        }
    }

    public boolean checkScheduleConflict(Flight newFlight) {
        List<Flight> airplaneFlights = flightRepository.findAll().stream()
            .filter(f -> f.getAirplane().getAirplaneId().equals(newFlight.getAirplane().getAirplaneId()))
            .toList();
            
        for (Flight existing : airplaneFlights) {
            // Check if new flight starts before 45 mins after existing ends
            if (newFlight.getDepartureTime().isAfter(existing.getArrivalTime()) &&
                Duration.between(existing.getArrivalTime(), newFlight.getDepartureTime()).toMinutes() < 45) {
                return true;
            }
            // Check if existing flight starts before 45 mins after new ends
            if (existing.getDepartureTime().isAfter(newFlight.getArrivalTime()) &&
                Duration.between(newFlight.getArrivalTime(), existing.getDepartureTime()).toMinutes() < 45) {
                return true;
            }
        }
        return false;
    }

    private boolean isHoliday(java.time.LocalDate date) {
        int month = date.getMonthValue();
        int day = date.getDayOfMonth();
        // Vietnam Holidays: 1/1, 30/4, 1/5, 2/9
        if (month == 1 && day == 1) return true;
        if (month == 4 && day == 30) return true;
        if (month == 5 && day == 1) return true;
        if (month == 9 && day == 2) return true;
        return false;
    }

    public String getFlightType(Flight flight) {
        if (flight.getRoute() != null && flight.getRoute().getFlightType() != null) {
            return flight.getRoute().getFlightType();
        }
        // Fallback for older data
        long hours = java.time.Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toHours();
        return hours >= 4 ? "International" : "Domestic";
    }
}
