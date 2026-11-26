# Cloud-Cluster CPU Scheduling — CS241 Assignment 2

## Implemented components
- `src.model.Process`, `TimeStepLog`, `SimulationResult`: process state, trace records, metrics and averages.
- `src.scheduler.Scheduler`: common scheduler contract.
- `PreemptiveSJFScheduler`: preemptive shortest-remaining-time-first scheduling with context-switch overhead.
- `ACSScheduler`: Tier 1 Round Robin, demotion after a fully consumed quantum, Tier 2 non-preemptive priority, and Tier 3 aging.
- `SimulatorController`: loads test cases, runs a scheduler, and runs Q/CS parameter sweeps.
- `Main`: runs the two assignment test cases plus a custom mixed interactive/batch workload and writes `parameter-sweep.csv`.
- `SimulatorGUI`: optional Swing bonus GUI.

## Requirements / policy choices
- Smaller numeric priority values mean higher priority.
- Tier 2 aging uses `effectivePriority = initialPriority - floor(waitInTier2 / agingInterval)`.
- The aging interval is 4 in the supplied experiment.
- Tier 1 receives dispatch preference whenever the CPU becomes free. A running Tier 2 job is non-preemptive.
- A context switch is charged when the next dispatched process differs from the previous process. The dispatch decision is retained during the context-switch interval.
- Waiting time is calculated as `turnaround - burst`, so CS overhead contributes to elapsed waiting/turnaround time but not CPU burst.
- Each scheduler clones input processes to make repeated runs independent.

## Build and run
Requires Java 11+ (Java 21 was used for verification). The application starts an **interactive console input menu**. The GUI has been removed.

```bash
mvn clean compile exec:java
```

The console lets you enter a custom number of processes and, for each process, its PID, arrival time, burst time, and initial priority. Then select SRTF or ACS and enter the context-switch time (and ACS quantum / aging interval when applicable). You can alternatively load either assignment sample or the mixed workload sample. The execution trace is printed as a Time / Process / Tier table, followed by the per-process metrics table.

Optional Swing GUI:

```bash
mvn compile exec:java -Dexec.args=--gui
```

In the GUI, use **Add Process**, edit the table cells, select the algorithm, set Q / CS, and click **Run Simulation**. **Load Sample** is optional and replaces the current input rows.

## Report
See `docs/Report.pdf` for the design summary, test cases, Q/CS graphs, ACS demotion trade-off discussion, and sample comparison.
