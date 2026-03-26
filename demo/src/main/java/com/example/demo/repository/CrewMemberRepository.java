package com.example.demo.repository;

import com.example.demo.model.CrewMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrewMemberRepository extends JpaRepository<CrewMember, Integer> {
    List<CrewMember> findByMemberTypeIgnoreCase(String memberType);
}

