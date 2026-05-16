# Pizza Durable Execution — Temporal Java Example

A Java implementation of the pizza order scenario from the article:
**[Durable Execution: The Runtime for Distributed Systems](https://binarycoders.wordpress.com/2026/05/15/durable-execution-the-runtime-for-distributed-systems/)**

Built with **[Temporal](https://temporal.io)** — the most widely adopted durable execution platform for Java.

---

## What this demonstrates

| Article concept | Code location |
|---|---|
| Workflow as a durable stateful entity | `PizzaOrderWorkflowImpl` |
| Activities = side-effecting steps | `PizzaActivities` + `PizzaActivitiesImpl` |
| Workflow/activity separation | Interfaces vs Impl |
| Durable timer (time as a first-class construct) | `Workflow.sleep(Duration.ofSeconds(5))` |
| Replay-safe logging | `Workflow.getLogger(...)` |
| Worker polling model | `PizzaWorker` |
| Decoupled workflow starter | `PizzaOrderStarter` |

---

## Project structure

```
pizza-durable-execution/
├── pom.xml
└── src/main/java/dev/binarycoders/pizza/
    ├── PizzaActivities.java          ← Activity interface (side-effect contracts)
    ├── PizzaActivitiesImpl.java      ← Concrete activity work (I/O, DB, HTTP...)
    ├── PizzaOrderWorkflow.java       ← Workflow interface
    ├── PizzaOrderWorkflowImpl.java   ← Durable orchestration logic (no side effects)
    ├── PizzaWorker.java              ← Worker process (registers + polls)
    └── PizzaOrderStarter.java        ← Client: starts a workflow run
```

---

## How to run

### Prerequisites

- Java 25+
- Maven 3.8+
- Docker (or Temporal CLI) for the local server

### 1. Start Temporal server locally

**Option A — Temporal CLI**
```bash
# Install: https://docs.temporal.io/cli
temporal server start-dev
```

**Option B — Docker Compose (recommended)**
```bash
git clone https://github.com/temporalio/samples-server.git
cd samples-server/compose
docker compose up
```

The server starts on `localhost:7233`. The Web UI is at `http://localhost:8080`.

### 2. Build the project

```bash
mvn clean package -q
```

### 3. Start the Worker (keep this terminal open)

```bash
mvn exec:java -Dexec.mainClass="dev.binarycoders.pizza.PizzaWorker"
```

### 4. Start a workflow run (new terminal)

```bash
mvn exec:java -Dexec.mainClass="dev.binarycoders.pizza.PizzaOrderStarter"
```

---

## Expected output

**Worker terminal:**
```
[WORKFLOW] Starting pizza order for: margherita
[ACTIVITY] Taking order for pizza: margherita
[ACTIVITY] Order created → ORDER-MARGHERITA
[WORKFLOW] Order accepted → ORDER-MARGHERITA
[ACTIVITY] Kitchen preparing pizza for order: ORDER-MARGHERITA
[ACTIVITY] Pizza ready → PIZZA-ORDER-MARGHERITA
[WORKFLOW] Pizza prepared → PIZZA-ORDER-MARGHERITA
[WORKFLOW] Waiting 5 seconds for delivery window (durable timer)...
    ... 5 second pause (durable — survives any crash here) ...
[ACTIVITY] Dispatching delivery for: PIZZA-ORDER-MARGHERITA
[ACTIVITY] Delivery confirmed → DELIVERED-PIZZA-ORDER-MARGHERITA
[WORKFLOW] Pizza delivered → DELIVERED-PIZZA-ORDER-MARGHERITA
[ACTIVITY] Sending receipt for delivery: DELIVERED-PIZZA-ORDER-MARGHERITA
[ACTIVITY] Receipt sent. Workflow complete.
[WORKFLOW] Workflow complete for order: ORDER-MARGHERITA
```

**Starter terminal:**
```
Starting pizza order workflow...
Workflow finished. Pizza delivered!
```

---

## Try the crash scenario (the fun part)

The article's key claim: *if a process crashes mid-workflow, the runtime resumes from history without losing state.*

1. Start the worker and starter as above.
2. **During the 5-second sleep**, kill the worker (`Ctrl+C`).
3. Restart the worker immediately.
4. Watch it resume exactly where it left off — after the timer — without re-running completed activities.

This is durable execution in action.

---

## What the article calls out — mapped to code

> *"retries are not logic — they are replay"*

→ `ActivityOptions` configures automatic retries. `PizzaActivitiesImpl` needs no retry code.

> *"state is not stored — it is reconstructed"*

→ `PizzaOrderWorkflowImpl` holds no persistent fields. State is reconstructed by replaying history on each resume.

> *"time is not external — it is persisted"*

→ `Workflow.sleep(Duration.ofSeconds(5))` records a durable timer on Temporal's server. No cron, no `Thread.sleep`, no scheduler.

> *"workflows are not running — they are waiting, resuming, continuing"*

→ Each `activities.*()` call is a suspension point. The workflow thread is not "running" between activity completions.

---

## Web UI

Open `http://localhost:8080` while the workflow runs. You can inspect the live execution history — exactly the history log described in the article.
