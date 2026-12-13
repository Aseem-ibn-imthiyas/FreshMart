package freshmart.model;

import freshmart.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {

    private final String orderId;
    private final Customer customer;
    private final LocalDateTime orderDate;
    private final List<OrderItem> orderItems;
    private final Delivery delivery;

    private OrderStatus status;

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

        this.status = Objects.requireNonNull(
                status, "Order status is required.");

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
        return status;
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

        Objects.requireNonNull(
                newStatus, "New order status is required.");

        if (status == newStatus) {
            return;
        }

        if (status == OrderStatus.DELIVERED
                || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "A completed or cancelled order cannot be changed.");
        }

        if (newStatus == OrderStatus.CANCELLED
                && !status.canBeCancelled()) {
            throw new IllegalStateException(
                    "This order can no longer be cancelled.");
        }

        if (status == OrderStatus.OUT_FOR_DELIVERY
                && newStatus != OrderStatus.DELIVERED) {
            throw new IllegalStateException(
                    "An order out for delivery can only be marked as delivered.");
        }

        status = newStatus;
    }

    public boolean canBeCancelled() {
        return status.canBeCancelled();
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
