# TaskFlow

TaskFlow is a cross-platform task management application built with Java 25 and SQLite, featuring an embedded REST API for external tool synchronization. It helps employees organize, prioritize, and track their daily work with strict multi-user isolation, local data persistence, and instant filtering even at scale.

---

## Key Features

### Authentication & User Management
* **Multi-User Isolation:** Employees log in with a username and password and can only view and manage their own tasks.
* **Administrator Console:** A dedicated `admin` account manages user creation (enforcing case-insensitive unique usernames) and password resets without access to personal task lists.

### Task Lifecycle & Organization
* **Full CRUD Operations:** Create, edit, and delete tasks with a **Title** (required, max 200 chars), **Description** (optional, max 1,024 chars), **Priority** (`HIGH`, `MEDIUM`, `LOW`), and **Due Date** (optional, cannot be set in the past).
* **Status Workflow & Audit Trail:** Transition tasks between `OPEN`, `IN_PROGRESS`, and `DONE`. Every status change is logged chronologically with an exact timestamp in the task's detail view.
* **Safe Deletion (Soft Delete):** Deleting a task requires confirmation and flags the record as deleted in the database—hiding it from all UI views, searches, and statistics while preserving data integrity.
* **Smart Sorting & Startup Highlights:** Tasks are automatically sorted by priority (descending) and due date (ascending, with undated tasks last). On startup, overdue and due-today tasks are highlighted in a dedicated due-date view.

### Search, Filtering & Analytics
* **Instant Filtering:** Filter tasks by status, priority, or due timeframe (*Overdue*, *Today*, *This Week*).
* **Case-Insensitive Search:** Search across both task titles and descriptions.
* **Statistics Overview:** View real-time counts per status alongside the total number of overdue tasks.

### Data Persistence, Backup & REST API
* **Crash-Safe SQLite Storage:** Every change is persisted immediately using atomic transactions so abrupt shutdowns never corrupt data or lose saved work.
* **JSON Export:** Export all personal tasks—including full attributes and status history—to a timestamped local backup file (`taskflow-backup-YYYY-MM-DD_HH-mm.json`).
* **Embedded REST API:** Synchronize tasks programmatically via HTTP endpoints protected by authentication and optimistic concurrency control (timestamp-based conflict detection).

---

## System Requirements & Performance

* **Runtime:** Java 25
* **Supported Operating Systems:** Windows, Linux, and macOS
* **Database:** Embedded SQLite (zero external setup required)
* **Performance Benchmarks:**
  * Application startup and UI readiness in **≤ 2 seconds** with 100,000 tasks.
  * Filter and search query execution in **≤ 100 ms** on 100,000 records.

---

## Getting Started

1. **Verify Java Installation**

   Ensure Java 25 is installed on your system:

   ```bash
   java -version
   ```

2. **Build & Run**

   ```bash
   ./mvnw package
   java -cp target/classes at.fhj.taskflow.Main
   ```

## Development

Requires JDK 25. No Maven installation needed, use the wrapper:

```bash
./mvnw verify            # build, test, format check, coverage check (≥ 80 %)
./mvnw spotless:apply    # format code
```

Coverage report: `target/site/jacoco/index.html`
