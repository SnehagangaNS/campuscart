package com.campuscart.service;

import com.campuscart.entity.PurchaseRequestStatus;
import com.campuscart.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseRequestStateMachineTest {

    private final PurchaseRequestStateMachine stateMachine = new PurchaseRequestStateMachine();

    @Test
    void validTransitionsSucceed() {
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.ACCEPTED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.REJECTED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.CANCELLED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.CLOSED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.ACCEPTED, PurchaseRequestStatus.COMPLETED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.ACCEPTED, PurchaseRequestStatus.CANCELLED));
        assertTrue(stateMachine.canTransition(PurchaseRequestStatus.ACCEPTED, PurchaseRequestStatus.EXPIRED));
        assertDoesNotThrow(() -> stateMachine.validateTransition(
                PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.ACCEPTED));
    }

    @Test
    void invalidTransitionsThrowException() {
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.COMPLETED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.REQUESTED, PurchaseRequestStatus.EXPIRED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.REJECTED, PurchaseRequestStatus.ACCEPTED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.CANCELLED, PurchaseRequestStatus.ACCEPTED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.EXPIRED, PurchaseRequestStatus.ACCEPTED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.EXPIRED, PurchaseRequestStatus.COMPLETED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.CLOSED, PurchaseRequestStatus.ACCEPTED));
        assertThrows(InvalidStateTransitionException.class, () ->
                stateMachine.validateTransition(PurchaseRequestStatus.COMPLETED, PurchaseRequestStatus.CANCELLED));
    }
}
