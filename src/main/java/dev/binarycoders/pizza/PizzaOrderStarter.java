package dev.binarycoders.pizza;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;

/**
 * Starts a new pizza order workflow instance.
 * <p>
 * The starter is the client side of Temporal. It creates a workflow execution
 * on the Temporal server and returns immediately — it does NOT wait for the
 * workflow to complete (fire-and-forget). The workflow then lives durably on
 * the server, independent of the starter process.
 * <p>
 * This separation is fundamental: the lifecycle of the workflow is owned by
 * the Temporal server, not by the process that triggered it.
 */
public class PizzaOrderStarter {

    static void main(String[] args) {

        // Connect to the local Temporal server
        WorkflowServiceStubs service = WorkflowServiceStubs.newLocalServiceStubs();
        WorkflowClient client = WorkflowClient.newInstance(service);

        // Configure the workflow execution
        WorkflowOptions options = WorkflowOptions.newBuilder()
                // Unique ID for this workflow run.
                // Temporal prevents duplicate runs with the same ID
                // (useful for idempotent order submission).
                .setWorkflowId("pizza-order-margherita-001")
                // Must match the task queue the worker is polling
                .setTaskQueue(PizzaWorker.TASK_QUEUE)
                .build();

        // Create a typed workflow stub (no network call yet)
        PizzaOrderWorkflow workflow = client.newWorkflowStub(PizzaOrderWorkflow.class, options);

        System.out.println("=================================================");
        System.out.println(" Starting pizza order workflow...");
        System.out.println("=================================================");

        // This call submits the workflow to Temporal and BLOCKS until it
        // completes. Use WorkflowClient.start(workflow::orderPizza, "margherita")
        // for a fully async fire-and-forget submission.
        workflow.orderPizza("margherita");

        System.out.println("=================================================");
        System.out.println(" Workflow finished. Pizza delivered!");
        System.out.println("=================================================");
    }
}
