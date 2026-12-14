# FreshMart Design Pattern Implementation

This document records how the five mandatory CI6115 design patterns are implemented in the application source code.

## 1. Builder Pattern

**Classes:** `freshmart.pattern.builder.OrderBuilder`, `freshmart.model.Order`, `freshmart.model.OrderItem`, `freshmart.model.Delivery`.

`OrderService.placeOrder()` validates the customer, selected products, quantities, stock availability and category minimums. It then uses `OrderBuilder` to supply the customer, delivery date, delivery time slot, delivery address, initial `PLACED` status and order items in separate steps. `build()` rejects incomplete orders and orders without products before returning the completed `Order`.

## 2. Observer Pattern

**Classes:** `freshmart.pattern.observer.OrderObserver`, `freshmart.pattern.observer.CustomerNotificationObserver`, `freshmart.model.Order`.

`Order` maintains registered observers. The observer is notified when a new order is placed and whenever `updateStatus()` successfully changes its status. `CustomerNotificationObserver` provides the customer notification through the CLI notification channel. `OrderService` registers the observer for newly created orders and for orders loaded from the repository before a status change.

## 3. Strategy Pattern

**Classes:** `freshmart.pattern.strategy.PricingStrategy`, `freshmart.pattern.strategy.CategoryPricingStrategy`, `freshmart.pattern.strategy.PricingStrategyFactory`.

Each category has an interchangeable `PricingStrategy` that supplies its delivery fee, minimum order value, discount rate and tax rate. The factory registers the default strategies from the current category configuration and supports replacing a category strategy through `register()`. Both `OrderService` and `BillingService` use the factory rather than embedding category-specific rate decisions in billing calculations. `BillingService` and `OrderService` accept an injected factory.

## 4. State Pattern

**Classes:** `freshmart.pattern.state.OrderState`, `freshmart.pattern.state.OrderStates` and its concrete nested states `PlacedState`, `ConfirmedState`, `PreparingState`, `OutForDeliveryState`, `DeliveredState`, `CancelledState`; context: `freshmart.model.Order`.

`Order` delegates lifecycle changes to its current `OrderState`. Each concrete state defines permitted next statuses. The lifecycle is `PLACED -> CONFIRMED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED`; cancellation is allowed from `PLACED`, `CONFIRMED` or `PREPARING`, but not after dispatch or completion. Existing `OrderStatus` values remain the persisted representation for CSV compatibility.

## 5. Decorator Pattern

**Classes:** `freshmart.pattern.decorator.BillComponent`, `ProductTotal`, `BillDecorator`, `DiscountDecorator`, `DeliveryFeeDecorator`, `TaxDecorator`.

`BillingService` calculates the category-specific discount, one highest applicable delivery fee and category taxes using the pricing strategies. It then composes the bill decorators in the required order: product total, discount, delivery fee and tax. Each decorator wraps the previous component and adds its own bill layer to the final amount.

## Verification

`freshmart.DesignPatternTest` contains manually authored checks for all five patterns. The existing test classes should also be executed after changes to confirm the original application behaviour remains intact.

From the project root in Windows Command Prompt:

```bat
if not exist out mkdir out
(for /r src %f in (*.java) do @echo %f) > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out freshmart.DesignPatternTest
```

Run the existing test classes using the same command pattern, for example:

```bat
java -cp out freshmart.OrderServiceTest
java -cp out freshmart.BillingServiceTest
```
