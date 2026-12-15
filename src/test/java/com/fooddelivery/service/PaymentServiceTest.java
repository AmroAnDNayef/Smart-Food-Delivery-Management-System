package com.fooddelivery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fooddelivery.domain.Location;
import com.fooddelivery.domain.MenuItem;
import com.fooddelivery.domain.Order;
import com.fooddelivery.domain.OrderItem;
import com.fooddelivery.domain.OrderStatus;
import com.fooddelivery.domain.PaymentStatus;
import com.fooddelivery.domain.Restaurant;
import com.fooddelivery.domain.Role;
import com.fooddelivery.domain.User;
import com.fooddelivery.notification.NotificationService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PaymentService} and {@link CashPaymentProcessor}.
 * The payment processor and the notification service are mocked with Mockito.
 */
class PaymentServiceTest {

    private PaymentProcessor processor;
    private NotificationService notificationService;
    private PaymentService service;
    private Order order;

    @BeforeEach
    void setUp() {
        processor = mock(PaymentProcessor.class);
        notificationService = mock(NotificationService.class);
        service = new PaymentService(processor, notificationService);
        order = createOrder();
        when(processor.process(anyDouble())).thenReturn(true);
    }

    private Order createOrder() {
        User customer = new User("sara", "1234", Role.CUSTOMER);
        Restaurant restaurant = new Restaurant("r1", "Pizza Place", true);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(new MenuItem("Pizza", 20.0, true), 2));
        return new Order("ORD-1", customer, restaurant, items, "Street 1", new Location(1, 1));
    }

    // ---------- valid payment ----------

    @Test
    void validPaymentIsProcessedAndRecordedAsPaid() {
        PaymentStatus result = service.pay(order, 40.0);

        assertEquals(PaymentStatus.PAID, result);
        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
        verify(processor).process(40.0);
    }

    @Test
    void customerIsNotifiedWhenPaymentSucceeds() {
        service.pay(order, 40.0);
        verify(notificationService).send("Payment received for order ORD-1");
    }

    @Test
    void paymentCoversFinalPriceIncludingDeliveryFee() {
        order.setFinalPrice(50.0);
        assertEquals(PaymentStatus.PAID, service.pay(order, 50.0));
    }

    @Test
    void overpaymentIsAccepted() {
        assertEquals(PaymentStatus.PAID, service.pay(order, 100.0));
    }

    // ---------- invalid payment ----------

    @Test
    void insufficientAmountIsRejectedAndRecordedAsFailed() {
        PaymentStatus result = service.pay(order, 10.0);

        assertEquals(PaymentStatus.FAILED, result);
        assertEquals(PaymentStatus.FAILED, order.getPaymentStatus());
        verify(processor, never()).process(anyDouble());
        verify(notificationService, never()).send(anyString());
    }

    @Test
    void paymentDeclinedByProcessorIsRecordedAsFailed() {
        when(processor.process(anyDouble())).thenReturn(false);

        assertEquals(PaymentStatus.FAILED, service.pay(order, 40.0));
        verify(notificationService, never()).send(anyString());
    }

    @Test
    void failedPaymentCanBeRetried() {
        service.pay(order, 10.0);
        assertEquals(PaymentStatus.FAILED, order.getPaymentStatus());

        assertEquals(PaymentStatus.PAID, service.pay(order, 40.0));
    }

    @Test
    void alreadyPaidOrderCannotBePaidAgain() {
        service.pay(order, 40.0);
        assertThrows(InvalidOrderException.class, () -> service.pay(order, 40.0));
    }

    @Test
    void cancelledOrderCannotBePaid() {
        order.setStatus(OrderStatus.CANCELLED);
        assertThrows(InvalidOrderException.class, () -> service.pay(order, 40.0));
        assertEquals(PaymentStatus.UNPAID, order.getPaymentStatus());
    }

    @Test
    void nullOrderIsRejected() {
        assertThrows(InvalidOrderException.class, () -> service.pay(null, 40.0));
    }

    // ---------- default (cash) constructors ----------

    @Test
    void defaultServicePaysWithCash() {
        PaymentService cashService = new PaymentService();
        assertEquals(PaymentStatus.PAID, cashService.pay(order, 40.0));
    }

    @Test
    void cashServiceWithNotificationsNotifiesCustomer() {
        PaymentService cashService = new PaymentService(notificationService);
        cashService.pay(order, 40.0);
        verify(notificationService).send("Payment received for order ORD-1");
    }

    @Test
    void cashServiceRejectsNaNAmount() {
        PaymentService cashService = new PaymentService();
        assertEquals(PaymentStatus.FAILED, cashService.pay(order, Double.NaN));
    }

    // ---------- CashPaymentProcessor ----------

    @Test
    void cashProcessorAcceptsPositiveAmount() {
        assertEquals(true, new CashPaymentProcessor().process(15.5));
    }

    @Test
    void cashProcessorRejectsZeroNegativeAndNonFiniteAmounts() {
        CashPaymentProcessor cash = new CashPaymentProcessor();
        assertEquals(false, cash.process(0));
        assertEquals(false, cash.process(-5));
        assertEquals(false, cash.process(Double.NaN));
        assertEquals(false, cash.process(Double.POSITIVE_INFINITY));
    }
}