package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Transactional
    public Booking createBooking(User user, List<Ticket> tickets) {
        if (tickets == null || tickets.isEmpty()) throw new RuntimeException("No tickets provided");
        
        Flight flight = tickets.get(0).getFlight();
        long sold = ticketRepository.countByFlight_FlightId(flight.getFlightId());
        int total = flight.getAirplane().getTotalSeats();
        
        if (sold + tickets.size() > total) {
            throw new RuntimeException("Not enough seats available! Only " + (total - sold) + " left.");
        }

        // Dynamic Pricing: +10% if < 20% seats left
        boolean surgePricing = (total - sold) <= (total * 0.2);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTickets(tickets);
        booking.setTripType(tickets.size() > 1 ? "Round-Trip" : "One-Way");
        booking.setStatus("Pending");
        booking.setPaymentStatus("Unpaid");

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Ticket ticket : tickets) {
            BigDecimal price = ticket.getPrice();
            if (surgePricing) {
                price = price.multiply(new BigDecimal("1.10"));
            }
            ticket.setPrice(price);
            totalAmount = totalAmount.add(price);
        }
        booking.setTotalAmount(totalAmount);

        final Booking savedBooking = bookingRepository.save(booking);
        
        for (Ticket ticket : tickets) {
            ticket.setBooking(savedBooking);
            ticketRepository.save(ticket);
        }

        return savedBooking;
    }

    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUser(user);
    }

    @Transactional
    public void updateBookingStatus(Integer bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setStatus(status);
        if ("Confirmed".equalsIgnoreCase(status)) {
            booking.setPaymentStatus("Paid");
        }
        bookingRepository.save(booking);
    }

    @Transactional
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }
}
