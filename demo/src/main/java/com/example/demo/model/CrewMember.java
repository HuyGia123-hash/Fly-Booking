package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "crew_members")
public class CrewMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "crew_member_id")
    private Integer crewMemberId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * Expected values:
     *  - CAPTAIN
     *  - RECEPTIONIST
     */
    @Column(name = "member_type", nullable = false, length = 20)
    private String memberType;

    public CrewMember() {}

    public Integer getCrewMemberId() {
        return crewMemberId;
    }

    public void setCrewMemberId(Integer crewMemberId) {
        this.crewMemberId = crewMemberId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMemberType() {
        return memberType;
    }

    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }
}

