# CSA09 – Programming in Java: Assignment 3 (CO3)
# Comprehensive Joint Technical Report

**Course Outcome Coverage:** CO3 (Exception Handling & Multithreading – Sessions 27–38)  
**Bloom’s Levels Assessed:** K4 (Analyse) & K5 (Evaluate)  
**Submission Mode:** Pair Work – 2 Students per Group  

---

## Group Information & Repository Metadata
- **Student A Name:** [Student A Full Name]
- **Student A Register Number:** [RegisterNumber_A]
- **Student B Name:** [Student B Full Name]
- **Student B Register Number:** [RegisterNumber_B]
- **Java Platform:** OpenJDK 17.0.21 LTS (64-Bit Server VM, build 17.0.21.0.2+1-LTS)
- **Host OS:** Windows 11 / x86_64
- **GitHub Repository Link (Student A):** `https://github.com/<StudentA_Username>/CSA09-<RegisterNumber_A>-Assignment3`
- **GitHub Repository Link (Student B):** `https://github.com/<StudentB_Username>/CSA09-<RegisterNumber_B>-Assignment3`

---

## Individual Contribution Record

| Question | Assessed Area | Student A – Primary Responsibility | Student B – Primary Responsibility | Joint Responsibility |
| :--- | :--- | :--- | :--- | :--- |
| **Q1** | Exception Hierarchy, Try, Catch & Finally | Exception design, hierarchy diagram, classification table, catch ordering justification, finally guarantees | Testing and tracing, 5 failure test paths, stack trace analysis, compiler error demonstration | Failure identification, multi-catch implementation, single catch evaluation, error code alternative |
| **Q2** | User-Defined Exceptions, Propagation & Chaining | Exception hierarchy design, class diagram, checked vs unchecked rationale, 3-layer propagation path | Failure scenarios, exception chaining with `getCause()`, lost cause demonstration, test evidence table | Layered architecture, `StorageDemo` completion, storage abstraction defense, unchecked alternative |
| **Q3** | Resource Safety, Debugging & Robust Code | Debugging & experimental analysis, breakpoint file leak tracing, failing input design, leak count, file failure logging | Design & correctness, resource inventory, manual leak analysis, try-with-resources closing order, suppressed exceptions | Report generator implementation, valid output parity, robustness limits, space/time complexity |
| **Q4** | Thread Creation & Thread Life Cycle | Thread design, `Thread` vs `Runnable`, thread life cycle state diagram, `run()` vs `start()` proof, `join()` synchronization | Behavioural experiments, 10-run completion order recording, thread priority testing, daemon thread termination | Dual implementation, run order analysis, scheduler non-determinism, ExecutorService alternative |
| **Q5** | Race Conditions & Synchronization | Producing and explaining race condition, test reproduction, 10-run table, step-by-step interleaving, critical section identification | Synchronization strategies, 10,000 booking benchmark, method vs block locking, static synchronization, intrinsic locks | Unsynchronized vs synchronized tests, `SeatBooking` completion, 20-screen architectural decision, Atomic CAS alternative |
| **Q6** | Deadlock & Inter-Thread Communication | Producer-consumer design, wait in while loop, synchronized monitor rule, `notify()` vs `notifyAll()`, 0–5 capacity tracking, sleep vs wait | Deadlock analysis and prevention, deadlock reproduction, 4 Coffman conditions, lock ordering rule & proof | Transfer & counter implementations, `TokenCounter` completion, 'if' vs 'while' evaluation, BlockingQueue/tryLock alternative |
| **Q7** | Concurrent Fault-Tolerant Processor | Stage 2 Design: ExecutorService architecture, concurrent collections, exception containment design, class diagram, pseudocode | Stage 3 Implement & Measure: 10,000 dataset injection, 1/2/4/8 thread benchmarks, control set validation, failure logs | Stage 1 Problem Interpretation & Stage 4 Design Defense, pool sizing rationale, summary correctness, parallel streams comparison |

---

# Detailed Technical Solutions & Evidence

```
========================================================================================
                                       QUESTION 1
                 Handling Failure in a Bank ATM Simulation (6 Marks - K4)
========================================================================================
```

### Shared Group Work: System Implementation & Failure Points
Together, we identified five distinct failure points during an ATM withdrawal sequence:
1. **Card Reader Missing:** The configuration file or hardware card interface is absent. Classified as a **Checked Exception** (`java.io.FileNotFoundException`).
2. **Malformed Numeric Input:** The user enters non-numeric text (e.g., `"five_hundred"`). Classified as an **Unchecked Exception** (`java.lang.NumberFormatException` / `java.util.InputMismatchException`).
3. **Non-Positive Amount:** The user enters an amount $\le 0$ (e.g., `-200`). Classified as an **Unchecked Exception** (`java.lang.IllegalArgumentException`).
4. **Unknown Account:** The account number does not exist in the bank ledger. Classified as an **Unchecked Exception** (`java.lang.IllegalArgumentException`).
5. **Insufficient Account Balance:** Requested amount exceeds current balance. Classified as a **Checked User-Defined Exception** (`Q1_AtmSimulation.InsufficientFundsException`).

Source Code Reference: [AtmSimulation.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q1_AtmSimulation/AtmSimulation.java)

---

### Student A – Exception Design

#### 1. Relevant Throwable Hierarchy Diagram
```mermaid
classDiagram
    direction TB
    class Throwable {
        <<class>>
        +getMessage() String
        +printStackTrace() void
    }
    class Error {
        <<unchecked system errors>>
        OutOfMemoryError
        StackOverflowError
    }
    class Exception {
        <<checked exceptions base>>
    }
    class IOException {
        <<checked>>
    }
    class FileNotFoundException {
        <<checked: Card reader file missing>>
    }
    class InsufficientFundsException {
        <<checked: Business constraint>>
        -double balance
        -double requestedAmount
    }
    class RuntimeException {
        <<unchecked exceptions base>>
    }
    class IllegalArgumentException {
        <<unchecked: Negative amount / invalid account>>
    }
    class NumberFormatException {
        <<unchecked: Alphanumeric characters in amount>>
    }
    class InputMismatchException {
        <<unchecked: Scanner token mismatch>>
    }

    Throwable <|-- Error
    Throwable <|-- Exception
    Exception <|-- IOException
    IOException <|-- FileNotFoundException
    Exception <|-- InsufficientFundsException
    Exception <|-- RuntimeException
    RuntimeException <|-- IllegalArgumentException
    IllegalArgumentException <|-- NumberFormatException
    RuntimeException <|-- InputMismatchException
```

