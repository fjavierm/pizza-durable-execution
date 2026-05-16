package dev.binarycoders.pizza;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete implementation of the activities.
 * <p>
 * This is where real I/O lives: database writes, HTTP calls, messaging.
 * In this example we simulate them with logs and simple string transforms
 * so the focus stays on the durable execution mechanics.
 * <p>
 * Important: activity implementations may be retried by the runtime on
 * failure, so they should be idempotent where possible.
 */
public class PizzaActivitiesImpl implements PizzaActivities {

    private static final Logger log = LoggerFactory.getLogger(PizzaActivitiesImpl.class);

    @Override
    public String takeOrder(String pizzaType) {
        log.info("[ACTIVITY] Taking order for pizza: {}", pizzaType);
        // Simulate: write order to DB, call order service ...
        String orderId = "ORDER-" + pizzaType.toUpperCase();
        log.info("[ACTIVITY] Order created → {}", orderId);
        return orderId;
    }

    @Override
    public String preparePizza(String orderId) {
        log.info("[ACTIVITY] Kitchen preparing pizza for order: {}", orderId);
        // Simulate: signal kitchen system, wait for kitchen confirmation ...
        String pizzaId = "PIZZA-" + orderId;
        log.info("[ACTIVITY] Pizza ready → {}", pizzaId);
        return pizzaId;
    }

    @Override
    public String deliverPizza(String pizzaId) {
        log.info("[ACTIVITY] Dispatching delivery for: {}", pizzaId);
        // Simulate: call delivery service, update GPS tracking ...
        String deliveryId = "DELIVERED-" + pizzaId;
        log.info("[ACTIVITY] Delivery confirmed → {}", deliveryId);
        return deliveryId;
    }

    @Override
    public void sendReceipt(String deliveryId) {
        log.info("[ACTIVITY] Sending receipt for delivery: {}", deliveryId);
        // Simulate: send email, push notification, billing event ...
        log.info("[ACTIVITY] Receipt sent. Workflow complete.");
    }
}
