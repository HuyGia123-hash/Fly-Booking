package com.example.demo.repository;

import com.example.demo.model.CrewAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CrewAssignmentRepository extends JpaRepository<CrewAssignment, Integer> {
    @Query("SELECT ca FROM CrewAssignment ca WHERE ca.flight.flightId = :flightId")
    Optional<CrewAssignment> findByFlightId(@Param("flightId") Integer flightId);
}

