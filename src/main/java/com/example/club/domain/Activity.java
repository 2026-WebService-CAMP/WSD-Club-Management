package com.example.club.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "camp_activities")
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Long clubId;

    @Column(nullable = false)
    private String title;

    private String description;

    private LocalDate activityDate;

    private String location;

    private String reportContent;

    @OneToMany(mappedBy = "activity", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Attachment> attachments = new ArrayList<>();

    protected Activity(){}

    public Activity(Long id, Long clubId, String title, String description, LocalDate activityDate, String location, String reportContent) {
        this.id = id;
        this.clubId = clubId;
        this.title = title;
        this.description = description;
        this.activityDate = activityDate;
        this.location = location;
        this.reportContent = reportContent;
    }

    public void update(String title, String description,
                       String location, String reportContent,
                       LocalDate activityDate) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.reportContent = reportContent;
        this.activityDate = activityDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getReportContent() {
        return reportContent;
    }

    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }
}
