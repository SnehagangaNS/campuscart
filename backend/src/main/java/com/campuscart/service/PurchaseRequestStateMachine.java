package com.campuscart.service;

import com.campuscart.entity.PurchaseRequestStatus;
import com.campuscart.exception.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Finite State Machine (TOC concept) governing valid lifecycle transitions
 * for campus purchase requests.
 */
@Component
public class PurchaseRequestStateMachine {

    private final Map<PurchaseRequestStatus, Set<PurchaseRequestStatus>> transitions;

    public PurchaseRequestStateMachine() {
        transitions = new EnumMap<>(PurchaseRequestStatus.class);
        transitions.put(PurchaseRequestStatus.REQUESTED, EnumSet.of(
                PurchaseRequestStatus.ACCEPTED,
                PurchaseRequestStatus.REJECTED,
                PurchaseRequestStatus.CANCELLED,
                PurchaseRequestStatus.CLOSED
        ));
        transitions.put(PurchaseRequestStatus.ACCEPTED, EnumSet.of(
                PurchaseRequestStatus.COMPLETED,
                PurchaseRequestStatus.CANCELLED,
                PurchaseRequestStatus.EXPIRED
        ));
        transitions.put(PurchaseRequestStatus.REJECTED, EnumSet.noneOf(PurchaseRequestStatus.class));
        transitions.put(PurchaseRequestStatus.CANCELLED, EnumSet.noneOf(PurchaseRequestStatus.class));
        transitions.put(PurchaseRequestStatus.COMPLETED, EnumSet.noneOf(PurchaseRequestStatus.class));
        transitions.put(PurchaseRequestStatus.EXPIRED, EnumSet.noneOf(PurchaseRequestStatus.class));
        transitions.put(PurchaseRequestStatus.CLOSED, EnumSet.noneOf(PurchaseRequestStatus.class));
    }

    public boolean canTransition(PurchaseRequestStatus current, PurchaseRequestStatus target) {
        if (current == null || target == null) {
            return false;
        }
        return transitions.getOrDefault(current, EnumSet.noneOf(PurchaseRequestStatus.class)).contains(target);
    }

    public void validateTransition(PurchaseRequestStatus current, PurchaseRequestStatus target) {
        if (!canTransition(current, target)) {
            throw new InvalidStateTransitionException(
                    String.format("Invalid purchase request transition from %s to %s.", current, target));
        }
    }
}
