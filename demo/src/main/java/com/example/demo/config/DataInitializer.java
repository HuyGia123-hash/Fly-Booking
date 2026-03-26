package com.example.demo.config;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            AirportRepository airportRepository,
            AirplaneRepository airplaneRepository,
            RouteRepository routeRepository,
            FlightRepository flightRepository,
            RoleRepository roleRepository,
            UserRepository userRepository) {
        return args -> {
            // 1. Roles & Admin
            if (roleRepository.count() == 0) {
                Role adminRole = new Role();
                adminRole.setRoleName("ADMIN");
                roleRepository.save(adminRole);

                Role passengerRole = new Role();
                passengerRole.setRoleName("PASSENGER");
                roleRepository.save(passengerRole);

                // Create default admin
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.TVuHOn2"); // admin123
                admin.setFullName("System Administrator");
                admin.setRole(adminRole);
                userRepository.save(admin);
            }

            // 2. Airports
            addAirport(airportRepository, "SGN", "Tan Son Nhat", "Ho Chi Minh City", "Vietnam");
            addAirport(airportRepository, "PQC", "Phu Quoc", "Phu Quoc", "Vietnam");
            addAirport(airportRepository, "HAN", "Noi Bai", "Hanoi", "Vietnam");
            addAirport(airportRepository, "SIN", "Changi", "Singapore", "Singapore");
            addAirport(airportRepository, "ICN", "Incheon", "Seoul", "South Korea");
            addAirport(airportRepository, "BKK", "Suvarnabhumi", "Bangkok", "Thailand");
            addAirport(airportRepository, "NRT", "Narita", "Tokyo", "Japan");
            addAirport(airportRepository, "CDG", "Charles de Gaulle", "Paris", "France");

            // 3. Airplane
            Airplane a321 = airplaneRepository.findAll().stream().findFirst().orElseGet(() -> {
                Airplane a = new Airplane();
                a.setModel("A321");
                a.setManufacturer("Airbus");
                a.setTotalSeats(230);
                return airplaneRepository.save(a);
            });

            if (flightRepository.count() <= 1) { // Only if empty or has very few
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VJ151", "SGN", "PQC",
                        LocalDateTime.of(2026, 4, 22, 19, 30), LocalDateTime.of(2026, 4, 22, 20, 30), 920000, "01:00", "Domestic");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VN670", "HAN", "SIN",
                        LocalDateTime.of(2026, 4, 25, 9, 0), LocalDateTime.of(2026, 4, 25, 13, 15), 3300000, "03:15", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VJ160", "SGN", "HAN",
                        LocalDateTime.of(2026, 4, 28, 8, 0), LocalDateTime.of(2026, 4, 28, 10, 10), 1500000, "02:10", "Domestic");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VN880", "SGN", "ICN",
                        LocalDateTime.of(2026, 4, 29, 23, 30), LocalDateTime.of(2026, 4, 30, 5, 0), 4900000, "05:30", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "SQ670", "SGN", "SIN",
                        LocalDateTime.of(2026, 4, 30, 11, 0), LocalDateTime.of(2026, 4, 30, 14, 0), 3200000, "02:00", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "SQ650", "SGN", "SIN",
                        LocalDateTime.of(2026, 5, 10, 9, 0), LocalDateTime.of(2026, 5, 10, 12, 0), 2800000, "02:00", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "TG561", "HAN", "BKK",
                        LocalDateTime.of(2026, 5, 11, 14, 0), LocalDateTime.of(2026, 5, 11, 15, 50), 1900000, "01:50", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VN302", "SGN", "NRT",
                        LocalDateTime.of(2026, 5, 12, 0, 10), LocalDateTime.of(2026, 5, 12, 7, 45), 7500000, "05:45", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "AF258", "SGN", "CDG",
                        LocalDateTime.of(2026, 5, 15, 22, 30), LocalDateTime.of(2026, 5, 16, 6, 30), 16000000, "13:00", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VN661", "HAN", "SIN",
                        LocalDateTime.of(2026, 5, 16, 10, 30), LocalDateTime.of(2026, 5, 16, 14, 45), 3200000, "03:15", "International");

                // Return Flights
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VJ161", "HAN", "SGN",
                        LocalDateTime.of(2026, 4, 29, 12, 0), LocalDateTime.of(2026, 4, 29, 14, 10), 1550000, "02:10", "Domestic");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VN662", "SIN", "HAN",
                        LocalDateTime.of(2026, 5, 18, 15, 0), LocalDateTime.of(2026, 5, 18, 19, 15), 3250000, "03:15", "International");
                addFlight(flightRepository, routeRepository, airportRepository, a321, "VJ152", "PQC", "SGN",
                        LocalDateTime.of(2026, 4, 24, 10, 0), LocalDateTime.of(2026, 4, 24, 11, 0), 880000, "01:00", "Domestic");
            }
        };
    }

    private void addAirport(AirportRepository repo, String code, String name, String city, String country) {
        if (!repo.existsById(code)) {
            Airport a = new Airport();
            a.setAirportCode(code);
            a.setAirportName(name);
            a.setCity(city);
            a.setCountry(country);
            repo.save(a);
        }
    }

    private void addFlight(FlightRepository fRepo, RouteRepository rRepo, AirportRepository aRepo, Airplane airplane,
            String num, String depCode, String arrCode, LocalDateTime depT, LocalDateTime arrT, long price, String duration, String type) {
        Airport dep = aRepo.findById(depCode).orElseThrow();
        Airport arr = aRepo.findById(arrCode).orElseThrow();
        
        Route route = rRepo.findAll().stream()
                .filter(r -> r.getDepartureAirport().getAirportCode().equals(depCode)
                        && r.getArrivalAirport().getAirportCode().equals(arrCode))
                .findFirst().orElseGet(() -> {
                    Route r = new Route();
                    r.setDepartureAirport(dep);
                    r.setArrivalAirport(arr);
                    r.setEstimatedDuration(LocalTime.parse(duration));
                    r.setFlightType(type);
                    return rRepo.save(r);
                });

        if (fRepo.findAll().stream().noneMatch(f -> f.getFlightNumber().equals(num))) {
            Flight f = new Flight();
            f.setFlightNumber(num);
            f.setRoute(route);
            f.setAirplane(airplane);
            f.setDepartureTime(depT);
            f.setArrivalTime(arrT);
            f.setBasePrice(new BigDecimal(price));
            f.setStatus("Scheduled");
            fRepo.save(f);
        }
    }
}
