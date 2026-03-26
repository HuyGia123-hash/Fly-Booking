package com.example.demo.controller;

import com.example.demo.model.Flight;
import com.example.demo.service.FlightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Controller
public class FlightController {

    @Autowired
    private FlightService flightService;
    
    @Autowired
    private com.example.demo.repository.TicketRepository ticketRepository;

    @GetMapping("/search")
    public String searchFlights(
            @RequestParam(name = "departure", required = false) String departure,
            @RequestParam(name = "arrival", required = false) String arrival,
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(name = "returnDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "timeSlot", required = false) List<String> timeSlot,
            @RequestParam(name = "brand", required = false) List<String> brand,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        
        if (departure != null && arrival != null) {
            Pageable pageable = PageRequest.of(page, size);
            Page<Flight> flightPage = flightService.searchFlights(departure, arrival, date, maxPrice, timeSlot, brand, sort, pageable);
            model.addAttribute("flightPage", flightPage);
            model.addAttribute("flights", flightPage.getContent());
            
            if (returnDate != null) {
                // Fetch return flights
                Page<Flight> returnFlightPage = flightService.searchFlights(arrival, departure, returnDate, maxPrice, timeSlot, brand, sort, pageable);
                model.addAttribute("returnFlights", returnFlightPage.getContent());
            }

            java.util.Map<Integer, Boolean> soldOutMap = new java.util.HashMap<>();
            for(Flight f : flightPage.getContent()) {
                long activeTickets = ticketRepository.countActiveTicketsByFlightId(f.getFlightId());
                soldOutMap.put(f.getFlightId(), activeTickets >= f.getAirplane().getTotalSeats());
            }
            if (returnDate != null) {
                @SuppressWarnings("unchecked")
                List<Flight> returnFlights = (List<Flight>) model.getAttribute("returnFlights");
                for(Flight f : returnFlights) {
                    long activeTickets = ticketRepository.countActiveTicketsByFlightId(f.getFlightId());
                    soldOutMap.put(f.getFlightId(), activeTickets >= f.getAirplane().getTotalSeats());
                }
            }
            model.addAttribute("soldOutMap", soldOutMap);
        }
        
        return "search-results";
    }


    @ExceptionHandler(Exception.class)
    public String handleError(Exception e, Model model) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();
        
        try {
            String logEntry = "\n--- ERROR AT " + LocalDateTime.now() + " ---\n" + stackTrace + "\n";
            Files.write(Paths.get("c:/Users/MSI/Downloads/demo/demo/error_log.txt"), logEntry.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception ex) {}

        model.addAttribute("error", e.getMessage());
        return "error-debug"; // I'll create this simple template
    }
}
