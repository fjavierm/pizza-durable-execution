package dev.binarycoders.pizza;

import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;

/**
 * The durable workflow implementation — pure orchestration, zero side effects.
 * <p>
 * This class embodies the article's core concept:
 * <p>
 *   "A workflow is not something that is 'run'; it is something that exists
 *    over time. It has a history, a state, and a deterministic progression
 *    that can be paused, resumed, replayed, or migrated."
 * <p>
 * ─────────────────────────────────────────────────────────────────────────
 * HOW TEMPORAL EXECUTES THIS
 * ─────────────────────────────────────────────────────────────────────────
 * <p>
 *  1. The workflow thread starts and calls executeActivity(takeOrder).
 *     Temporal records "TakeOrder scheduled" in the history and SUSPENDS
 *     the workflow thread. The process may crash here — nothing is lost.
 * <p>
 *  2. A worker picks up the activity task, runs PizzaActivitiesImpl.takeOrder(),
 *     and reports the result. Temporal appends "TakeOrder completed → ORDER-..."
 *     to the history.
 * <p>
 *  3. The workflow thread RESUMES (or is replayed from scratch on a new
 *     machine). During replay, calls whose results are already in history
 *     are NOT re-executed — the recorded result is returned instantly.
 *     This is why the code must be deterministic.
 * <p>
 *  4. Workflow.sleep(5s) schedules a durable timer in Temporal's server.
 *     The workflow suspends completely. No thread is held. The process
 *     can be restarted N times during those 5 seconds — the timer survives.
 * <p>
 *  5. After the timer fires, the workflow resumes and continues with
 *     deliverPizza and sendReceipt.
 * <p>
 * The article's key insight: "retries are not logic — they are replay;
 * state is not stored — it is reconstructed; time is not external — it is
 * persisted; workflows are not running — they are waiting, resuming,
 * continuing."
 */
public class PizzaOrderWorkflowImpl implements PizzaOrderWorkflow {

    // Use Workflow.getLogger so log calls are suppressed during replay
    // (they would otherwise flood logs with duplicate entries).
    private static final Logger log = Workflow.getLogger(PizzaOrderWorkflowImpl.class);

    /**
     * Activity stub: a proxy that, when called, schedules an activity task
     * in Temporal rather than calling the method directly.
     * <p>
     * ActivityOptions configure retry behaviour, timeouts, and the task queue
     * the activity worker is listening on.
     */
    private final PizzaActivities activities = Workflow.newActivityStub(
            PizzaActivities.class,
            ActivityOptions.newBuilder()
                    // Maximum time a single activity attempt may take.
                    .setStartToCloseTimeout(Duration.ofSeconds(30))
                    // Temporal will automatically retry failed activities
                    // (network errors, transient failures) before giving up.
                    // Default retry policy: unlimited retries with back-off.
                    .build()
    );

    /**
     * The workflow method is the durable execution entry point.
     * <p>
     * It reads like a simple sequential program, but under the hood each
     * activity call is a suspension point, and Workflow.sleep() persists
     * time itself as a durable construct — exactly as the article describes.
     */
    @Override
    public void orderPizza(String pizzaType) {

        log.info("[WORKFLOW] Starting pizza order for: {}", pizzaType);

        // ── Step 1: Take the order ───────────────────────────────────────
        // Suspends here; safe to crash. Result replayed from history on resume.
        String orderId = activities.takeOrder(pizzaType);
        log.info("[WORKFLOW] Order accepted → {}", orderId);

        // ── Step 2: Prepare the pizza ────────────────────────────────────
        // Another suspension point. Workers can be on different machines.
        String pizzaId = activities.preparePizza(orderId);
        log.info("[WORKFLOW] Pizza prepared → {}", pizzaId);

        // ── Step 3: Durable wait ─────────────────────────────────────────
        // The article: "Even waiting for days becomes structurally simple,
        // because the workflow state is persisted independently of process
        // memory." In production this could be Duration.ofDays(1) and the
        // workflow would simply sleep until the timer fires — surviving any
        // number of restarts in between.
        log.info("[WORKFLOW] Waiting 5 seconds for delivery window (durable timer)...");
        Workflow.sleep(Duration.ofSeconds(5));

        // ── Step 4: Deliver the pizza ────────────────────────────────────
        String deliveryId = activities.deliverPizza(pizzaId);
        log.info("[WORKFLOW] Pizza delivered → {}", deliveryId);

        // ── Step 5: Send receipt ─────────────────────────────────────────
        activities.sendReceipt(deliveryId);
        log.info("[WORKFLOW] Workflow complete for order: {}", orderId);
    }
}
