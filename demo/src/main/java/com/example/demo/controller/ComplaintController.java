package com.example.demo.controller;

import com.example.demo.model.Complaint;
import com.example.demo.model.Flight;
import com.example.demo.model.User;
import com.example.demo.repository.ComplaintRepository;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/complaint")
public class ComplaintController {

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/new")
    public String showComplaintForm(@RequestParam(name = "flightId") Integer flightId, Model model) {
        Flight flight = flightRepository.findById(flightId).orElseThrow();
        model.addAttribute("flight", flight);
        return "complaint";
    }

    @PostMapping("/submit")
    public String submitComplaint(@RequestParam(name = "flightId") Integer flightId, @RequestParam(name = "content") String content, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        Flight flight = flightRepository.findById(flightId).orElseThrow();

        Complaint complaint = new Complaint();
        complaint.setPassenger(user);
        complaint.setFlight(flight);
        complaint.setContent(content);
        complaint.setStatus("Open");
        
        complaintRepository.save(complaint);
        return "redirect:/booking/trips";
    }
}
