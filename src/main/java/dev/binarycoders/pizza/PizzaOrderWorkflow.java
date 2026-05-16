package dev.binarycoders.pizza;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * The workflow interface defines the durable process contract.
 * <p>
 * A workflow in Temporal is a long-lived, stateful entity — not a function
 * that runs and disappears. The runtime records every decision it makes into
 * a history log. If the process crashes and restarts, the runtime replays
 * that history to reconstruct execution state exactly where it stopped.
 * <p>
 * Workflow implementations MUST be deterministic:
 *   - no random values
 *   - no System.currentTimeMillis()
 *   - no direct Thread.sleep()
 *   - no direct I/O or external calls  ← those belong in Activities
 *
 * Use Workflow.sleep() instead of Thread.sleep() — Temporal persists the
 * timer so it survives crashes, deployments, and machine restarts.
 */
@WorkflowInterface
public interface PizzaOrderWorkflow {

    @WorkflowMethod
    void orderPizza(String pizzaType);
}
