package freshmart.model;

import freshmart.enums.OrderStatus;
import freshmart.pattern.observer.OrderObserver;
import freshmart.pattern.state.OrderState;
import freshmart.pattern.state.OrderStates;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class Order {

    private final String orderId;
    private final Customer customer;
    private final LocalDateTime orderDate;
    private final List<OrderItem> orderItems;
    private final Delivery delivery;

    private OrderState state;
    private final List<OrderObserver> observers = new CopyOnWriteArrayList<>();

    /*** Constructor for creating a new order.*/
    public Order(
            String orderId,
            Customer customer,
            Delivery delivery) {

        this(
                orderId,
                customer,
                delivery,
                LocalDateTime.now(),
                OrderStatus.PLACED);
    }

    /*** Constructor for restoring an existing order. */
    public Order(
            String orderId,
            Customer customer,
            Delivery delivery,
            LocalDateTime orderDate,
            OrderStatus status) {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        this.orderId = orderId.trim();

        this.customer = Objects.requireNonNull(
                customer, "Customer is required.");

        this.delivery = Objects.requireNonNull(
                delivery, "Delivery information is required.");

        this.orderDate = Objects.requireNonNull(
                orderDate, "Order date is required.");

        this.state = OrderStates.from(Objects.requireNonNull(
                status, "Order status is required."));

        this.orderItems = new ArrayList<>();
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public List<OrderItem> getOrderItems() {
        return Collections.unmodifiableList(orderItems);
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public OrderStatus getStatus() {
        return state.getStatus();
    }

    /** Registers an observer interested in order lifecycle changes. */
    public void addObserver(OrderObserver observer) {
        Objects.requireNonNull(observer, "Order observer is required.");
        if (!observers.contains(observer)) observers.add(observer);
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    /** Notifies registered observers that a newly saved order has been placed. */
    public void notifyCurrentStatus() {
        for (OrderObserver observer : observers) {
            observer.onStatusChanged(this, null, state.getStatus());
        }
    }

    /**
     * Adds an item to a new or restored order.
     */
    public void addItem(OrderItem item) {

        Objects.requireNonNull(
                item, "Order item is required.");

        boolean alreadyExists = orderItems.stream()
                .anyMatch(existing -> existing.getProductId().equalsIgnoreCase(
                        item.getProductId()));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Product already exists in this order.");
        }

        orderItems.add(item);
    }

    /**
     * Removes an item using its product ID.
     */
    public boolean removeItem(String productId) {

        if (productId == null || productId.isBlank()) {
            return false;
        }

        return orderItems.removeIf(item -> item.getProductId().equalsIgnoreCase(productId.trim()));
    }

    /**
     * Calculates the total value of all products.
     */
    public BigDecimal calculateProductTotal() {

        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean hasItems() {
        return !orderItems.isEmpty();
    }

    /**
     * Updates order status while enforcing valid transitions.
     */
    public void updateStatus(OrderStatus newStatus) {
        Objects.requireNonNull(newStatus, "New order status is required.");
        OrderStatus previousStatus = state.getStatus();
        if (previousStatus == newStatus) return;
        state = state.transitionTo(newStatus);
        for (OrderObserver observer : observers) {
            observer.onStatusChanged(this, previousStatus, newStatus);
        }
    }

    public boolean canBeCancelled() {
        return state.getStatus().canBeCancelled();
    }

    /**
     * Checks whether the order is valid for persistence.
     */
    public void validateForSaving() {

        if (orderItems.isEmpty()) {
            throw new IllegalStateException(
                    "An order must contain at least one product.");
        }
    }
}
