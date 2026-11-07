package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.OrderType;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.User;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.RestaurantRepository;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link OrderService}. Domain collaborators and the time
 * provider are mocked with Mockito.
 */
class OrderServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 7, 12, 0);
    private static final String REST_ID = "R1";

    private OrderRepository orderRepository;
    private RestaurantRepository restaurantRepository;
    private TimeProvider timeProvider;
    private OrderService service;

    private User customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private Location location;

    @BeforeEach
    void setUp() {
        orderRepository = new OrderRepository();
        restaurantRepository = mock(RestaurantRepository.class);
        timeProvider = mock(TimeProvider.class);
        when(timeProvider.now()).thenReturn(NOW);

        service = new OrderService(orderRepository, restaurantRepository, timeProvider);

        customer = mock(User.class);
        restaurant = mock(Restaurant.class);
        location = new Location(1, 1);

        when(restaurantRepository.findById(REST_ID)).thenReturn(Optional.of(restaurant));
        when(restaurant.isOpen()).thenReturn(true);
        when(restaurant.isWithinDeliveryZone(location)).thenReturn(true);
        when(restaurant.getMinimumOrderValue()).thenReturn(0.0);

        items = Collections.singletonList(item(1, true));
    }

    private OrderItem item(int quantity, boolean available) {
        MenuItem menuItem = mock(MenuItem.class);
        when(menuItem.isAvailable()).thenReturn(available);
        OrderItem orderItem = mock(OrderItem.class);
        when(orderItem.getQuantity()).thenReturn(quantity);
        when(orderItem.getMenuItem()).thenReturn(menuItem);
        return orderItem;
    }

    private Order placeValid() {
        return service.placeOrder(customer, REST_ID, items, "Main St", location);
    }

    // ---------- placeOrder: success ----------

    @Test
    void defaultConstructorWorks() {
        OrderService defaultService = new OrderService(orderRepository, restaurantRepository);
        Order order = defaultService.placeOrder(customer, REST_ID, items, "Main St", location);
        assertNotNull(order);
    }

    @Test
    void placeStandardOrderIsSavedWithPendingStatus() {
        Order order = placeValid();

        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals("ORD-1", order.getId());
        assertSame(order, orderRepository.findById("ORD-1").get());
    }

    @Test
    void orderIdsIncrement() {
        Order first = placeValid();
        Order second = placeValid();

        assertEquals("ORD-1", first.getId());
        assertEquals("ORD-2", second.getId());
        assertEquals(2, orderRepository.findAll().size());
    }

    @Test
    void placeExpressOrder() {
        Order order = service.placeOrder(customer, REST_ID, items, "Main St", location,
                OrderType.EXPRESS, null);
        assertNotNull(order);
        assertEquals(1, orderRepository.findAll().size());
    }

    @Test
    void placeScheduledOrderInTheFuture() {
        Order order = service.placeOrder(customer, REST_ID, items, "Main St", location,
                OrderType.SCHEDULED, NOW.plusHours(1));
        assertNotNull(order);
        assertEquals(1, orderRepository.findAll().size());
    }

    // ---------- placeOrder: validation failures ----------

    @Test
    void nullCustomerIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(null, REST_ID, items, "Main St", location));
    }

    @Test
    void nullOrderTypeIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, "Main St", location, null, null));
    }

    @Test
    void unknownRestaurantIsRejected() {
        when(restaurantRepository.findById("X")).thenReturn(Optional.empty());
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, "X", items, "Main St", location));
    }

    @Test
    void closedRestaurantIsRejected() {
        when(restaurant.isOpen()).thenReturn(false);
        assertThrows(InvalidOrderException.class, this::placeValid);
    }

    @Test
    void nullItemsAreRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, null, "Main St", location));
    }

    @Test
    void emptyItemsAreRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, Collections.emptyList(),
                        "Main St", location));
    }

    @Test
    void zeroQuantityIsRejected() {
        List<OrderItem> bad = Collections.singletonList(item(0, true));
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, bad, "Main St", location));
    }

    @Test
    void negativeQuantityIsRejected() {
        List<OrderItem> bad = Collections.singletonList(item(-2, true));
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, bad, "Main St", location));
    }

    @Test
    void unavailableItemIsRejected() {
        List<OrderItem> bad = Collections.singletonList(item(1, false));
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, bad, "Main St", location));
    }

    @Test
    void nullAddressIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, null, location));
    }

    @Test
    void blankAddressIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, "   ", location));
    }

    @Test
    void nullLocationIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, "Main St", null));
    }

    @Test
    void addressOutsideDeliveryZoneIsRejected() {
        when(restaurant.isWithinDeliveryZone(location)).thenReturn(false);
        assertThrows(InvalidOrderException.class, this::placeValid);
    }

    @Test
    void scheduledOrderWithoutTimeIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, "Main St", location,
                        OrderType.SCHEDULED, null));
    }

    @Test
    void scheduledOrderInThePastIsRejected() {
        assertThrows(InvalidOrderException.class,
                () -> service.placeOrder(customer, REST_ID, items, "Main St", location,
                        OrderType.SCHEDULED, NOW.minusHours(1)));
    }

    @Test
    void orderBelowMinimumValueIsRejected() {
        when(restaurant.getMinimumOrderValue()).thenReturn(1_000_000.0);
        assertThrows(InvalidOrderException.class, this::placeValid);
    }

    @Test
    void rejectedOrderIsNotSavedAndCounterNotIncremented() {
        when(restaurant.isOpen()).thenReturn(false);
        assertThrows(InvalidOrderException.class, this::placeValid);
        assertEquals(0, orderRepository.findAll().size());

        when(restaurant.isOpen()).thenReturn(true);
        assertEquals("ORD-1", placeValid().getId());
    }

    // ---------- cancelOrder ----------

    @Test
    void pendingOrderCanBeCancelled() {
        Order order = placeValid();
        Order cancelled = service.cancelOrder(order.getId());
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancellingUnknownOrderFails() {
        assertThrows(InvalidOrderException.class, () -> service.cancelOrder("nope"));
    }

    @Test
    void nonPendingOrderCannotBeCancelled() {
        Order order = placeValid();
        service.updateStatus(order.getId(), OrderStatus.CONFIRMED);
        assertThrows(InvalidOrderException.class, () -> service.cancelOrder(order.getId()));
    }

    // ---------- updateStatus ----------

    @Test
    void validTransitionIsAccepted() {
        Order order = placeValid();
        Order updated = service.updateStatus(order.getId(), OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, updated.getStatus());
    }

    @Test
    void invalidTransitionIsRejected() {
        Order order = placeValid();
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), OrderStatus.DELIVERED));
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void updatingUnknownOrderFails() {
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus("nope", OrderStatus.CONFIRMED));
    }

    @Test
    void nullStatusIsRejected() {
        Order order = placeValid();
        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(order.getId(), null));
    }

    @Test
    void deliveredOrderCannotBeModified() {
        Order order = placeValid();
        String id = order.getId();
        service.updateStatus(id, OrderStatus.CONFIRMED);
        service.updateStatus(id, OrderStatus.PREPARING);
        service.updateStatus(id, OrderStatus.READY);
        service.updateStatus(id, OrderStatus.OUT_FOR_DELIVERY);
        service.updateStatus(id, OrderStatus.DELIVERED);

        assertThrows(InvalidOrderException.class,
                () -> service.updateStatus(id, OrderStatus.PREPARING));
    }
}