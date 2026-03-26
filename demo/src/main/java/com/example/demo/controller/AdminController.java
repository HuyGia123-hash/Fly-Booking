package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private BookingService bookingService;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private CrewMemberRepository crewMemberRepository;

    @Autowired
    private CrewAssignmentRepository crewAssignmentRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private SystemLogRepository systemLogRepository;

    @GetMapping
    public String dashboard() {
        return "redirect:/admin/home";
    }

    @GetMapping("/home")
    public String adminHome(Model model) {
        // Basic Counts
        model.addAttribute("passengerCount", userRepository.count());
        model.addAttribute("flightCount", flightRepository.count());
        model.addAttribute("complaintCount", complaintRepository.count());
        model.addAttribute("crewCount", crewMemberRepository.count());

        // Revenue & Booking Stats
        List<Booking> allBookings = bookingRepository.findAll();
        java.math.BigDecimal totalRevenue = allBookings.stream()
                .filter(b -> !"Cancelled".equalsIgnoreCase(b.getStatus()))
                .map(Booking::getTotalAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalBookings", allBookings.size());
        model.addAttribute("activeFlights", flightRepository.findAll().stream()
                .filter(f -> f.getDepartureTime().isAfter(LocalDateTime.now()))
                .count());

        // Detailed Flight Stats (Load Factor)
        List<Flight> flights = flightRepository.findAll();
        List<Map<String, Object>> flightStats = flights.stream().map(f -> {
            long sold = ticketRepository.countByFlight_FlightId(f.getFlightId());
            int total = f.getAirplane().getTotalSeats();
            return Map.of(
                "flightNumber", f.getFlightNumber(),
                "route", f.getRoute(),
                "departureTime", f.getDepartureTime(),
                "sold", sold,
                "total", total,
                "status", f.getStatus()
            );
        }).toList();
        
        model.addAttribute("flightStats", flightStats);

        // Audit Logs (Latest 5)
        model.addAttribute("recentLogs", systemLogRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .toList());

        return "admin-dashboard";
    }

    @GetMapping("/passengers")
    public String listPassengers(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<User> passengerPage;
        
        if (q != null && !q.trim().isEmpty()) {
            // Simplification: for searching we'll just use a findByFullNameContaining or similar if it exists
            // For now, let's just paginate the search results manually if needed, 
            // or better, implement a repository method.
            // But to avoid changing the repository too much, I'll just use the manual list filtering for search, 
            // and repository pagination for the full list.
            
            List<User> all = userRepository.findAll();
            String query = q.trim().toLowerCase(Locale.ROOT);
            List<User> filtered = all.stream()
                .filter(u -> (u.getUsername() != null && u.getUsername().toLowerCase(Locale.ROOT).contains(query)) ||
                             (u.getFullName() != null && u.getFullName().toLowerCase(Locale.ROOT).contains(query)) ||
                             (u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).contains(query)))
                .toList();
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), filtered.size());
            List<User> content = (start < filtered.size()) ? filtered.subList(start, end) : List.of();
            passengerPage = new org.springframework.data.domain.PageImpl<>(content, pageable, filtered.size());
        } else {
            passengerPage = userRepository.findAll(pageable);
        }

        model.addAttribute("q", q);
        model.addAttribute("passengerPage", passengerPage);
        model.addAttribute("passengers", passengerPage.getContent());
        return "admin-passengers";
    }

    @GetMapping("/passengers/{userId}/tickets")
    public String passengerTickets(@PathVariable(name = "userId") Integer userId, Model model, RedirectAttributes redirectAttributes) {
        User passenger = userRepository.findById(userId).orElse(null);
        if (passenger == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy hành khách với ID: " + userId);
            return "redirect:/admin/passengers";
        }
        List<Booking> bookings = bookingService.getUserBookings(passenger);

        model.addAttribute("passenger", passenger);
        model.addAttribute("bookings", bookings);
        return "admin-passenger-tickets";
    }

    @GetMapping("/flights")
    public String listFlights(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {
        Page<Flight> flightPage = flightRepository.findAll(PageRequest.of(page, size));
        model.addAttribute("flightPage", flightPage);
        model.addAttribute("flights", flightPage.getContent());
        return "admin-flights";
    }

    @PostMapping("/flights/{flightId}/update")
    public String updateFlight(
            @PathVariable(name = "flightId") Integer flightId,
            @RequestParam(name = "departureTime") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime departureTime,
            @RequestParam(name = "arrivalTime") @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime arrivalTime,
            @RequestParam(name = "status", required = false) String status,
            org.springframework.security.core.Authentication authentication
    ) {
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        String oldStatus = flight.getStatus();
        
        flight.setDepartureTime(departureTime);
        flight.setArrivalTime(arrivalTime);
        if (status != null && !status.trim().isEmpty()) {
            flight.setStatus(status.trim());
        }
        flightRepository.save(flight);
        
        // Audit Logging
        User admin = userRepository.findByUsername(authentication.getName()).orElse(null);
        String desc = String.format("Updated flight %s: Time %s -> %s, Status %s -> %s", 
                flight.getFlightNumber(), departureTime, arrivalTime, oldStatus, flight.getStatus());
        systemLogRepository.save(new SystemLog("FLIGHT_UPDATE", desc, admin));
        
        return "redirect:/admin/flights";
    }

    @PostMapping("/flights/{flightId}/cancel")
    @org.springframework.transaction.annotation.Transactional
    public String cancelFlight(@PathVariable(name = "flightId") Integer flightId, Authentication authentication) {
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        flight.setStatus("Cancelled");
        flightRepository.save(flight);
        
        // Batch Cancel Bookings
        List<Booking> affectedBookings = bookingRepository.findAll().stream()
                .filter(b -> b.getTickets().stream().anyMatch(t -> t.getFlight().getFlightId().equals(flightId)))
                .toList();
                
        for (Booking b : affectedBookings) {
            b.setStatus("Cancelled");
            bookingRepository.save(b);
        }
        
        // Audit Logging
        User admin = userRepository.findByUsername(authentication.getName()).orElse(null);
        String desc = String.format("CANCELLED flight %s. Affected bookings: %d", 
                flight.getFlightNumber(), affectedBookings.size());
        systemLogRepository.save(new SystemLog("FLIGHT_CANCEL", desc, admin));
        
        return "redirect:/admin/flights";
    }

    @GetMapping("/complaints")
    public String listComplaints(Model model) {
        model.addAttribute("complaints", complaintRepository.findAll());
        return "admin-complaints";
    }

    @GetMapping("/crew-schedule")
    public String crewSchedule(Model model) {
        List<Flight> flights = flightRepository.findAll();

        List<CrewMember> captains = crewMemberRepository.findByMemberTypeIgnoreCase("CAPTAIN");
        List<CrewMember> receptionists = crewMemberRepository.findByMemberTypeIgnoreCase("RECEPTIONIST");

        List<CrewAssignment> assignments = crewAssignmentRepository.findAll();
        Map<Integer, CrewAssignment> assignmentsByFlightId = assignments.stream()
                .filter(a -> a.getFlight() != null && a.getFlight().getFlightId() != null)
                .collect(Collectors.toMap(
                        a -> a.getFlight().getFlightId(),
                        Function.identity(),
                        (a1, a2) -> a1
                ));

        model.addAttribute("flights", flights);
        model.addAttribute("captains", captains);
        model.addAttribute("receptionists", receptionists);
        model.addAttribute("assignmentsByFlightId", assignmentsByFlightId);
        return "admin-crew-schedule";
    }

    @PostMapping("/crew-schedule/assign")
    public String assignCrew(
            @RequestParam(name = "flightId") Integer flightId,
            @RequestParam(name = "captainId") Integer captainId,
            @RequestParam(name = "receptionistId") Integer receptionistId
    ) {
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        CrewMember captain = crewMemberRepository.findById(captainId).orElseThrow();
        CrewMember receptionist = crewMemberRepository.findById(receptionistId).orElseThrow();

        String captainType = captain.getMemberType() != null ? captain.getMemberType().toUpperCase(Locale.ROOT) : "";
        String receptionistType = receptionist.getMemberType() != null ? receptionist.getMemberType().toUpperCase(Locale.ROOT) : "";
        if (!"CAPTAIN".equals(captainType) || !"RECEPTIONIST".equals(receptionistType)) {
            // Invalid assignment, ignore rather than breaking.
            return "redirect:/admin/crew-schedule";
        }

        CrewAssignment assignment = crewAssignmentRepository.findByFlightId(flightId).orElseGet(CrewAssignment::new);
        assignment.setFlight(flight);
        assignment.setCaptain(captain);
        assignment.setReceptionist(receptionist);
        crewAssignmentRepository.save(assignment);

        return "redirect:/admin/crew-schedule";
    }

    @PostMapping("/crew-members/add")
    public String addCrewMember(@RequestParam(name = "fullName") String fullName, @RequestParam(name = "memberType") String memberType) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "redirect:/admin/crew-schedule";
        }

        String normalizedType = memberType != null ? memberType.trim().toUpperCase(Locale.ROOT) : "";
        if (!"CAPTAIN".equals(normalizedType) && !"RECEPTIONIST".equals(normalizedType)) {
            return "redirect:/admin/crew-schedule";
        }

        CrewMember member = new CrewMember();
        member.setFullName(fullName.trim());
        member.setMemberType(normalizedType);
        crewMemberRepository.save(member);

        return "redirect:/admin/crew-schedule";
    }
}