#### 2. Failure Point Classification Table
| Failure Point | Exception Class | Checked / Unchecked | Originating Method | Handling / Caught Location |
| :--- | :--- | :--- | :--- | :--- |
| **Card Reader Missing** | `FileNotFoundException` | Checked | `verifyCardReader()` | `AtmSimulation.processWithdrawal()` catch block |
| **Alphanumeric Amount** | `NumberFormatException` / `InputMismatchException` | Unchecked | `Double.parseDouble()` | Multi-catch block in `processWithdrawal()` |
| **Negative Amount** | `IllegalArgumentException` | Unchecked | `processWithdrawal()` | Specific catch block in `processWithdrawal()` |
| **Unknown Account** | `IllegalArgumentException` | Unchecked | `processWithdrawal()` | Specific catch block in `processWithdrawal()` |
| **Overdraft Request** | `InsufficientFundsException` | Checked | `processWithdrawal()` | First catch block in `processWithdrawal()` |

#### 3. Justification of Catch Block Order
The catch blocks in [AtmSimulation.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q1_AtmSimulation/AtmSimulation.java) are ordered from most specific subclass to broader superclasses:
1. `catch (InsufficientFundsException ife)`: Highly specific checked business exception.
2. `catch (NumberFormatException | InputMismatchException formatEx)`: Multi-catch handling disjoint formatting exceptions.
3. `catch (IllegalArgumentException iae)`: Catches broader domain argument errors.
4. `catch (FileNotFoundException fnfe)`: Specific checked I/O failure.

*Justification:* In Java, catch blocks are evaluated sequentially from top to bottom. If a superclass catch (e.g. `Exception`) is placed before a subclass catch (e.g. `InsufficientFundsException`), the superclass block intercepts the exception, rendering the subclass catch unreachable. The Java compiler enforces this rule by issuing a compile-time error (`unreachable code / exception already caught`).

#### 4. The Guarantees of the `finally` Block
The `finally` block in `AtmSimulation.java` executes under **all circumstances**, specifically:
- When the withdrawal completes successfully without exceptions.
- When an exception is caught and handled by any `catch` block.
- Even if an unhandled exception or `Error` occurs that unwinds the call stack.
- Even if a `return`, `break`, or `continue` statement is executed inside the `try` block.

*Atm Safety Invariant:* The `finally` block guarantees that the user's ATM card is ejected, active session tokens are invalidated, and physical dispenser hardware locks are closed, preventing card theft or hardware compromise.

---

### Student B – Testing and Tracing

#### 1. Five Test Inputs & Execution Paths
The test suite in [AtmSimulation.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q1_AtmSimulation/AtmSimulation.java) was executed and recorded:

| Test Case | Account ID | Input Amount | Card File Status | Catch Block Executed | Did `finally` Execute? | Final System State |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-1: Valid Withdrawal** | `ACC1001` | `1500` | Exists | *None (Normal Path)* | **Yes** (normal shutdown) | Cash dispensed ($1500), Balance=$3500 |
| **TC-2: Invalid Format** | `ACC1001` | `"five_hundred"`| Exists | `NumberFormatException` (Multi-catch) | **Yes** (normal shutdown) | Input rejected, zero balance change |
| **TC-3: Negative Amount** | `ACC1001` | `-200` | Exists | `IllegalArgumentException` | **Yes** (normal shutdown) | Rejection logged, card ejected |
| **TC-4: Overdraft** | `ACC1002` | `8000` | Exists | `InsufficientFundsException` | **Yes** (normal shutdown) | Overdraft prevented, balance intact |
| **TC-5: Missing Hardware**| `ACC1001` | `500` | Missing | `FileNotFoundException` | **Yes** (aborted shutdown) | Session aborted, card ejected |

#### 2. Stack Trace Breakdown of an Uncaught Exception
Executing [UncaughtExceptionDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT 3/Q1_AtmSimulation/UncaughtExceptionDemo.java) generated the following JVM stack trace:

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "1500ABC"
	at java.base/jdk.internal.math.FloatingDecimal.readJavaFormatString(FloatingDecimal.java:2054)
	at java.base/jdk.internal.math.FloatingDecimal.parseDouble(FloatingDecimal.java:110)
	at java.base/java.lang.Double.parseDouble(Double.java:651)
	at Q1_AtmSimulation.UncaughtExceptionDemo.methodC(UncaughtExceptionDemo.java:11)
	at Q1_AtmSimulation.UncaughtExceptionDemo.methodB(UncaughtExceptionDemo.java:15)
	at Q1_AtmSimulation.UncaughtExceptionDemo.methodA(UncaughtExceptionDemo.java:19)
	at Q1_AtmSimulation.UncaughtExceptionDemo.main(UncaughtExceptionDemo.java:24)
