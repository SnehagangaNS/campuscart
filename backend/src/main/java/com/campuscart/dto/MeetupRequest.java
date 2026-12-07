package com.campuscart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public class MeetupRequest {

    @NotNull(message = "Purchase request ID is required")
    private Long purchaseRequestId;

    @NotBlank(message = "Campus meeting location is required")
    @Size(min = 3, max = 200, message = "Location must be between 3 and 200 characters")
    private String location;

    @NotNull(message = "Meetup date is required")
    private LocalDate meetupDate;

    @NotNull(message = "Meetup time is required")
    private LocalTime meetupTime;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    public Long getPurchaseRequestId() { return purchaseRequestId; }
    public void setPurchaseRequestId(Long purchaseRequestId) { this.purchaseRequestId = purchaseRequestId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getMeetupDate() { return meetupDate; }
    public void setMeetupDate(LocalDate meetupDate) { this.meetupDate = meetupDate; }

    public LocalTime getMeetupTime() { return meetupTime; }
    public void setMeetupTime(LocalTime meetupTime) { this.meetupTime = meetupTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
