# CSA0902-CHARAN_TEJA_ASSIGNMENT3
# CSA09 - Java Programming Assignment 3 (CO3)
## Exception Handling and Multithreading

**Course Code:** CSA09 / Java Programming  
**Course Outcome Coverage:** CO3 (Sessions 27–38)  
- **Exception Handling:** Exception hierarchy, checked/unchecked exceptions, `try-catch-finally`, `throw`/`throws`, user-defined exceptions, exception chaining and propagation, `try-with-resources`, debugging and suppressed exceptions.  
- **Multithreading:** Thread life cycle, `Thread` vs `Runnable`, thread methods (`start`, `sleep`, `join`, `isAlive`, `setPriority`, `setDaemon`), synchronization, race conditions, deadlock and prevention, inter-thread communication (`wait`, `notify`, `notifyAll`), `ExecutorService`, `Callable`, `Future`, and concurrent collections.

---

### Pair-Work Student Details
- **Student A:** Charan Teja | **GitHub:** charan-167
- **Student B:** [Partner Name] | **Register Number:** [Partner Register Number]
- **Java Version:** OpenJDK 17.0.21 LTS / HotSpot 64-Bit Server VM
- **GitHub Repository:** `https://github.com/charan-167/CSA0902-CHARAN_TEJA_ASSIGNMENT3.git`

---

## Repository Structure

```text
JAVA ASSIGNMENT 3/
├── Q1_AtmSimulation/
│   ├── InsufficientFundsException.java        # Checked user-defined exception
│   ├── AtmSimulation.java                     # ATM simulation with multi-catch & finally
│   ├── UnreachableCatchBlockDemo.java         # Demonstrates compiler error for improper catch order
│   ├── UncaughtExceptionDemo.java             # Stack trace generation & breakdown
│   └── AtmNoExceptionAlternative.java        # Benchmark comparing return codes vs exceptions
├── Q2_ExamPortal/
│   ├── ExamException.java                     # Base checked domain exception
│   ├── ExamWindowClosedException.java         # Subclass for closed exam window
│   ├── StudentNotRegisteredException.java     # Subclass for unregistered student
│   ├── SubmissionStorageException.java        # Subclass wrapping lower-level I/O errors
│   ├── StorageLayer.java                      # Low-level persistence layer
│   ├── ExamService.java                       # Business logic validation layer
│   ├── ExamController.java                    # Entry point / user presentation layer
│   ├── ChainingLostEvidenceDemo.java          # Demonstrates information loss when cause is discarded
│   ├── BenchmarkCheckedVsUnchecked.java       # Micro-benchmark for checked vs unchecked vs no-stack
│   └── complete_code/
│       └── StorageDemo.java                   # Complete the Code (TODO 1 resolved)
├── Q3_SalesReport/
│   ├── SalesDataGenerator.java                # Generates valid & corrupt store sales data
│   ├── ResourceTracker.java                   # Custom decorators tracking active file descriptors
│   ├── ManualSalesReportGenerator.java       # Flawed manual try-catch-finally leaking file handles
│   ├── TryWithResourcesSalesReportGenerator.java # Leak-free AutoCloseable implementation
│   ├── ResourceLeakAudit.java                 # Verification & leak comparison tests
│   └── SuppressedExceptionDemo.java          # Demonstrates getSuppressed() handling
├── Q4_AnswerScriptScanning/
│   ├── ScannerStationThread.java              # Implementation extending Thread
│   ├── ScannerStationRunnable.java            # Implementation implementing Runnable
│   ├── RunVsStartDemo.java                    # Empirical proof of thread allocation (run vs start)
│   ├── DaemonStationExperiment.java           # Daemon thread abrupt termination demonstration
│   ├── PriorityAndInterleavingExperiment.java # 10 runs recording non-deterministic execution order
│   └── ExecutorServiceScanningAlternative.java# Fixed thread pool scanning alternative
├── Q5_SeatBooking/
│   ├── SynchronizationBenchmark.java          # Benchmark: Sync Method vs Block vs Lock vs Atomic
│   └── complete_code/
│       ├── SeatBookingUnsynced.java           # Unsynchronized race condition (10 runs)
│       └── SeatBooking.java                   # Complete the Code (TODO 1 resolved)
├── Q6_DeadlockAndTokenCounter/
│   ├── DeadlockDemonstration.java             # Reliable 2-thread transfer deadlock
│   ├── DeadlockFreeTransfer.java              # Lock-ordering deadlock prevention
│   ├── TokenCounterCapacityTracker.java       # Verifies buffer invariant (0 <= count <= 5)
│   ├── AlternativeBlockingQueueAndTryLock.java# ArrayBlockingQueue & tryLock(timeout) alternative
│   └── complete_code/
│       ├── TokenCounter.java                  # Complete the Code (TODO 1 & 2 resolved)
│       └── TokenCounterWithIfFlaw.java        # Demonstrates flaw when while is replaced by if
├── Q7_FaultTolerantProcessor/
│   ├── ProcessingResult.java                  # Immutable result record with Status enum
│   ├── ResultProcessorTask.java               # Callable task with internal fault containment
│   ├── StudentScoreDataGenerator.java         # Generates 10,000 dataset & 10-file control set
│   ├── FaultTolerantBatchEngine.java          # Concurrent batch orchestrator (1, 2, 4, 8 threads)
│   └── ParallelStreamVsThreadPoolComparison.java # Parallel streams & thread-per-task comparison
├── ASSIGNMENT_REPORT.md                       # Comprehensive pair work report
└── README.md                                  # Execution instructions and overview
```

