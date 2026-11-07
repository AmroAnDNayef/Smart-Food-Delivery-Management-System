package com.fooddelivery.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OrderStatusTest {

    @Test
    void orderMovesThroughTheWholeLifecycle() {
        assertTrue(OrderStatus.PENDING.canMoveTo(OrderStatus.CONFIRMED));
        assertTrue(OrderStatus.CONFIRMED.canMoveTo(OrderStatus.PREPARING));
        assertTrue(OrderStatus.PREPARING.canMoveTo(OrderStatus.READY));
        assertTrue(OrderStatus.READY.canMoveTo(OrderStatus.OUT_FOR_DELIVERY));
        assertTrue(OrderStatus.OUT_FOR_DELIVERY.canMoveTo(OrderStatus.DELIVERED));
    }

    @Test
    void pendingOrderCanBeCancelled() {
        assertTrue(OrderStatus.PENDING.canMoveTo(OrderStatus.CANCELLED));
    }

    @Test
    void statesCannotBeSkipped() {
        assertFalse(OrderStatus.PENDING.canMoveTo(OrderStatus.PREPARING));
        assertFalse(OrderStatus.PENDING.canMoveTo(OrderStatus.DELIVERED));
        assertFalse(OrderStatus.CONFIRMED.canMoveTo(OrderStatus.READY));
        assertFalse(OrderStatus.PREPARING.canMoveTo(OrderStatus.OUT_FOR_DELIVERY));
        assertFalse(OrderStatus.READY.canMoveTo(OrderStatus.DELIVERED));
    }

    @Test
    void statesCannotGoBackwards() {
        assertFalse(OrderStatus.CONFIRMED.canMoveTo(OrderStatus.PENDING));
        assertFalse(OrderStatus.PREPARING.canMoveTo(OrderStatus.CONFIRMED));
        assertFalse(OrderStatus.OUT_FOR_DELIVERY.canMoveTo(OrderStatus.READY));
        assertFalse(OrderStatus.DELIVERED.canMoveTo(OrderStatus.OUT_FOR_DELIVERY));
    }

    @Test
    void onlyPendingOrdersCanBeCancelled() {
        for (OrderStatus status : OrderStatus.values()) {
            if (status != OrderStatus.PENDING) {
                assertFalse(status.canMoveTo(OrderStatus.CANCELLED),
                        status + " should not be cancellable");
            }
        }
    }

    @Test
    void deliveredIsFinal() {
        for (OrderStatus next : OrderStatus.values()) {
            assertFalse(OrderStatus.DELIVERED.canMoveTo(next));
        }
    }

    @Test
    void cancelledIsFinal() {
        for (OrderStatus next : OrderStatus.values()) {
            assertFalse(OrderStatus.CANCELLED.canMoveTo(next));
        }
    }

    @Test
    void statusCannotMoveToItself() {
        for (OrderStatus status : OrderStatus.values()) {
            assertFalse(status.canMoveTo(status));
        }
    }

    @Test
    void exactlySixTransitionsAreAllowed() {
        int allowed = 0;
        for (OrderStatus from : OrderStatus.values()) {
            for (OrderStatus to : OrderStatus.values()) {
                if (from.canMoveTo(to)) {
                    allowed++;
                }
            }
        }
        assertEquals(6, allowed);
    }
}