```

**Line-by-Line Technical Explanation:**
- **Header:** `Exception in thread "main"` indicates the exception occurred on the primary application thread. `java.lang.NumberFormatException` is the exception type, and `"For input string: "1500ABC""` is the detail message explaining that non-digit characters prevented parsing.
- **Lines 1–3:** Low-level JDK internal methods (`readJavaFormatString`, `FloatingDecimal.parseDouble`, `Double.parseDouble`) where character validation failed.
- **Line 4 (`methodC:11`):** Point of origin in user code where `Double.parseDouble()` was invoked with invalid input.
- **Lines 5–7 (`methodB:15`, `methodA:19`, `main:24`):** The call chain showing thread execution stack frames. Because no frame caught the exception, it bubbled up to the thread group's `UncaughtExceptionHandler`, terminating the JVM.

#### 3. Demonstration of Broader Catch Block Placed Before Narrower Catch
In [UnreachableCatchBlockDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q1_AtmSimulation/UnreachableCatchBlockDemo.java), placing `catch (Exception e)` before `catch (ArithmeticException ae)` causes the Java compiler (`javac`) to reject the file with:
```text
UnreachableCatchBlockDemo.java:17: error: exception ArithmeticException has already been caught
        catch (ArithmeticException ae) {
        ^
1 error
```
*Proof:* Because `ArithmeticException` is a subclass of `Exception`, any instance of `ArithmeticException` is polymorphically caught by the first block, making the subsequent block dead code.

---

### Joint Design Question: Single `catch (Exception e)`
**Evaluation:**
- **When is it acceptable?** Only at the top-level architectural boundary (e.g. `main()` or an HTTP global exception filter) as a fail-safe backstop to log unexpected crashes and prevent application death.
- **What is lost?**
  1. *Granular Recovery:* The application cannot differentiate between recoverable errors (bad input prompting user retry) and fatal infrastructure failures (disk crash).
  2. *Type Safety & Context:* Domain metadata (such as `InsufficientFundsException.getBalance()`) is inaccessible without unsafe downcasting (`instanceof`).
  3. *Accidental Masking:* Critical programming bugs (e.g., `NullPointerException`) are silently swallowed instead of exposed.

---

### Alternative Concept & Complexity Analysis: Error Codes vs Exceptions
In [AtmNoExceptionAlternative.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q1_AtmSimulation/AtmNoExceptionAlternative.java), we implemented manual validation using `isNumeric()` and error constants (`ERR_INVALID_FORMAT = -2`, `ERR_INSUFFICIENT_FUNDS = -5`).

**Empirical Microbenchmark (100,000 Iterations):**
- Modern `try-catch` (happy path, zero exceptions): **18.49 ms** ($0.18\ \mu\text{s}/\text{op}$)
- Thrown & caught exception (stack trace construction): **70.54 ms** ($0.71\ \mu\text{s}/\text{op}$)
- Defensive manual checks (with disk verification): **10,462.46 ms** ($104.6\ \mu\text{s}/\text{op}$)

**Big-O Complexity & Trade-Offs:**
- **Time Complexity:**
  - *Normal Execution:* Both are $O(1)$. In modern JVMs (HotSpot), standard `try-catch` blocks incur zero runtime overhead when no exception is thrown due to static compiler exception tables (`Code_attribute` exception table).
  - *Failure Path:* Throwing an exception is $O(d)$ where $d$ is call stack depth, due to `fillInStackTrace()`. Returning an integer error code is $O(1)$.
- **Space Complexity:**
  - Error code: $O(1)$ stack space (primitive integer on operand stack).
  - Exception: $O(d)$ heap allocation for stack frame array elements inside `Throwable`.
- **Readability & Maintainability:** Error codes severely degrade code readability by requiring cascading `if-else` checks at every call site. Exceptions cleanly decouple business logic from error management.

---

```
========================================================================================
                                       QUESTION 2
            User-Defined Exceptions & Propagation in an Exam Portal (7 Marks - K4)
========================================================================================
```

### Shared Group Work: Exception Hierarchy & Layered Architecture
We designed a clean 3-layer enterprise architecture:
1. **Controller Layer (`ExamController`):** Entry point; translates exceptions into user-facing alerts and HTTP status codes.
2. **Service Layer (`ExamService`):** Enforces business invariants (exam submission window, course registration).
3. **Storage Layer (`StorageLayer`):** Handles file persistence; converts low-level `IOException` into `SubmissionStorageException` via chaining.

Source Code Reference: [ExamController.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q2_ExamPortal/ExamController.java)

---

### Student A – Exception Hierarchy & Propagation Design

#### 1. Class Diagram
```mermaid
classDiagram
    direction TB
    class Exception {
        <<checked>>
    }
    class ExamException {
        <<checked: base portal exception>>
        +ExamException(String message)
        +ExamException(String message, Throwable cause)
    }
    class ExamWindowClosedException {
        -String examId
        -String closureTimestamp
        +getExamId() String
    }
    class StudentNotRegisteredException {
        -String registerNumber
        -String courseCode
        +getRegisterNumber() String
    }
    class SubmissionStorageException {
        +SubmissionStorageException(String msg)
        +SubmissionStorageException(String msg, Throwable cause)
    }

    Exception <|-- ExamException
    ExamException <|-- ExamWindowClosedException
    ExamException <|-- StudentNotRegisteredException
    ExamException <|-- SubmissionStorageException
```

#### 2. Checked vs Unchecked Rationale
All three custom exceptions extend `ExamException` (checked):
- **Why Checked?** Exam submission is a high-stakes transaction. The compiler enforces that the caller (`ExamController`) *must* handle submission rejections explicitly. These represent predictable, recoverable domain conditions rather than unrecoverable bugs.

#### 3. Propagation Path of Storage Exception
```
[StorageLayer.persistSubmission()]
      │ (Catches low-level IOException: Disk Quota Exceeded)
      ▼ (Wraps and throws SubmissionStorageException with cause)
[ExamService.processSubmission()]
      │ (Declares 'throws SubmissionStorageException' in signature)
      ▼ (Propagates up the call stack untouched)
[ExamController.submitExam()]
      │ (Catches SubmissionStorageException)
      ▼ (Maps to HTTP 507 Insufficient Storage & logs cause)
```

#### 4. Handling Location & User UI Message
Caught in `ExamController.submitExam()`:
- **Student UI Message:** `HTTP 507 INSUFFICIENT STORAGE: Could not store answer.pdf: storage subsystem rejected upload.`
- **Internal System Administrator Log:** `Chained root cause: [java.io.IOException] Disk quota exceeded: file size 950 KB exceeds storage limit of 500 KB`

---

### Student B – Failure Scenarios & Chaining Evidence

#### 1. Failure Scenarios & Test Table
| Scenario | Student ID | Condition | Exception Thrown | Caught By | HTTP Status | Logged Cause |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **S1: Window Closed** | `STD2024001` | Submission 2 hrs late | `ExamWindowClosedException` | Controller | 403 Forbidden | `null` |
| **S2: Unregistered** | `STD9999999` | Student not in course | `StudentNotRegisteredException` | Controller | 401 Unauthorized | `null` |
| **S3: Over Quota** | `STD2024002` | File size 950 KB (>500KB) | `SubmissionStorageException` | Controller | 507 Insufficient Storage | `IOException: Disk quota exceeded` |

#### 2. Exception Chaining Demonstration
From [ChainingLostEvidenceDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q2_ExamPortal/ChainingLostEvidenceDemo.java):
```text
=== 1. WITH EXCEPTION CHAINING ===
Caught: Could not store answer.pdf
Underlying cause: java.io.IOException: Kernel I/O Disk Full Error on Sector 402
Full chained stack trace:
Q2_ExamPortal.SubmissionStorageException: Could not store answer.pdf
	at Q2_ExamPortal.ChainingLostEvidenceDemo.saveWithChaining(ChainingLostEvidenceDemo.java:16)
Caused by: java.io.IOException: Kernel I/O Disk Full Error on Sector 402
	at Q2_ExamPortal.ChainingLostEvidenceDemo.saveWithChaining(ChainingLostEvidenceDemo.java:13)

=== 2. WITHOUT EXCEPTION CHAINING (CAUSE LOST) ===
Caught: Could not store answer.pdf
Underlying cause: null
Root cause information 'Kernel I/O Disk Full Error' is completely LOST to sysadmins!
```

#### 3. Information Lost Without Chaining
When re-throwing an exception without passing `e` into `super(message, cause)`:
1. The original exception class (`IOException`) and message (`Kernel I/O Disk Full Error`) are lost.
2. The original line number and call site where the failure occurred inside the operating system driver are erased.
3. System administrators cannot determine whether the upload failed due to disk space, bad permissions, or network timeout.

---

### Joint Conclusion: Abstraction & Security
It is vastly superior for the storage layer to throw `SubmissionStorageException` than leaking raw `IOException`:
1. **Separation of Concerns:** UI controllers should speak domain language ("Submission Storage Failed"), not hardware language.
2. **Security & Information Disclosure:** Leaking raw `IOException` exposes underlying filesystem paths (`C:\internal\storage\users\...`) to malicious actors.
3. **Decoupling:** If the storage provider changes from local disk to AWS S3, only `StorageLayer` changes; the service and controller remain unaffected.

---

### Complete the Code: `StorageDemo.java`
File: [StorageDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q2_ExamPortal/complete_code/StorageDemo.java)

**Completed Code:**
```java
// TODO 1: Wrap the IOException in a SubmissionStorageException, keeping the
//   IOException as its cause
throw new SubmissionStorageException("Could not store " + fileName, e);
```

**Execution Output:**
```text
Saved answer01.pdf
Error: Could not store answer02.pdf
Cause: Disk quota exceeded
```

*Explanation of Cause Line:* If `e` were omitted (`throw new SubmissionStorageException("Could not store " + fileName)`), `e.getCause()` would return `null`, causing line 105 (`e.getCause().getMessage()`) to throw a `NullPointerException` at runtime.

---

### Alternative Concept: Unchecked Exceptions & Overhead
From [BenchmarkCheckedVsUnchecked.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q2_ExamPortal/BenchmarkCheckedVsUnchecked.java) ($N=100,000$):
- Checked with stack trace & chaining: **132.50 ms** ($1.32\ \mu\text{s}/\text{op}$)
- Unchecked with stack trace & chaining: **163.49 ms** ($1.63\ \mu\text{s}/\text{op}$)
- Lightweight exception without stack trace: **18.25 ms** ($0.18\ \mu\text{s}/\text{op}$)

*Analysis:* Making exceptions unchecked (extending `RuntimeException`) eliminates `throws` clauses in method signatures and simplifies caller syntax. However, the runtime performance of checked vs unchecked is identical because the cost lies entirely in `fillInStackTrace()`. Deep exception chaining keeps references to previous stack traces and causes alive in the heap, increasing GC retention overhead.

---

```
========================================================================================
                                       QUESTION 3
              Resource Safety, Debugging and Robust Code (7 Marks - K4)
========================================================================================
```

### Shared Group Work: Report Generator Implementations
We built two versions of the Daily Sales Report Generator:
1. `ManualSalesReportGenerator.java`: Manual `try-catch-finally` with explicit `close()`.
2. `TryWithResourcesSalesReportGenerator.java`: Modern `AutoCloseable` implementation.
Both versions produce identical consolidated output (`$1,970.50`) on valid store files.

Source Code Reference: [ResourceLeakAudit.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q3_SalesReport/ResourceLeakAudit.java)

---

### Student A – Debugging & Experimental Leak Analysis

#### 1. Debugging the File Leak
Using breakpoints inside `ManualSalesReportGenerator.generateReport()`:
- **Leak Point Identified:** Inside the loop over store files, `TrackedBufferedReader reader = new TrackedBufferedReader(...)` opens the file. When processing `store_3_corrupted.txt`, `Double.parseDouble("INVALID_PRICE_999")` throws a `NumberFormatException`.
- Execution immediately jumps out of the `try` block straight to the outer `finally` block.
- The statement `reader.close()` is **bypassed completely**.

#### 2. Experimental File Descriptor Tracking
Using custom instrumented streams in [ResourceTracker.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q3_SalesReport/ResourceTracker.java):
```text
--- PART 2: Failing Input Resource Leak Demonstration ---
[ERROR LOG] Parsing failed in file 'store_3_corrupted.txt' on row: 'ITEM_G,INVALID_PRICE_999'. Aborting!
>>> [EVIDENCE] Files left unclosed by Manual Version: 1
>>> [EVIDENCE] Files left unclosed by Try-With-Resources: 0
```
- **Manual Version:** Left **1 file descriptor unclosed**. In high-volume systems, this accumulates until the OS throws `"java.io.IOException: Too many open files"`.
- **Try-With-Resources:** Left **0 file descriptors open**; the stream was closed before the exception left the method.

---

### Student B – Design & Correctness

#### 1. Resource Inventory & Closing Guarantee
Every opened resource (`FileWriter`, `BufferedWriter`, `FileReader`, `BufferedReader`) binds an underlying OS file descriptor.
In `try-with-resources`:
- All resources declared inside `try (...)` implement `java.lang.AutoCloseable`.
- The compiler generates synthetic `finally` blocks that invoke `close()` in **reverse order of declaration**.
- Even if an exception is thrown in the body or inside `close()`, all declared resources are guaranteed to have their `close()` invoked.

#### 2. Suppressed Exceptions Demonstration
From [SuppressedExceptionDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q3_SalesReport/SuppressedExceptionDemo.java):
```text
Primary Exception caught: Exception in doWork() for DatabaseSocket
Suppressed exceptions count: 1
Suppressed [0]: Exception in close() for DatabaseSocket
```
*Mechanism:* If both the `try` block throws an exception and `close()` throws an exception, traditional `finally` blocks swallow the primary exception. `try-with-resources` preserves the primary exception and attaches the secondary closing exception via `Throwable.addSuppressed()`, retrievable with `e.getSuppressed()`.

---

### Joint Engineering Decision: Robustness Limits
`try-with-resources` alone is **not sufficient** when:
1. **Asynchronous / Long-Lived Resources:** Resources managed across multiple thread lifecycles or connection pools cannot be tied to a single lexical block.
2. **Constructor Failures:** If a constructor opens a native handle and throws an exception before assigning to the `try(...)` variable, the resource is not registered for closing.
3. **Transactional Commit / Flush Semantics:** Auto-closing a database connection or file writer does not roll back or flush dirty data if unhandled exceptions occurred.

---

### Alternative Concept & Complexity Analysis
- **Time Complexity:** For $f$ store files with $k$ lines each, processing time is $O(f \cdot k)$.
- **Space Complexity (File Handles):**
  - *No closing:* $O(f)$ leaked OS file handles. Leads to process crash when reaching system limit (default 1024 or 4096 descriptors).
  - *Manual finally without inner blocks:* Up to $O(f)$ handles leaked upon first failure.
  - *Try-with-resources:* Strictly $O(1)$ maximum open handles at any point in time.

---

```
========================================================================================
                                       QUESTION 4
             Thread Creation and the Thread Life Cycle (7 Marks - K4)
========================================================================================
```

### Shared Group Work: Dual Thread Implementations
We implemented the 4 scanner stations using both `Thread` extension ([ScannerStationThread.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/ScannerStationThread.java)) and `Runnable` implementation ([ScannerStationRunnable.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/ScannerStationRunnable.java)).

---

### Student A – Thread Design

#### 1. Difference Between `Thread` and `Runnable`
| Criterion | Extending `Thread` | Implementing `Runnable` |
| :--- | :--- | :--- |
| **Inheritance** | Consumes single class inheritance (`extends Thread`) | Retains class inheritance; can extend other classes |
| **Architecture** | Tight coupling of thread mechanics and task logic | Clean decoupling: separates task (`Runnable`) from executor (`Thread`) |
| **Resource Sharing** | Harder to share state across multiple thread instances | Natural sharing: one `Runnable` instance can run on multiple threads |
| **Thread Pooling** | Incompatible with `ExecutorService` pools | Directly accepted by thread pools and `CompletableFuture` |

#### 2. Thread Life-Cycle State Diagram
```mermaid
stateDiagram-v2
    [*] --> NEW : new ScannerStationThread()
    NEW --> RUNNABLE : start()
    RUNNABLE --> TIMED_WAITING : Thread.sleep(15)
    TIMED_WAITING --> RUNNABLE : Timeout expires
    RUNNABLE --> WAITING : join() called by main
    WAITING --> RUNNABLE : Station finishes
    RUNNABLE --> TERMINATED : run() completes
    TERMINATED --> [*]
```

#### 3. Why Calling `run()` Does Not Create a New Thread
From [RunVsStartDemo.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/RunVsStartDemo.java):
```text
=== 1. CALLING run() DIRECTLY (NO NEW THREAD) ===
Main thread before run(): main
[Station-DirectRun] Started scanning on thread: main (Priority: 5, Daemon: false)
Main thread after run(): main

=== 2. CALLING start() (SPAWNS ASYNCHRONOUS THREAD) ===
Station state before start(): NEW
Station state right after start(): RUNNABLE
[Station-AsyncStart] Started scanning on thread: Station-AsyncStart (Priority: 5, Daemon: false)
Station state after join(): TERMINATED
```
*Explanation:* `run()` is an ordinary method call on the same call stack. `start()` invokes the native JVM method `start0()`, which requests the OS kernel to allocate a new execution stack and schedule the thread.

#### 4. Role of `join()`
`station.join()` causes the calling thread (`main`) to enter the `WAITING` state until the target station thread terminates. This guarantees that the final tally is evaluated only after all stations have finished scanning.

---

### Student B – Behavioural Experiments

#### 1. Ten Experimental Runs (Completion Order)
From [PriorityAndInterleavingExperiment.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/PriorityAndInterleavingExperiment.java):

| Run # | Completion Order Observed |
| :---: | :--- |
| **1** | Station-1 $\rightarrow$ Station-3 $\rightarrow$ Station-2 $\rightarrow$ Station-4 |
| **2** | Station-3 $\rightarrow$ Station-2 $\rightarrow$ Station-1 $\rightarrow$ Station-4 |
| **3** | Station-2 $\rightarrow$ Station-4 $\rightarrow$ Station-3 $\rightarrow$ Station-1 |
| **4** | Station-4 $\rightarrow$ Station-1 $\rightarrow$ Station-3 $\rightarrow$ Station-2 |
| **5** | Station-2 $\rightarrow$ Station-3 $\rightarrow$ Station-4 $\rightarrow$ Station-1 |
| **6** | Station-3 $\rightarrow$ Station-2 $\rightarrow$ Station-1 $\rightarrow$ Station-4 |
| **7** | Station-4 $\rightarrow$ Station-1 $\rightarrow$ Station-2 $\rightarrow$ Station-3 |
| **8** | Station-2 $\rightarrow$ Station-1 $\rightarrow$ Station-4 $\rightarrow$ Station-3 |
| **9** | Station-1 $\rightarrow$ Station-2 $\rightarrow$ Station-3 $\rightarrow$ Station-4 |
| **10**| Station-2 $\rightarrow$ Station-1 $\rightarrow$ Station-4 $\rightarrow$ Station-3 |

#### 2. Thread Priority Experiments
Even when setting `Station-1` to `MIN_PRIORITY (1)` and `Station-4` to `MAX_PRIORITY (10)`, the finish order remained non-deterministic (e.g. Run 2 finished with Station-3 first).
*Scheduler Analysis:* Thread priorities in modern JVMs map imperfectly to underlying OS scheduling policies (Windows multi-level feedback queue). The OS scheduler prioritizes fairness and thread quantum time-slicing over static JVM priority hints.

#### 3. Daemon Thread Abrupt Termination
From [DaemonStationExperiment.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/DaemonStationExperiment.java):
```text
=== DAEMON THREAD BEHAVIOR EXPERIMENT ===
[Daemon Station] Started scanning 100 scripts...
[Daemon Station] Scanned script 1
[Daemon Station] Scanned script 2
[Main Thread] Main thread has completed its work and is now exiting!
[Main Thread] JVM will now terminate, abruptly aborting the daemon thread.
```
*Finding:* The daemon thread was abruptly killed after script 2 without running `finally` blocks because all non-daemon user threads had completed.

---

### Joint Conclusion: Non-Determinism in Multithreading
Multithreaded output order varies because the OS thread scheduler preemptively switches threads based on CPU core availability, hardware interrupts, and cache affinity. A correct multithreaded program must rely on synchronization primitives (`join`, barriers, latches), never on execution order assumptions.

---

### Alternative Concept: `ExecutorService` Fixed Thread Pool
From [ExecutorServiceScanningAlternative.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q4_AnswerScriptScanning/ExecutorServiceScanningAlternative.java):
- **Time Complexity:** For $n$ scripts and $p$ threads, execution finishes in $O(n/p)$ time.
- **Memory Consumption:**
  - Creating $n$ raw `Thread` objects: $n \times 1\text{ MB}$ stack memory ($10,000\text{ threads} = 10\text{ GB}$ RAM, risking OOM).
  - Fixed Thread Pool: strictly $p \times 1\text{ MB}$ stack memory (reusing $p$ worker threads).

---

```
========================================================================================
                                       QUESTION 5
           Race Conditions in a Cinema Seat-Booking System (6 Marks - K4)
========================================================================================
```

### Shared Group Work: Race Condition Reproduction & Synchronization
We implemented the cinema seat-booking system and tested it under high concurrency (100 users competing for 10 seats).

Source Code Reference: [SeatBooking.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q5_SeatBooking/complete_code/SeatBooking.java)

---

### Student A – Producing & Explaining the Race Condition

#### 1. Test Results: Double Bookings Over 10 Runs
From [SeatBookingUnsynced.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q5_SeatBooking/complete_code/SeatBookingUnsynced.java):

| Run # | Seats Sold | Expected Seats | Overbooked Seats (Double Bookings) |
| :---: | :---: | :---: | :---: |
| **Run 1** | 26 | 10 | +16 |
| **Run 2** | 25 | 10 | +15 |
| **Run 3** | 30 | 10 | +20 |
| **Run 4** | 31 | 10 | +21 |
| **Run 5** | 30 | 10 | +20 |
| **Run 6** | 30 | 10 | +20 |
| **Run 7** | 31 | 10 | +21 |
| **Run 8** | 33 | 10 | +23 |
| **Run 9** | 35 | 10 | +25 |
| **Run 10**| 44 | 10 | +34 |

#### 2. Step-by-Step Interleaving of Two Threads
```text
Thread A (User 0)                        Thread B (User 10)
-----------------                        ------------------
1. Reads booked[0] -> false
                                         2. Reads booked[0] -> false
3. Sets booked[0] = true
4. Increments bookingsMade (1)
                                         5. Sets booked[0] = true (OVERWRITTEN!)
                                         6. Increments bookingsMade (2!)
Result: Both users receive booking confirmation for Seat 0. Seat sold twice!
```

#### 3. Exact Critical Section
The critical section is the compound **Check-Then-Act** sequence:
```java
if (!booked[seat]) {
    booked[seat] = true;
    bookingsMade++;
}
```

---

### Student B – Comparing Synchronization Strategies

#### 1. Benchmark Results (10,000 Bookings across 500 Seats)
From [SynchronizationBenchmark.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q5_SeatBooking/SynchronizationBenchmark.java):

| Synchronization Strategy | Execution Time (ms) | Speedup vs Sync Method | Memory Overhead per Seat |
| :--- | :---: | :---: | :--- |
| **1. Synchronized Method** | **30.49 ms** | 1.00x | None (uses instance monitor `this`) |
| **2. Synchronized Block (Per-Seat Lock)** | **13.16 ms** | 2.32x | 1 `Object` header per seat (~16 bytes) |
| **3. ReentrantLock (Per-Seat Lock)** | **12.70 ms** | 2.40x | 1 `ReentrantLock` object (~32 bytes) |
| **4. AtomicBoolean[] (Lock-Free CAS)** | **9.23 ms** | 3.30x | 1 `AtomicBoolean` object (~24 bytes) |

#### 2. Static Synchronization vs Instance Locks
- **Synchronized Instance Method:** Acquires the monitor on `this` (specific `SeatBooking` screen instance). Other screens can proceed concurrently.
- **Static Synchronized Method:** Acquires the monitor on `SeatBooking.class`. This locks **all screens** in the entire cinema multiplex globally, destroying concurrency.

---

### Joint Engineering Decision: Multiplex with 20 Screens
**Selected Strategy:** Per-Screen Instance Locks with fine-grained per-seat locks (or `AtomicBoolean[]`).  
*Justification:* A global lock on the class would force users booking Screen 1 to block behind users booking Screen 20. Granular per-screen locking maintains total screen independence.

---

### Complete the Code: `SeatBooking.java`
File: [SeatBooking.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q5_SeatBooking/complete_code/SeatBooking.java)

**Completed Code:**
```java
// TODO 1: Make the check-then-book operation atomic so that a seat can never be sold twice
public synchronized boolean book(int seat) {
    if (!booked[seat]) {
        booked[seat] = true;
        bookingsMade++;
        return true;
    }
    return false;
}
```

**Execution Output:**
```text
Seats sold: 10
```

*Explanation of Unsynchronized Behavior:* Without synchronization, multiple threads read `booked[seat] == false` simultaneously before any thread can update it, leading to multiple successful bookings for the same seat.

---

### Alternative Concept: `AtomicBoolean` Lock-Free CAS
Using `AtomicBoolean.compareAndSet(false, true)` eliminates thread blocking and context switches, executing via hardware CPU instructions (`CMPXCHG`). Time complexity under contention is $O(1)$ amortized; space complexity is $O(s)$ heap memory for $s$ seats.

---

```
========================================================================================
                                       QUESTION 6
            Deadlock & Inter-Thread Communication (7 Marks - K4)
========================================================================================
```

### Shared Group Work: Deadlock Reproduction & Token Counter
We simulated hostel wallet transfers that deadlock and implemented the mess token counter using `wait()` and `notifyAll()`.

Source Code Reference: [TokenCounter.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/complete_code/TokenCounter.java)

---

### Student A – Producer–Consumer Design

#### 1. Why `wait()` Must Be in a Loop and Inside `synchronized`
1. **Inside Synchronized:** Calling `wait()` releases the object monitor. A thread can only release a monitor it currently owns; otherwise, the JVM throws `IllegalMonitorStateException`.
2. **Inside While Loop:** Guards against **spurious wakeups** (threads waking without notification) and **race conditions** (another consumer steals the token before the woken thread re-acquires the lock).

#### 2. `notify()` vs `notifyAll()`
Using `notify()` wakes only one arbitrary waiting thread. If a consumer consumes a token and calls `notify()`, and the JVM wakes *another consumer* instead of the producer cook, the second consumer sees an empty buffer and goes back to sleep. The producer remains asleep forever, resulting in a **livelock / lost notification deadlock**. `notifyAll()` wakes all threads, ensuring the producer is woken.

#### 3. Bounded Buffer Invariant Evidence ($0 \le \text{count} \le 5$)
From [TokenCounterCapacityTracker.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/TokenCounterCapacityTracker.java):
```text
Recorded 100 state transitions.
Minimum count observed: 0 (Invariant >= 0 holds: true)
Maximum count observed: 5 (Invariant <= 5 holds: true)
Buffer invariant violation detected: false
```

#### 4. `sleep()` vs `wait()`
| Feature | `Thread.sleep()` | `Object.wait()` |
| :--- | :--- | :--- |
| **Lock Handling** | **Retains** lock ownership | **Releases** lock ownership |
| **Wakeup Mechanism** | Resumes when timeout expires | Resumes when notified via `notify()` / `notifyAll()` |
| **Class Origin** | Static method on `java.lang.Thread` | Instance method on `java.lang.Object` |
| **Context** | Can be called anywhere | Must be called inside `synchronized` block |

---

### Student B – Deadlock Analysis & Prevention

#### 1. Deadlock Evidence
From [DeadlockDemonstration.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/DeadlockDemonstration.java):
```text
[DEADLOCK DETECTOR]
Thread 1 state: BLOCKED (waiting on lock of Account 102)
Thread 2 state: BLOCKED (waiting on lock of Account 101)
>>> Both threads are in BLOCKED state waiting on each other's locks! (Deadlock confirmed)
```

#### 2. The Four Coffman Conditions
1. **Mutual Exclusion:** Only one thread can lock an account at a time.
2. **Hold and Wait:** Thread 1 holds Account 101 while waiting for Account 102.
3. **No Preemption:** Account locks cannot be forcibly taken away by the OS.
4. **Circular Wait:** Thread 1 waits for Thread 2, and Thread 2 waits for Thread 1.

#### 3. Deadlock Prevention via Global Lock Ordering
In [DeadlockFreeTransfer.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/DeadlockFreeTransfer.java):
```java
WalletAccount firstLock = from.getId() < to.getId() ? from : to;
WalletAccount secondLock = from.getId() < to.getId() ? to : from;

synchronized (firstLock) {
    synchronized (secondLock) {
        from.debit(amount);
        to.credit(amount);
    }
}
```
*Proof:* By establishing a strict total ordering based on Account ID, all threads acquire locks in increasing numerical order ($\text{first} < \text{second}$). Circular Wait ($L_1 \rightarrow L_2 \rightarrow L_1$) is mathematically impossible.

---

### Complete the Code: `TokenCounter.java`
File: [TokenCounter.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/complete_code/TokenCounter.java)

**Completed Code:**
```java
public synchronized void put(int token) throws InterruptedException {
    // TODO 1
    while (count == buffer.length) {
        wait();
    }
    buffer[in] = token;
    in = (in + 1) % buffer.length;
    count++;
    notifyAll();
}

public synchronized int take() throws InterruptedException {
    // TODO 2
    while (count == 0) {
        wait();
    }
    int token = buffer[out];
    out = (out + 1) % buffer.length;
    count--;
    notifyAll();
    return token;
}
```

**Execution Output:**
```text
Sum of tokens collected: 210 (expected 210)
```

*Changing `while` to `if`:* In [TokenCounterWithIfFlaw.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q6_DeadlockAndTokenCounter/complete_code/TokenCounterWithIfFlaw.java), if two consumer threads are waiting and a single token is put, both are woken up. The first takes the token. The second wakes up from `wait()` and proceeds immediately without re-checking `count == 0`, causing buffer underflow or corrupted tokens.

---

### Alternative Concept: `ArrayBlockingQueue` & `tryLock()`
- `ArrayBlockingQueue<Integer>(5)` encapsulates lock and condition variables internally, preventing concurrency bugs.
- `ReentrantLock.tryLock(timeout)` eliminates Hold-and-Wait by backing off and releasing acquired locks if the second lock cannot be acquired within the timeout window.

---

```
========================================================================================
                                       QUESTION 7
      Concurrent, Fault-Tolerant Processor from First Principles (10 Marks - K5)
========================================================================================
```

### Stage 1 – Interpret the Problem (Joint)
1. **Parallelizable Work:** Disk reads, file parsing, score validation, and GPA computation are completely independent for each student script.
2. **Shared State:** Summary counters (successes, failures, missing files, grade distributions) require thread-safe accumulation.
3. **Failure Modes:**
   - Missing files on disk (`FileNotFoundException`).
   - Corrupt score records / non-numeric grades (`NumberFormatException`).
   - Out-of-bounds scores ($<0$ or $>100$).
   - Malformed / empty headers.
4. **Measurable Requirements:**
   - 100% completion of all 10,000 tasks without crashing the application.
   - Exact mathematical parity: $\text{Total Submitted} = \text{Successes} + \text{Corrupt} + \text{Missing} + \text{IO Errors}$.
   - High throughput scaling across 1, 2, 4, and 8 worker threads.

---

### Stage 2 – Design (Student A)

#### 1. Architecture & Class Diagram
```mermaid
classDiagram
    direction TB
    class FaultTolerantBatchEngine {
        +processBatch(List~File~, int threads) BatchSummary
    }
    class ResultProcessorTask {
        -File scriptFile
        -String studentId
        +call() ProcessingResult
    }
    class ProcessingResult {
        <<immutable>>
        +String studentId
        +Status status
        +double totalScore
        +String grade
    }
    class BatchSummary {
        +int totalSubmitted
        +int successful
        +int corruptData
        +int missingFiles
        +ConcurrentHashMap gradeDistribution
    }

    FaultTolerantBatchEngine ..> ResultProcessorTask : submits to ExecutorService
    ResultProcessorTask ..> ProcessingResult : returns Future~Result~
    FaultTolerantBatchEngine --> BatchSummary : aggregates
```

#### 2. Exception Containment Design
Inside `ResultProcessorTask.call()`, all exceptions are caught internally:
```java
try {
    // Read and compute
    return ProcessingResult.success(...);
} catch (FileNotFoundException e) {
    return ProcessingResult.failure(..., Status.MISSING_FILE);
} catch (Exception e) {
    return ProcessingResult.failure(..., Status.CORRUPT_DATA);
}
```
*Guarantee:* No exception ever escapes into `Future.get()`, preventing worker thread crashes or pool deadlocks.

---

### Stage 3 – Implement and Measure (Student B)

#### 1. Control Set Verification (10 Hand-Checked Files)
```text
Total Files Submitted:     10
Successfully Processed:    7 (Expected: 7)
Corrupt Data Files:        2 (Expected: 2)
Missing Files:             1 (Expected: 1)
Summary Invariant Verified: true
```

#### 2. Scalability & Speedup Benchmarks (10,000 Dataset)
From [FaultTolerantBatchEngine.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q7_FaultTolerantProcessor/FaultTolerantBatchEngine.java):

| Threads | Total Execution Time (ms) | Speedup vs 1 Thread | Throughput (Files/sec) | Summary Correctness |
| :---: | :---: | :---: | :---: | :---: |
| **1** | 8,587 ms | 1.00x | 1,164.6 files/s | 100% ($9309 + 388 + 303 = 10,000$) |
| **2** | 3,221 ms | 2.67x | 3,104.6 files/s | 100% ($9309 + 388 + 303 = 10,000$) |
| **4** | 2,295 ms | 3.74x | 4,357.3 files/s | 100% ($9309 + 388 + 303 = 10,000$) |
| **8** | 1,957 ms | 4.39x | 5,109.9 files/s | 100% ($9309 + 388 + 303 = 10,000$) |

---

### Stage 4 – Defend the Design (Joint)
1. **Recommended Pool Size:** We recommend **4 to 8 worker threads** (matching available physical CPU cores). Beyond 8 threads, speedup gains flatten due to **Amdahl’s Law** and physical disk I/O bus contention (read head contention and OS file lock arbitration).
2. **Summary Correctness Guarantee:** All tasks return a non-null `ProcessingResult`. Futures are iterated deterministically, and counters are updated atomically.
3. **Remaining Limitation:** For scaling to millions of files, allocating a list of 10,000,000 `Future` objects would consume substantial heap memory. This can be solved using an `ExecutorCompletionService` with streaming reactive ingestion.

---

### Alternative Concept: Parallel Streams vs Thread-per-Task
From [ParallelStreamVsThreadPoolComparison.java](file:///c:/Users/kolas/Downloads/JAVA%20ASSIGNMENT%203/Q7_FaultTolerantProcessor/ParallelStreamVsThreadPoolComparison.java):
- **Parallel Streams:** Uses `ForkJoinPool.commonPool()`. Total execution was **2,565 ms**. While concise, parallel streams share a common thread pool with the entire JVM, risking application-wide thread starvation during blocking I/O.
- **One Thread per File:** Creating 10,000 threads attempts to allocate $10,000 \times 1\text{ MB} \approx 10\text{ GB}$ of stack RAM, causing `java.lang.OutOfMemoryError: unable to create new native thread`. The bounded `ExecutorService` pool is the only safe enterprise architecture.
