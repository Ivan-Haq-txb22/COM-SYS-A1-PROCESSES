# CS 3360 - Synthetic Process Workload Generation and FIFO CPU Simulation

## Overview

This program is a single-file Java implementation of a synthetic process workload generator and a FIFO CPU scheduling simulator.

The program:

1. Generates 1,000 simulated processes.
2. Generates exponential inter-arrival times using a uniform random number generator and the Inverse Transform Method.
3. Generates exponential CPU service times.
4. Simulates the processes on a single CPU using First-In, First-Out (FIFO) scheduling.
5. Records CPU activity one millisecond at a time.
6. Calculates workload and CPU scheduling statistics.
7. Writes results to `processes.dat`, `times.dat`, and `statistics.dat`.

The entire implementation is contained in `Process.java`.

## Program Structure

The program contains two classes:

- `Process` - represents a simulated process and contains the main program methods.
- `CPURecord` - represents the CPU status for a particular millisecond.

The `main` method performs the three major steps:

```java
int count = 1000;
Process[] processes = generate_process(count);
ArrayList<CPURecord> CPUTrace = FIFO(processes);
printResults(processes, CPUTrace);
```

`Process[]` stores the generated workload. `ArrayList<CPURecord>` stores the CPU execution history.

## Process Class

Each `Process` object contains:

| Field | Purpose |
|---|---|
| `pid` | Process identifier |
| `arrival_time` | Process arrival time in milliseconds |
| `service_time` | Requested CPU service time in milliseconds |
| `state` | Current process state |
| `start_time` | Time CPU execution begins |
| `end_time` | Time CPU execution finishes |

A process begins in the `NEW` state and can move through:

```text
NEW -> READY -> RUNNING -> TERMINATED
```

The getter and setter methods allow the scheduler to read and update process information.

## Workload Generation

`generate_process(int count)` creates the process array and uses `Random.nextDouble()` to obtain uniform random values.

The assignment specifies an expected arrival rate of `2.0 processes/second`. Since the simulation uses milliseconds, the rate becomes:

```text
0.002 processes/ms
```

The expected average service time is `1.0 second`, or `1000 ms`.

### Inter-Arrival Times

For each process, a uniform random value is generated and the exponential inverse transform is applied:

```text
X = -ln(U) / lambda
```

The implementation uses:

```java
double newArrive = rand.nextDouble();
int betweenArrive = (int)Math.ceil(-Math.log(newArrive) / .002);
```

The generated inter-arrival time is accumulated:

```java
arrivals += betweenArrive;
```

This produces cumulative arrival times.

### Service Times

A second uniform random value is used to generate an exponential service time with an expected mean of 1000 ms:

```java
double newService = rand.nextDouble();
int serviceTime = (int)Math.ceil(-1000.0 * Math.log(newService));
```

Each generated process is then stored in the `Process[]` array.

## FIFO Scheduling

`FIFO(Process[] processes)` simulates the workload on a single CPU.

The ready queue is:

```java
Queue<Process> readyQueue = new LinkedList<>();
```

FIFO scheduling removes processes from the queue in the same order in which they were added.

### Handling Arrivals

At each simulation time, the scheduler checks for processes whose arrival time is less than or equal to the current time. Those processes are moved from `NEW` to `READY` and added to the ready queue.

### Selecting a Process

When the CPU is available and the ready queue is not empty, the first process is removed from the queue:

```java
currentProcess = readyQueue.remove();
```

Its state becomes `RUNNING`, its start time is recorded, and its requested service time becomes the amount of CPU time it must receive.

### CPU Execution

The simulation advances one millisecond per loop iteration. When a process is running, a `CPURecord` with `BUSY` status and that process's PID is added to the CPU trace.

When the remaining service time reaches zero, the process is assigned its end time and changes from `RUNNING` to `TERMINATED`.

If no process is ready, the CPU is recorded as `IDLE` and the simulation clock advances by one millisecond.

## CPURecord Class

`CPURecord` stores the CPU state for one simulated millisecond.

It contains:

| Field | Purpose |
|---|---|
| `time` | Current simulation time |
| `status` | `IDLE` or `BUSY` |
| `pid` | Process using the CPU; `-1` when idle |

The records are stored in:

```java
ArrayList<CPURecord> CPUTrace
```

This preserves the CPU's execution history independently from the process objects.

## Output Files

`printResults(Process[] processes, ArrayList<CPURecord> cpuTrace)` writes three files.

### `processes.dat`

Contains:

```text
process_id | arrival_time | requested_service_time
```

followed by one row for every generated process.

### `times.dat`

Contains the CPU simulation trace. Consecutive records with the same CPU status and PID are combined into intervals such as:

```text
[   1,    3) | BUSY       | 1
[   3,   10) | BUSY       | 2
[  10,   13) | IDLE       |
```

The interval `[start,end)` includes the starting time and ends immediately before the ending time.

### `statistics.dat`

Contains generation statistics and simulation statistics calculated from the generated processes and their recorded execution times.

## Calculated Statistics

### Average Arrival Rate

The program calculates the arrival rate from the final arrival time and compares it with the expected rate of `2.0 processes per second`.

### Average Service Time

The average of all generated service times is calculated in seconds and compared with the expected value of `1.0 second`.

### Total Completion Time

The total completion time is the end time of the final process in the workload.

### Average Turnaround Time

For each process:

```text
Turnaround Time = End Time - Arrival Time
```

The average is calculated over all processes.

### Average Waiting Time

For each process:

```text
Waiting Time = Start Time - Arrival Time
```

The average is calculated over all processes.

### CPU Utilization

CPU utilization is calculated as:

```text
Total Service Time / Total Completion Time * 100
```

### System Throughput

Throughput is calculated as the number of processes completed per second:

```text
Number of Processes / Completion Time in Seconds
```

For 1,000 processes, the implementation uses the total completion time in milliseconds and converts it to seconds.

## Assignment Example

The assignment example uses these processes:

| PID | Arrival | Service |
|---:|---:|---:|
| 1 | 1 ms | 2 ms |
| 2 | 2 ms | 7 ms |
| 3 | 13 ms | 4 ms |

The resulting CPU schedule is:

```text
[0, 1)   IDLE
[1, 3)   BUSY - PID 1
[3, 10)  BUSY - PID 2
[10, 13) IDLE
[13, 17) BUSY - PID 3
```

PID 2 arrives while PID 1 is running, so it waits in the FIFO ready queue. After PID 2 finishes, the CPU is idle until PID 3 arrives.

## Imports

The program uses only standard Java libraries:

```java
import java.lang.Math;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
```

No external libraries are required.

## Running the Program

Compile the single source file with:

```bash
javac Process.java
```

Then run it with:

```bash
java Process
```

The three `.dat` files are written to the program's current working directory.

## Overall Flow

```text
main()
  |
  v
Generate 1,000 Processes
  |
  v
Generate Exponential Arrival Times
  |
  v
Generate Exponential Service Times
  |
  v
Process[]
  |
  v
FIFO Simulation
  |
  +--> Ready Queue
  |
  +--> CPU Execution
  |
  v
ArrayList<CPURecord>
  |
  v
Calculate Statistics
  |
  v
Write processes.dat, times.dat, statistics.dat
```

## Summary

This implementation combines the assignment's workload generation and CPU scheduling requirements into one Java file. It uses uniform random numbers with the Inverse Transform Method to generate exponential arrival and service times, stores processes in an array, schedules them with a FIFO ready queue, records CPU activity with `CPURecord` objects, and calculates the required scheduling statistics.
