package com.campuscart.service.impl;

import com.campuscart.dto.MeetupDto;
import com.campuscart.dto.MeetupRequest;
import com.campuscart.entity.*;
import com.campuscart.exception.ConflictException;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.MeetupRepository;
import com.campuscart.repository.PurchaseRequestRepository;
import com.campuscart.repository.StudentRepository;
import com.campuscart.service.MeetupService;
import com.campuscart.service.ReservationExpiryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class MeetupServiceImpl implements MeetupService {

    private final MeetupRepository meetupRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final StudentRepository studentRepository;
    private final EntityMapper entityMapper;
    private final ReservationExpiryService expiryService;
    private final TransactionTemplate transactionTemplate;

    public MeetupServiceImpl(
            MeetupRepository meetupRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            StudentRepository studentRepository,
            EntityMapper entityMapper,
            ReservationExpiryService expiryService,
            TransactionTemplate transactionTemplate) {
        this.meetupRepository = meetupRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.studentRepository = studentRepository;
        this.entityMapper = entityMapper;
        this.expiryService = expiryService;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public MeetupDto proposeOrUpdateMeetup(Long studentId, MeetupRequest request) {
        expiryService.expireIfOverdue(request.getPurchaseRequestId());
        return transactionTemplate.execute(status -> {
            PurchaseRequest pr = purchaseRequestRepository.findByIdWithDetails(request.getPurchaseRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase request not found."));

            verifyParticipant(pr, studentId);

            if (pr.getStatus() != PurchaseRequestStatus.ACCEPTED) {
                throw new ConflictException("Meetups can only be arranged for accepted purchase requests.");
            }

            Student proposer = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found."));

            Meetup meetup = meetupRepository.findByPurchaseRequestId(pr.getId())
                    .orElseGet(Meetup::new);

            boolean isUpdate = meetup.getId() != null;
            meetup.setPurchaseRequest(pr);
            meetup.setProposedBy(proposer);
            meetup.setLocation(request.getLocation().trim());
            meetup.setMeetupDate(request.getMeetupDate());
            meetup.setMeetupTime(request.getMeetupTime());
            meetup.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);

            boolean isBuyer = pr.getBuyer().getId().equals(studentId);
            meetup.setBuyerConfirmed(isBuyer);
            meetup.setSellerConfirmed(!isBuyer);
            meetup.setStatus(isUpdate ? MeetupStatus.RESCHEDULED : MeetupStatus.PROPOSED);

            Meetup saved = meetupRepository.save(meetup);
            return entityMapper.toMeetupDto(saved);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<MeetupDto> getMyMeetups(Long studentId) {
        List<Meetup> meetups = meetupRepository.findByParticipantId(studentId);
        List<MeetupDto> result = new ArrayList<>();
        for (Meetup meetup : meetups) {
            result.add(entityMapper.toMeetupDto(meetup));
        }
        return result;
    }

    @Override
    public MeetupDto updateMeetup(Long studentId, Long meetupId, MeetupRequest request) {
        meetupRepository.findPurchaseRequestIdById(meetupId)
                .ifPresent(expiryService::expireIfOverdue);
        return transactionTemplate.execute(status -> {
            Meetup meetup = meetupRepository.findById(meetupId)
                    .orElseThrow(() -> new ResourceNotFoundException("Meetup not found."));
            PurchaseRequest pr = meetup.getPurchaseRequest();
            verifyParticipant(pr, studentId);

            if (pr.getStatus() != PurchaseRequestStatus.ACCEPTED) {
                throw new ConflictException("Meetup cannot be updated because the purchase request is no longer active.");
            }

            Student proposer = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found."));

            meetup.setProposedBy(proposer);
            meetup.setLocation(request.getLocation().trim());
            meetup.setMeetupDate(request.getMeetupDate());
            meetup.setMeetupTime(request.getMeetupTime());
            meetup.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);

            boolean isBuyer = pr.getBuyer().getId().equals(studentId);
            meetup.setBuyerConfirmed(isBuyer);
            meetup.setSellerConfirmed(!isBuyer);
            meetup.setStatus(MeetupStatus.RESCHEDULED);

            return entityMapper.toMeetupDto(meetupRepository.save(meetup));
        });
    }

    @Override
    public MeetupDto confirmMeetup(Long studentId, Long meetupId) {
        meetupRepository.findPurchaseRequestIdById(meetupId)
                .ifPresent(expiryService::expireIfOverdue);
        return transactionTemplate.execute(status -> {
            Meetup meetup = meetupRepository.findById(meetupId)
                    .orElseThrow(() -> new ResourceNotFoundException("Meetup not found."));
            PurchaseRequest pr = meetup.getPurchaseRequest();
            verifyParticipant(pr, studentId);

            if (pr.getStatus() != PurchaseRequestStatus.ACCEPTED) {
                throw new ConflictException("Meetup cannot be confirmed for a closed purchase request.");
            }

            if (pr.getBuyer().getId().equals(studentId)) {
                meetup.setBuyerConfirmed(true);
            } else {
                meetup.setSellerConfirmed(true);
            }

            if (meetup.isBuyerConfirmed() && meetup.isSellerConfirmed()) {
                meetup.setStatus(MeetupStatus.CONFIRMED);
            }

            return entityMapper.toMeetupDto(meetupRepository.save(meetup));
        });
    }

    private void verifyParticipant(PurchaseRequest pr, Long studentId) {
        boolean isBuyer = pr.getBuyer().getId().equals(studentId);
        boolean isSeller = pr.getSeller().getId().equals(studentId);
        if (!isBuyer && !isSeller) {
            throw new ForbiddenException("Only the buyer and seller can coordinate this meetup.");
        }
    }
}
