package dev.binarycoders.pizza;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;

/**
 * The Worker process.
 * <p>
 * In Temporal's architecture there are two kinds of processes:
 * <p>
 *   Starter  → creates workflow instances (PizzaOrderStarter)
 *   Worker   → executes workflow and activity tasks polled from Temporal server
 * <p>
 * A worker registers which workflow types and activity implementations it can
 * handle. Temporal's server dispatches tasks to available workers. Multiple
 * worker processes can run in parallel — Temporal load-balances across them.
 * <p>
 * This is what enables the article's key property: if a worker crashes mid-
 * activity, another worker picks up the retry. If a worker crashes mid-replay,
 * another worker reconstructs the state from history and continues seamlessly.
 * <p>
 * ─────────────────────────────────────────────────────────────────────────
 * To run this example:
 * <p>
 *  1. Start Temporal server locally using the Temporal CLI:
 *       temporal server start-dev
 * <p>
 *  2. Run PizzaWorker (keep it running)
 *  3. Run PizzaOrderStarter (in a separate terminal / run config)
 * ─────────────────────────────────────────────────────────────────────────
 */
public class PizzaWorker {

    // The task queue name is the rendezvous point between starters and workers.
    // Starters dispatch work to this queue; workers poll from it.
    static final String TASK_QUEUE = "pizza-order-queue";

    public static void main(String[] args) {

        // Connect to the local Temporal server (default: localhost:7233)
        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);
        WorkerFactory factory = WorkerFactory.newInstance(client);

        // Create a worker bound to the task queue
        Worker worker = factory.newWorker(TASK_QUEUE);

        // Register the workflow implementation
        // Temporal instantiates a new PizzaOrderWorkflowImpl per workflow run
        worker.registerWorkflowImplementationTypes(PizzaOrderWorkflowImpl.class);

        // Register the activity implementation (shared singleton is fine)
        worker.registerActivitiesImplementations(new PizzaActivitiesImpl());

        System.out.println("=================================================");
        System.out.println(" Pizza Worker started. Polling: " + TASK_QUEUE);
        System.out.println(" Now run PizzaOrderStarter to place an order.");
        System.out.println("=================================================");

        // Start polling — blocks until the process is stopped
        factory.start();
    }
}
