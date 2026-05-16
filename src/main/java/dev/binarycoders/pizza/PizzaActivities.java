package dev.binarycoders.pizza;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activities are the side-effecting operations in Durable Execution.
 * <p>
 * The article's key distinction:
 *   - Workflow logic  → pure orchestration, deterministic, no side effects
 *   - Activities      → the actual work: DB writes, HTTP calls, external systems
 * <p>
 * The Temporal runtime records each activity call in the workflow history.
 * On replay, completed activities are NOT re-executed; their result is
 * read directly from history. This is what makes workflows safe to resume
 * after a crash: side effects are never duplicated.
 */
@ActivityInterface
public interface PizzaActivities {

    /**
     * Step 1 — Takes the pizza order and returns a unique order ID.
     * Real-world equivalent: write to DB, call an order service, etc.
     */
    @ActivityMethod
    String takeOrder(String pizzaType);

    /**
     * Step 2 — Prepares the pizza in the kitchen.
     * Returns a pizza ID once preparation is complete.
     */
    @ActivityMethod
    String preparePizza(String orderId);

    /**
     * Step 3 — Delivers the pizza to the customer.
     * Returns a delivery confirmation ID.
     */
    @ActivityMethod
    String deliverPizza(String pizzaId);

    /**
     * Step 4 — Sends the receipt to the customer.
     */
    @ActivityMethod
    void sendReceipt(String deliveryId);
}
