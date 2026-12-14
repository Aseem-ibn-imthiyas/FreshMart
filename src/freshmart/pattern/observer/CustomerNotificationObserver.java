package freshmart.pattern.observer;

import freshmart.enums.OrderStatus;
import freshmart.model.Order;

/** Sends a customer-facing notification through the application's console channel. */
public class CustomerNotificationObserver implements OrderObserver {
    @Override
    public void onStatusChanged(Order order, OrderStatus previousStatus, OrderStatus newStatus) {
        if (previousStatus == null) {
            System.out.println("\n[Customer Notification] Dear " + order.getCustomer().getFullName()
                    + ", your FreshMart order " + order.getOrderId()
                    + " has been placed. Current status: " + newStatus + ".");
        } else {
            System.out.println("\n[Customer Notification] Dear " + order.getCustomer().getFullName()
                    + ", your FreshMart order " + order.getOrderId()
                    + " changed from " + previousStatus + " to " + newStatus + ".");
        }
    }
}
