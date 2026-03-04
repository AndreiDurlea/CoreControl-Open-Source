# CoreControl Framework

CoreControl is a high-performance, command-based control framework for FIRST Tech Challenge (FTC) robotics. It provides a structured, modular architecture designed for concurrency on a single thread, deterministic execution, and automated resource management.

---

## 1. Modular Architecture: `CoreModule`

The `CoreModule` is the fundamental building block of the framework, facilitating a hierarchical decomposition of robot subsystems.

### Technical Specifications
- **Hierarchical Recursion:** Modules support nested `submodules`. The framework recursively propagates lifecycle events through the entire module tree, ensuring synchronized initialization and execution.
- **Lifecycle Pipeline:** Modules implement a standardized execution pipeline:
    - `onInit() / onInitLoop()`: Synchronous hardware configuration and pre-start routines.
    - `onStart()`: Atomic execution upon OpMode transition to active state.
    - `onMainLoop()`: Primary periodic execution block.
    - `onLoop()`, `preLoop()`, `postLoop()`: Global hooks executed across all operational phases.
- **State Monitoring:** Built-in instrumentation for `loopTimeMs` and `loopTimeHz` provides high-granularity performance data for identifying execution bottlenecks.
- **Resource Locking:** The `isBusy` flag provides a programmatic interface for checking if a module is currently claimed by a command requirements-based lock.

---

## 2. Command Orchestration and Concurrency

The `CommandScheduler` is a singleton dispatcher that emulates concurrent execution of multiple asynchronous tasks within a single-threaded environment.

### Single-Threaded Pseudo-Multithreading
The scheduler utilizes a cooperative multitasking model. Rather than true hardware threading, it iterates through an active command buffer, executing non-blocking segments of code for each registered `CoreCommand`.

### Loop Time Budgeting (Deterministic Scheduling)
To prevent hardware latency and ensure main loop stability, the scheduler implements a strict **Execution Budget**:
- **`maximumCommandProcessingTimeMs`:** This parameter defines the maximum temporal window allocated to command execution per loop. 
- If the cumulative execution time of active commands exceeds this budget, the scheduler suspends further command processing until the subsequent loop. This mechanism guarantees a minimum frequency for hardware updates and safety-critical logic, preventing "starvation" of the primary robot loop.

### Command Lifecycle Management
- **`CoreCommand`:** A finite state machine (FSM) defined by `onStart`, `onLoop`, and `onStop`.
- **Termination Logic:** Commands utilize a `BooleanProvider` (the `shouldStop` condition) for deterministic exit criteria.
- **Group Composition:** Complex behaviors are constructed using composite patterns:
    - `SequentialCommandGroup`: Serial execution of tasks.
    - `ParallelCommandGroup`: Concurrent execution of multiple tasks.
    - `RacingCommandGroup`: Parallel execution where the termination of any single task triggers the termination of the entire group.

---

## 3. Advanced OpMode Integration: `CoreOpMode`

`CoreOpMode` (and its derivatives `CoreTeleOp` and `CoreAuto`) serves as the integration layer between the FTC SDK and the CoreControl runtime.

### Automated Telemetry and Visualization
The framework provides an automated telemetry aggregation system that generates a structured, hierarchical visualization of the robot's state:
- **Recursive Aggregation:** Automatically traverses the module tree to collect and format strings returned by each module's `telemetry()` method.
- **Performance Diagnostics:** Displays real-time frequency (Hz) and latency (ms) for the global OpMode loop and individual subsystems.
- **Command Log Visualization:** Provides an optional diagnostic overlay displaying the current command buffer, active execution times, and a historical log of terminated commands.

### Global Resource Access
Utilizes `GlobalObjects` to provide decoupled access to `HardwareMap` and `Telemetry` from any context within the project, eliminating the need for dependency injection in deep class hierarchies.

---

## 4. Deterministic Input Handling

The `buttonsFeature` package abstracts raw gamepad state into a deterministic event-driven system.

### `CoreButton` Instrumentation
- **Edge Detection:** Provides atomic `pressed` and `released` signals derived from state comparisons between frames.
- **Temporal Analysis:** Tracks `holdDurationMs` with millisecond precision and implements a debounced `doublePressed` detection algorithm based on configurable intervals.
- **State Persistence:** Includes a `toggled` state machine for managing binary mode switching.

### `AnalogButton` Calibration
- Facilitates the conversion of analog scalar inputs (e.g., triggers) into boolean event sources via a configurable `threshold` parameter.

---

## 5. Performance Optimization: `MotorCaching`

To minimize I2C bus congestion and maximize loop frequency, the framework includes a hardware abstraction layer for motor control:
- **Redundant Write Elimination:** Caches current hardware states and suppresses writes if the commanded power or direction matches the current cached value.
- **Bus Efficiency:** Significantly increases effective loop frequency by reducing the number of blocking hardware calls.

---

## 6. Cross-Language Compatibility and Utility

### Java Interoperability
CoreControl is architected for seamless integration within Java-based environments.
- **Functional Interface Mapping:** Key framework components such as `RunnableAction`, `BooleanProvider`, and `CommandProvider` are implemented as `@FunctionalInterface` analogues. This allows Java developers to utilize native lambda expressions (`() -> { ... }`) when defining command logic or button callbacks, maintaining parity with Kotlin's trailing lambda syntax.
- **JvmOverloads Strategy:** Constructors and methods utilize `@JvmOverloads` to ensure that optional parameters in Kotlin are exposed as standard overloaded methods in Java, preserving API consistency.

### Miscellaneous Technical Utilities
- **Atomic Timing:** Built-in high-precision timers within the `CommandScheduler` provide centralized, uniform time-stamping for all operational logic.
- **Constants Abstraction:** Provides a centralized repository for framework-wide parameters, ensuring configuration consistency across disparate modules.