---

## Instructions to Compile and Run Each Task

Ensure Java 17+ is installed and on your system `PATH`. Open a terminal inside the root directory:

### Task 01: Bank ATM Simulation
```bash
# Compile and run ATM Simulation test suite
javac Q1_AtmSimulation/*.java
java Q1_AtmSimulation.AtmSimulation

# Run Uncaught Exception Demo (prints and terminates with stack trace)
java Q1_AtmSimulation.UncaughtExceptionDemo

# Run Error Code vs Exception Benchmark
java Q1_AtmSimulation.AtmNoExceptionAlternative
```
*Result:* All 5 execution paths pass cleanly. Multi-catch handles format exceptions. Finally block reliably guarantees card ejection across all paths.

---

### Task 02: Online Examination Portal
```bash
# Compile and run StorageDemo (Complete the Code TODO 1)
javac Q2_ExamPortal/*.java Q2_ExamPortal/complete_code/*.java
java Q2_ExamPortal.complete_code.StorageDemo

# Run full 3-layer architecture simulation
java Q2_ExamPortal.ExamController

# Run Chaining evidence and benchmark
java Q2_ExamPortal.ChainingLostEvidenceDemo
java Q2_ExamPortal.BenchmarkCheckedVsUnchecked
```
*Result:* `StorageDemo` reproduces expected output (`Saved answer01.pdf`, `Error: Could not store answer02.pdf`, `Cause: Disk quota exceeded`). Chaining retains root cause diagnostics.

---

### Task 03: Daily Sales Report Generator
```bash
# Compile and run resource leak audit
javac Q3_SalesReport/*.java
java Q3_SalesReport.ResourceLeakAudit

# Run suppressed exceptions demo
java Q3_SalesReport.SuppressedExceptionDemo
```
*Result:* Valid files produce identical consolidated reports. On corrupt files, manual version leaks 1 file descriptor; `try-with-resources` safely closes all open streams (0 leaked handles).

---

### Task 04: Answer-Script Scanning Stations
```bash
# Compile and run start() vs run() comparison
javac Q4_AnswerScriptScanning/*.java
java Q4_AnswerScriptScanning.RunVsStartDemo

# Run 10 trials recording thread interleaving & finish orders
java Q4_AnswerScriptScanning.PriorityAndInterleavingExperiment

# Run daemon thread test
java Q4_AnswerScriptScanning.DaemonStationExperiment

# Run ExecutorService alternative
java Q4_AnswerScriptScanning.ExecutorServiceScanningAlternative
```
*Result:* Calling `run()` executes synchronously on `main`; `start()` spawns independent OS threads. Thread scheduling order is non-deterministic across 10 repeated runs.

---

### Task 05: Cinema Seat-Booking Race Conditions
```bash
# Compile Q5 programs
javac Q5_SeatBooking/*.java Q5_SeatBooking/complete_code/*.java

# Run completed code (SeatBooking.java - TODO 1)
java Q5_SeatBooking.complete_code.SeatBooking

# Run unsynchronized test (10 runs showing double bookings)
java Q5_SeatBooking.complete_code.SeatBookingUnsynced

# Run performance benchmark (10,000 requests)
java Q5_SeatBooking.SynchronizationBenchmark
```
*Result:* Synchronized version outputs exact `Seats sold: 10`. Unsynchronized version suffers race conditions, selling between 25 and 44 seats across 10 runs. Atomic CAS achieved the highest throughput (9.23 ms).

---

### Task 06: Deadlock & Mess Token Counter
```bash
# Compile Q6 programs
javac Q6_DeadlockAndTokenCounter/*.java Q6_DeadlockAndTokenCounter/complete_code/*.java

# Run completed code (TokenCounter.java - TODO 1 & 2)
java Q6_DeadlockAndTokenCounter.complete_code.TokenCounter

# Run TokenCounter with 'if' flaw
java Q6_DeadlockAndTokenCounter.complete_code.TokenCounterWithIfFlaw

# Run deadlock demonstration & deadlock-free transfer
java Q6_DeadlockAndTokenCounter.DeadlockDemonstration
java Q6_DeadlockAndTokenCounter.DeadlockFreeTransfer

# Run invariant tracker & alternative blocking queue
java Q6_DeadlockAndTokenCounter.TokenCounterCapacityTracker
java Q6_DeadlockAndTokenCounter.AlternativeBlockingQueueAndTryLock
```
*Result:* `TokenCounter` produces exact `Sum of tokens collected: 210 (expected 210)`. Wallet transfer deadlock resolved via strict account ID lock-ordering. Buffer size strictly satisfies $0 \le \text{count} \le 5$.

---

### Task 07: Concurrent Fault-Tolerant Semester Result Processor
```bash
# Compile Q7 programs
javac Q7_FaultTolerantProcessor/*.java

# Run batch engine with 10-file control set and 10,000 file benchmark
java Q7_FaultTolerantProcessor.FaultTolerantBatchEngine

# Run parallel streams vs thread-per-task comparison
java Q7_FaultTolerantProcessor.ParallelStreamVsThreadPoolComparison
```
*Result:* Processed 10,000 files with 100% summary accuracy: 9,309 successes, 388 corrupt files, 303 missing files. Near-linear scaling from 1 to 4 threads (3.74x speedup, 4,357 files/s).
