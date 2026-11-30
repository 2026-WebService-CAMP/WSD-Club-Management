package com.example.club.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "camp_attendances",
        uniqueConstraints = {@UniqueConstraint( columnNames = {"member_id", "activity_id"})}) // 중복 방지용
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(nullable = false)
    private String status;

    protected Attendance(){}

    public Attendance(Long id, Member member, Activity activity, String status) {
        this.id = id;
        this.member = member;
        this.activity = activity;
        this.status = status;
    }

    public void updateAttendance(String status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
