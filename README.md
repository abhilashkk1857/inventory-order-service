# Inventory & Order Management System
**Concurrency-Safe Backend System (Java / Spring Boot / PostgreSQL)**

---

## Overview

This project is a **backend-focused Inventory & Order Management System** designed to solve real-world **concurrency and data consistency problems** commonly seen in commerce systems.

Instead of focusing on UI or feature breadth, this system focuses on **correctness under concurrency** — ensuring that inventory is never oversold, stock never leaks, and order state transitions remain consistent even when multiple operations happen simultaneously.

The system is implemented using **Java, Spring Boot, JPA, PostgreSQL**, and is validated using **real concurrent integration tests with Testcontainers**.

---

## Problem Statement (Real-World Motivation)

This system addresses two common real-world problems:

### 1. Phantom Stock Problem
- Inventory is shared between **online orders** and **offline sales**
- Without proper synchronization, the same item can be sold twice
- Result: order cancellations, customer dissatisfaction

### 2. Flash Sale / High-Concurrency Problem
- Many users try to buy the same limited-stock product at the same time
- Without proper locking, inventory can:
    - go negative
    - leak stock
    - end in an inconsistent state

**Goal:**  
Guarantee that **inventory and order state remain correct under all concurrency scenarios**.

---

## Core Guarantees (System Invariants)

This system guarantees:

- Inventory stock **never becomes negative**
- Inventory stock is **never restored more than once**
- Only one order can reserve a single stock unit
- Order state transitions are **atomic and mutually exclusive**
- Scheduler-based expiration does not conflict with user actions

These guarantees are enforced at:
- **Application layer** (transactions & locking)
- **Database layer** (constraints)

---

## Technology Stack

- **Java 17**
- **Spring Boot 3**
- **Spring Data JPA (Hibernate)**
- **PostgreSQL**
- **Flyway** (schema migrations)
- **JUnit 5**
- **Testcontainers** (real database integration tests)

---

## Domain Model

- **Product**
- **Inventory** (1:1 with Product)
- **Order**

Key design decisions:
- **Inventory is the concurrency boundary**
- **Order is the lifecycle boundary**

---

## Order Lifecycle

CREATED → CONFIRMED \
CREATED → CANCELLED


Rules:
- Only `CREATED` orders can be cancelled or confirmed
- State transitions are guarded by **row-level locks**
- Each transition is **idempotent under concurrency**

---

## Concurrency Strategy

### Why Pessimistic Locking?

The system uses **pessimistic row-level locking** (`SELECT … FOR UPDATE`) for critical operations.

**Reasoning:**
- High contention scenarios (e.g., flash sales)
- Deterministic correctness preferred over retries
- Avoids client-side retry logic required by optimistic locking

Used in:
- Inventory reservation
- Order cancellation
- Order confirmation

---

## Database-Level Safety

Inventory is additionally protected at the database level:

```sql
CHECK (stock_available >= 0)
```

This ensures that even if application logic regresses, the database will **not allow invalid state** to be persisted.

---

## Scheduler-Based Order Expiry

A background scheduler periodically cancels expired orders.

### Design Choices

- Each expired order is cancelled in its **own transaction**
- Prevents long-running transactions
- Prevents cascading rollbacks
- Safe against concurrent user cancellation or confirmation

This design ensures that scheduler execution does not interfere with user-driven operations and remains idempotent under concurrency.

---

## Testing Strategy (Key Highlight)

This project emphasizes **proving correctness through concurrency tests**, not assumptions.

### Concurrency Tests Implemented

#### 1. Concurrent Order Creation
- 20 threads attempt to order the same product
- Only **1** succeeds
- Inventory ends at **0**

#### 2. Concurrent Order Cancellation
- Multiple threads cancel the same order
- Inventory is restored **exactly once**

#### 3. Scheduler vs User Cancellation
- Scheduler cancels expired order
- User cancels at the same time
- Inventory remains consistent

#### 4. Scheduler vs User Confirmation
- Scheduler cancels expired order
- User confirms at the same time

Final state is consistent:
- If **CONFIRMED** → stock remains reserved
- If **CANCELLED** → stock is restored

### Test Characteristics

All tests use:
- `ExecutorService`
- `CountDownLatch`
- **Real PostgreSQL via Testcontainers**

No mocks.  
No sleeps.  
Real concurrency.

---

## Offline Sales & System Boundaries

This system guarantees strong consistency **only when all inventory mutations go through the backend**.

### Offline Seller Scenario

If an offline seller (physical store) sells a product **without recording it in the system**, no backend architecture can guarantee correctness. This is not a software bug, but a **system boundary limitation** — the backend cannot reason about actions that occur outside of it.

### Design Principle: Single Source of Truth

To preserve correctness, the inventory system must be the **single source of truth**.

Offline sales should be recorded via a POS or internal API that performs the same atomic, transactional stock reduction as online orders.

Conceptually, an offline sale would be handled as:

**POST /inventory/sell-offline**


This operation would:
- Acquire a pessimistic lock on inventory
- Reduce stock atomically
- Ensure consistency with online orders

### Eventual Consistency (Alternative)

If offline sales cannot synchronously reach the backend (e.g., network outages or legacy systems), the system must switch to an **eventual consistency** model:

- Offline sales are recorded locally
- Periodic reconciliation detects discrepancies
- Excess online orders may be cancelled as compensation

### Key Takeaway

Concurrency guarantees hold **within the system boundary**.

Actions outside that boundary must either:
- be forced through the system, or
- be reconciled later with controlled compensation.

---

## Trade-Offs & Limitations

- Pessimistic locking reduces throughput under extreme load
- System favors **correctness and consistency over raw performance**
- Designed as a **single-service backend**, not microservices (by design)

These trade-offs are intentional and documented.

---

## How to Run

### Prerequisites
- Docker
- Java 17+

### Run Tests
```bash
./mvnw test
```

[//]: # (about author)

### Author
**Abhilash K K**

* LinkedIn: [Abhilash K K ](https://linkedin.com/in/abhilash-k-k-22a880258)
* GitHub: [abhilashkk1857](https://github.com/abhilashkk1857)
