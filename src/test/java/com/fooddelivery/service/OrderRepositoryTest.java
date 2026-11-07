package com.fooddelivery.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Order;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link OrderRepository}.
 */
class OrderRepositoryTest {

    private Order orderWithId(String id) {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(id);
        return order;
    }

    @Test
    void savedOrderCanBeFoundById() {
        OrderRepository repo = new OrderRepository();
        Order order = orderWithId("A");
        repo.save(order);
        assertSame(order, repo.findById("A").get());
    }

    @Test
    void unknownIdReturnsEmpty() {
        assertTrue(new OrderRepository().findById("missing").isEmpty());
    }

    @Test
    void savingSameIdReplacesOrder() {
        OrderRepository repo = new OrderRepository();
        Order first = orderWithId("A");
        Order second = orderWithId("A");
        repo.save(first);
        repo.save(second);
        assertSame(second, repo.findById("A").get());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void findAllKeepsInsertionOrder() {
        OrderRepository repo = new OrderRepository();
        Order a = orderWithId("A");
        Order b = orderWithId("B");
        repo.save(a);
        repo.save(b);
        List<Order> all = repo.findAll();
        assertEquals(List.of(a, b), all);
    }

    @Test
    void findAllReturnsACopy() {
        OrderRepository repo = new OrderRepository();
        repo.save(orderWithId("A"));
        repo.findAll().clear();
        assertEquals(1, repo.findAll().size());
    }
}