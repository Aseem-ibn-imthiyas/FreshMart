package freshmart.pattern.state;

import freshmart.enums.OrderStatus;

/** State interface defining permitted order lifecycle transitions. */
public interface OrderState {
    OrderStatus getStatus();
    OrderState transitionTo(OrderStatus target);
}
