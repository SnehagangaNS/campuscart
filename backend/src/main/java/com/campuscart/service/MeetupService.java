package com.campuscart.service;

import com.campuscart.dto.MeetupDto;
import com.campuscart.dto.MeetupRequest;

import java.util.List;

public interface MeetupService {
    MeetupDto proposeOrUpdateMeetup(Long studentId, MeetupRequest request);
    List<MeetupDto> getMyMeetups(Long studentId);
    MeetupDto updateMeetup(Long studentId, Long meetupId, MeetupRequest request);
    MeetupDto confirmMeetup(Long studentId, Long meetupId);
}
