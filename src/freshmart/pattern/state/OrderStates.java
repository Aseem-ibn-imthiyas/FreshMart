package freshmart.pattern.state;

import freshmart.enums.OrderStatus;

/** Concrete State implementations for the FreshMart order lifecycle. */
public final class OrderStates {
    private OrderStates() { }

    public static OrderState from(OrderStatus status) {
        return switch (status) {
            case PLACED -> new PlacedState();
            case CONFIRMED -> new ConfirmedState();
            case PREPARING -> new PreparingState();
            case OUT_FOR_DELIVERY -> new OutForDeliveryState();
            case DELIVERED -> new DeliveredState();
            case CANCELLED -> new CancelledState();
        };
    }

    private abstract static class BaseState implements OrderState {
        private final OrderStatus status;
        BaseState(OrderStatus status) { this.status = status; }
        @Override public OrderStatus getStatus() { return status; }
        @Override public OrderState transitionTo(OrderStatus target) {
            if (target == null) throw new IllegalArgumentException("New order status is required.");
            if (target == status) return this;
            if (!isAllowed(target)) {
                throw new IllegalStateException("Invalid order status transition: " + status + " -> " + target);
            }
            return from(target);
        }
        protected abstract boolean isAllowed(OrderStatus target);
    }

    public static final class PlacedState extends BaseState {
        public PlacedState() { super(OrderStatus.PLACED); }
        @Override protected boolean isAllowed(OrderStatus target) { return target == OrderStatus.CONFIRMED || target == OrderStatus.CANCELLED; }
    }
    public static final class ConfirmedState extends BaseState {
        public ConfirmedState() { super(OrderStatus.CONFIRMED); }
        @Override protected boolean isAllowed(OrderStatus target) { return target == OrderStatus.PREPARING || target == OrderStatus.CANCELLED; }
    }
    public static final class PreparingState extends BaseState {
        public PreparingState() { super(OrderStatus.PREPARING); }
        @Override protected boolean isAllowed(OrderStatus target) { return target == OrderStatus.OUT_FOR_DELIVERY || target == OrderStatus.CANCELLED; }
    }
    public static final class OutForDeliveryState extends BaseState {
        public OutForDeliveryState() { super(OrderStatus.OUT_FOR_DELIVERY); }
        @Override protected boolean isAllowed(OrderStatus target) { return target == OrderStatus.DELIVERED; }
    }
    public static final class DeliveredState extends BaseState {
        public DeliveredState() { super(OrderStatus.DELIVERED); }
        @Override protected boolean isAllowed(OrderStatus target) { return false; }
    }
    public static final class CancelledState extends BaseState {
        public CancelledState() { super(OrderStatus.CANCELLED); }
        @Override protected boolean isAllowed(OrderStatus target) { return false; }
    }
}
