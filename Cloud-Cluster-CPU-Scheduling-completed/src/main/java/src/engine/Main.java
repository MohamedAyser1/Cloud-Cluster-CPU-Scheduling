package src.engine;

import src.model.Process;
import src.model.SimulationResult;
import src.scheduler.ACSScheduler;
import src.scheduler.PreemptiveSJFScheduler;
import src.scheduler.Scheduler;

import java.util.*;

/** Entry point for the CPU scheduling console simulator. */
public class Main {
    public static void main(String[] args) {
        runInteractiveConsole();
    }

    private static void runInteractiveConsole() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("===============================================");
        System.out.println(" Cloud-Cluster CPU Scheduling Simulator");
        System.out.println("===============================================");
        System.out.println("1. Enter a new process set");
        System.out.println("2. Load assignment Test Case 1");
        System.out.println("3. Load assignment Test Case 2");
        System.out.println("4. Load mixed workload sample");
        int choice = readInt(scanner, "Choose input: ", 1, 4);

        List<Process> processes;
        if (choice == 2) processes = testCase1();
        else if (choice == 3) processes = testCase2();
        else if (choice == 4) processes = mixedCase();
        else processes = readProcesses(scanner);

        System.out.println("\nProcesses:");
        System.out.printf("%-12s %-12s %-12s %-12s%n", "PID", "Arrival", "Burst", "Priority");
        for (Process p : processes)
            System.out.printf("%-12s %-12d %-12d %-12d%n", p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getInitialPriority());

        System.out.println("\nScheduler:");
        System.out.println("1. Preemptive SJF (SRTF)");
        System.out.println("2. Adaptive Container Scheduler (ACS)");
        int algorithm = readInt(scanner, "Choose scheduler: ", 1, 2);
        int cs = readInt(scanner, "Context-switch time (CS >= 0): ", 0, Integer.MAX_VALUE);
        Scheduler scheduler;
        if (algorithm == 1) scheduler = new PreemptiveSJFScheduler();
        else {
            int quantum = readInt(scanner, "Round Robin quantum (Q > 0): ", 1, Integer.MAX_VALUE);
            int aging = readInt(scanner, "Tier 2 aging interval (usually 4): ", 1, Integer.MAX_VALUE);
            scheduler = new ACSScheduler(quantum, aging);
        }

        SimulatorController controller = new SimulatorController();
        controller.loadTestCase(processes);
        SimulationResult result = controller.runSimulation(scheduler, cs);
        System.out.println("\n========== " + result.getAlgorithmName() + " ==========");
        result.printTraceMatrix();
        result.printMetricsTable();
        System.out.println("\nSimulation completed.");
    }

    private static List<Process> readProcesses(Scanner scanner) {
        int count = readInt(scanner, "Number of processes: ", 1, 1000);
        List<Process> processes = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (int i = 1; i <= count; i++) {
            System.out.println("\nProcess " + i + ":");
            String pid;
            while (true) {
                System.out.print("PID: ");
                pid = scanner.next().trim();
                if (!pid.isEmpty() && ids.add(pid)) break;
                System.out.println("PID must be non-empty and unique. Try again.");
            }
            int arrival = readInt(scanner, "Arrival time (>= 0): ", 0, Integer.MAX_VALUE);
            int burst = readInt(scanner, "Burst time (> 0): ", 1, Integer.MAX_VALUE);
            int priority = readInt(scanner, "Initial priority (smaller number = higher priority): ", 0, Integer.MAX_VALUE);
            processes.add(new Process(pid, arrival, burst, priority));
        }
        return processes;
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= min && value <= max) return value;
            } else scanner.next();
            System.out.println("Invalid value. Enter an integer from " + min + " to " + max + ".");
        }
    }

    private static List<Process> testCase1() {
        return Arrays.asList(new Process("P1", 0, 4, 2), new Process("P2", 1, 7, 3), new Process("P3", 3, 2, 1));
    }
    private static List<Process> testCase2() {
        return Arrays.asList(new Process("P1", 0, 5, 4), new Process("P2", 1, 6, 2), new Process("P3", 4, 4, 3));
    }
    private static List<Process> mixedCase() {
        return Arrays.asList(new Process("Web-1", 0, 2, 1), new Process("Train-1", 0, 12, 4),
                new Process("API-1", 2, 3, 2), new Process("Train-2", 4, 10, 5),
                new Process("Web-2", 6, 1, 1), new Process("Batch-3", 7, 7, 3));
    }
}
