package com.example.club.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "camp_members", uniqueConstraints = @UniqueConstraint(columnNames = {"club_id", "student_number"}))
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long clubId;

    @Column(nullable = false)
    private boolean clubAdmin;

    public boolean isClubAdmin() { return clubAdmin; }

    public void setClubAdmin(boolean clubAdmin) { this.clubAdmin = clubAdmin; }

    @Column(nullable = false)
    private String studentNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String department;

    private String email;

    private String phoneNumber;

    protected Member(){}

    public Member(Long id, Long clubId, String studentNumber, String name, String department, String email, String phoneNumber) {
        this.id = id;
        this.clubId = clubId;
        this.studentNumber = studentNumber;
        this.name = name;
        this.department = department;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public Long getClubId() { return clubId; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
