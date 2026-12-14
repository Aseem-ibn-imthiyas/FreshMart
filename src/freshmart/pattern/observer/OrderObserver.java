package freshmart.pattern.observer;

import freshmart.enums.OrderStatus;
import freshmart.model.Order;

/** Observer notified whenever an order changes lifecycle status. */
@FunctionalInterface
public interface OrderObserver {
    void onStatusChanged(Order order, OrderStatus previousStatus, OrderStatus newStatus);
}
