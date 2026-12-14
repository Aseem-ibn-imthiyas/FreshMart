package freshmart.pattern.builder;

import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.model.Customer;
import freshmart.model.Delivery;
import freshmart.model.Order;
import freshmart.model.OrderItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Builder for constructing a validated delivery order step by step. */
public final class OrderBuilder {
    private final String orderId;
    private Customer customer;
    private Delivery delivery;
    private LocalDate deliveryDate;
    private DeliveryTimeSlot timeSlot;
    private String deliveryAddress;
    private OrderStatus initialStatus = OrderStatus.PLACED;
    private final List<OrderItem> items = new ArrayList<>();

    public OrderBuilder(String orderId) {
        if (orderId == null || orderId.isBlank()) throw new IllegalArgumentException("Order ID is required.");
        this.orderId = orderId.trim();
    }

    public OrderBuilder customer(Customer customer) {
        this.customer = Objects.requireNonNull(customer, "Customer is required.");
        return this;
    }

    /** Supplies delivery date, selected time slot and address independently. */
    public OrderBuilder deliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = Objects.requireNonNull(deliveryDate, "Delivery date is required.");
        this.delivery = null;
        return this;
    }

    public OrderBuilder deliveryTimeSlot(DeliveryTimeSlot timeSlot) {
        this.timeSlot = Objects.requireNonNull(timeSlot, "Delivery time slot is required.");
        this.delivery = null;
        return this;
    }

    public OrderBuilder deliveryAddress(String address) {
        if (address == null || address.isBlank()) throw new IllegalArgumentException("Delivery address is required.");
        this.deliveryAddress = address.trim();
        this.delivery = null;
        return this;
    }

    /** Supports supplying an already validated Delivery value object. */
    public OrderBuilder delivery(Delivery delivery) {
        this.delivery = Objects.requireNonNull(delivery, "Delivery information is required.");
        this.deliveryDate = delivery.getDeliveryDate();
        this.timeSlot = delivery.getTimeSlot();
        this.deliveryAddress = delivery.getDeliveryAddress();
        return this;
    }

    public OrderBuilder initialStatus(OrderStatus status) {
        this.initialStatus = Objects.requireNonNull(status, "Initial status is required.");
        return this;
    }

    public OrderBuilder addItem(OrderItem item) {
        Objects.requireNonNull(item, "Order item is required.");
        if (items.stream().anyMatch(existing -> existing.getProductId().equalsIgnoreCase(item.getProductId()))) {
            throw new IllegalArgumentException("Product already exists in this order.");
        }
        items.add(item);
        return this;
    }

    public Order build() {
        if (customer == null) throw new IllegalStateException("Customer must be supplied before building an order.");
        if (delivery == null) {
            if (deliveryDate == null || timeSlot == null || deliveryAddress == null || deliveryAddress.isBlank()) {
                throw new IllegalStateException("Delivery date, time slot and address must all be supplied.");
            }
            delivery = new Delivery(deliveryDate, timeSlot, deliveryAddress);
        }
        if (items.isEmpty()) throw new IllegalStateException("An order must contain at least one product.");
        if (initialStatus != OrderStatus.PLACED) {
            throw new IllegalStateException("A newly created order must start with PLACED status.");
        }
        Order order = new Order(orderId, customer, delivery, LocalDateTime.now(), initialStatus);
        for (OrderItem item : items) order.addItem(item);
        order.validateForSaving();
        return order;
    }
}
