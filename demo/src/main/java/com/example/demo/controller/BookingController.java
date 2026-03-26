package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.CouponRepository;
import com.example.demo.repository.BookingRepository;
import com.example.demo.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private com.example.demo.repository.TicketRepository ticketRepository;

    @GetMapping("/details")
    public String showPassengerForm(
            @RequestParam(name = "flightId") Integer flightId,
            @RequestParam(name = "returnFlightId", required = false) Integer returnFlightId,
            Model model) {
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        model.addAttribute("flight", flight);
        if (returnFlightId != null) {
            model.addAttribute("returnFlight", flightRepository.findById(returnFlightId).orElse(null));
        }
        model.addAttribute("ticket", new Ticket());
        return "passenger-info";
    }

    @PostMapping("/addons")
    public String showAddonsForm(
            @ModelAttribute Ticket ticket,
            @RequestParam(name = "flightId") Integer flightId,
            @RequestParam(name = "returnFlightId", required = false) Integer returnFlightId,
            @RequestParam(name = "promoCode", required = false) String promoCode,
            Authentication authentication,
            Model model) {
        
        // Temporarily store the promo code in model so it's passed forward
        model.addAttribute("promoCode", promoCode);
        
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        model.addAttribute("flight", flight);
        
        if (returnFlightId != null) {
            model.addAttribute("returnFlight", flightRepository.findById(returnFlightId).orElse(null));
            model.addAttribute("retBookedSeats", ticketRepository.findBookedSeatsByFlightId(returnFlightId));
        }
        
        model.addAttribute("depBookedSeats", ticketRepository.findBookedSeatsByFlightId(flightId));
        model.addAttribute("ticket", ticket);
        
        return "addons";
    }

    @PostMapping("/confirm")
    public String confirmBooking(
            @ModelAttribute Ticket ticket,
            @RequestParam(name = "flightId") Integer flightId,
            @RequestParam(name = "returnFlightId", required = false) Integer returnFlightId,
            @RequestParam(name = "promoCode", required = false) String promoCode,
            @RequestParam(name = "seatFee", defaultValue = "0") Integer seatFee,
            Authentication authentication,
            Model model) {

        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        Flight flight = flightRepository.findById(flightId).orElseThrow();

        // Passport Validation (1 letter + 7-8 digits)
        if (ticket.getPassportNumber() != null && !ticket.getPassportNumber().matches("^[A-Z][0-9]{7,8}$")) {
            model.addAttribute("error", "Invalid Passport format (e.g., B1234567)");
            model.addAttribute("flight", flight);
            model.addAttribute("ticket", ticket);
            return "passenger-info";
        }

        ticket.setFlight(flight);
        BigDecimal basePrice = flight.getBasePrice();

        // ... (existing price logic) ...
        BigDecimal ageMultiplier = new BigDecimal("1.0");
        if ("Child".equalsIgnoreCase(ticket.getPassengerType())) {
            ageMultiplier = new BigDecimal("0.75");
        } else if ("Infant".equalsIgnoreCase(ticket.getPassengerType())) {
            ageMultiplier = new BigDecimal("0.10");
        }

        BigDecimal discountedPrice = basePrice.multiply(ageMultiplier);
        ticket.setPrice(discountedPrice);

        if ("Deluxe".equalsIgnoreCase(ticket.getTicketClass())) {
            ticket.setPrice(ticket.getPrice().add(new BigDecimal("500000")));
        } else if ("SkyBoss".equalsIgnoreCase(ticket.getTicketClass())) {
            ticket.setPrice(ticket.getPrice().add(new BigDecimal("1500000")));
        }

        if (ticket.getExtraBaggage() != null && ticket.getExtraBaggage() > 0) {
            ticket.setPrice(ticket.getPrice().add(new BigDecimal(ticket.getExtraBaggage() * 10000)));
        }

        if (Boolean.TRUE.equals(ticket.getMealService())) {
            ticket.setPrice(ticket.getPrice().add(new BigDecimal("100000")));
        }

        if (seatFee > 0) {
            ticket.setPrice(ticket.getPrice().add(new BigDecimal(seatFee)));
        }

        List<Ticket> tickets = new ArrayList<>();

        // Process Departure Ticket
        ticket.setFlight(flight);
        calculateTicketPrice(ticket, ticket.getTicketClass(), seatFee);
        tickets.add(ticket);

        // Process Return Ticket (if applicable)
        if (returnFlightId != null) {
            flightRepository.findById(returnFlightId).ifPresent(retFlight -> {
                Ticket returnTicket = new Ticket();
                returnTicket.setPassengerName(ticket.getPassengerName());
                returnTicket.setPassengerType(ticket.getPassengerType());
                returnTicket.setPassportNumber(ticket.getPassportNumber());
                returnTicket.setTicketClass(ticket.getTicketClass());
                returnTicket.setFlight(retFlight);
                calculateTicketPrice(returnTicket, ticket.getTicketClass(), seatFee);
                tickets.add(returnTicket);
            });
        }

        Booking booking = bookingService.createBooking(user, tickets);

        // Apply Promo Code
        if (promoCode != null && !promoCode.isEmpty()) {
            couponRepository.findByCode(promoCode).ifPresent(coupon -> {
                if (Boolean.TRUE.equals(coupon.getIsActive())) {
                    BigDecimal total = booking.getTotalAmount();
                    booking.setTotalAmount(total.subtract(coupon.getDiscountAmount()).max(BigDecimal.ZERO));
                    bookingService.saveBooking(booking);
                }
            });
        }

        model.addAttribute("booking", booking);
        return "payment";
    }

    private void calculateTicketPrice(Ticket ticket, String ticketClass, Integer seatFee) {
        BigDecimal basePrice = ticket.getFlight().getBasePrice();
        BigDecimal ageMultiplier = new BigDecimal("1.0");
        if ("Child".equalsIgnoreCase(ticket.getPassengerType())) {
            ageMultiplier = new BigDecimal("0.75");
        } else if ("Infant".equalsIgnoreCase(ticket.getPassengerType())) {
            ageMultiplier = new BigDecimal("0.10");
        }

        BigDecimal price = basePrice.multiply(ageMultiplier);

        if ("Deluxe".equalsIgnoreCase(ticketClass)) {
            price = price.add(new BigDecimal("500000"));
        } else if ("SkyBoss".equalsIgnoreCase(ticketClass)) {
            price = price.add(new BigDecimal("1500000"));
        }

        if (ticket.getExtraBaggage() != null && ticket.getExtraBaggage() > 0) {
            price = price.add(new BigDecimal(ticket.getExtraBaggage() * 10000));
        }

        if (Boolean.TRUE.equals(ticket.getMealService())) {
            price = price.add(new BigDecimal("100000"));
        }

        if (seatFee != null && seatFee > 0) {
            price = price.add(new BigDecimal(seatFee));
        }

        ticket.setPrice(price);
    }

    @GetMapping("/confirmation")
    public String showConfirmation(@RequestParam(name = "bookingId") Integer bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        model.addAttribute("booking", booking);
        return "itinerary";
    }

    @PostMapping("/payment")
    public String showPaymentScreen(
            @RequestParam(name = "bookingId") Integer bookingId,
            Model model) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        model.addAttribute("booking", booking);
        return "payment";
    }

    @PostMapping("/pay")
    public String payBooking(
            @RequestParam(name = "bookingId") Integer bookingId,
            @RequestParam(name = "paymentMethod", required = false, defaultValue = "Bank Transfer") String paymentMethod,
            Model model) {
        bookingService.updateBookingStatus(bookingId, "Confirmed");
        return "redirect:/booking/trips";
    }

    @PostMapping("/cancel")
    public String cancelBooking(@RequestParam(name = "bookingId") Integer bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        Flight flight = booking.getTickets().get(0).getFlight();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime departure = flight.getDepartureTime();

        long hoursDiff = java.time.Duration.between(now, departure).toHours();
        java.math.BigDecimal refundPercent = java.math.BigDecimal.ZERO;

        if (hoursDiff >= 24) {
            refundPercent = new java.math.BigDecimal("0.9");
        } else if (hoursDiff >= 2) {
            refundPercent = new java.math.BigDecimal("0.5");
        }

        booking.setStatus("Cancelled");
        booking.setTotalAmount(booking.getTotalAmount().multiply(refundPercent));
        bookingService.saveBooking(booking);

        return "redirect:/booking/trips";
    }

    @GetMapping("/trips")
    public String listTrips(Authentication authentication, Model model) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        List<Booking> bookings = bookingService.getUserBookings(user);

        // Handle 15-min Timeouts for Pending Bookings
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (Booking b : bookings) {
            if ("Pending".equals(b.getStatus()) && b.getBookingDate().plusMinutes(15).isBefore(now)) {
                b.setStatus("Expired");
                bookingService.saveBooking(b);
            }
        }

        model.addAttribute("bookings", bookings);
        return "trips";
    }
}
