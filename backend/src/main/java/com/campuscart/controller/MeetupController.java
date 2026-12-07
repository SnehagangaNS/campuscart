package com.campuscart.controller;

import com.campuscart.dto.MeetupDto;
import com.campuscart.dto.MeetupRequest;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.MeetupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meetups")
public class MeetupController {

    private final MeetupService meetupService;

    public MeetupController(MeetupService meetupService) {
        this.meetupService = meetupService;
    }

    @PostMapping
    public ResponseEntity<MeetupDto> proposeMeetup(@Valid @RequestBody MeetupRequest request) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(meetupService.proposeOrUpdateMeetup(studentId, request));
    }

    @GetMapping
    public ResponseEntity<List<MeetupDto>> getMyMeetups() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(meetupService.getMyMeetups(studentId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MeetupDto> updateMeetup(
            @PathVariable Long id,
            @Valid @RequestBody MeetupRequest request) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(meetupService.updateMeetup(studentId, id, request));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<MeetupDto> confirmMeetup(@PathVariable Long id) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(meetupService.confirmMeetup(studentId, id));
    }
}
