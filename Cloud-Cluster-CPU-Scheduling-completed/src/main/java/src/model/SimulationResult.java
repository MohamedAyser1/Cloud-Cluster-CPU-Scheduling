package src.model;

import java.util.ArrayList;
import java.util.List;
public class SimulationResult {
    private String algorithmName;
    private int quantum;
    private int switchTime;
    private List<Process> completedProcesses;
    private List<TimeStepLog> executionTrace;
    private double avgWaitingTime;
    private double avgTurnaroundTime;
    private double avgResponseTime;

    public SimulationResult(String algorithmName, int quantum,int switchTime) {
        this.algorithmName = algorithmName;
        this.quantum = quantum;
        this.switchTime = switchTime;
        completedProcesses = new ArrayList<>();
        executionTrace = new ArrayList<>();
        avgWaitingTime = 0;
        avgTurnaroundTime = 0;
        avgResponseTime = 0;
    }
    public void addCompletedProcess(Process process) { completedProcesses.add(process); }
    public void addLog(TimeStepLog log) { executionTrace.add(log); }
    public void computeAverages() {
        if (completedProcesses.isEmpty()) {
            avgWaitingTime = 0;
            avgTurnaroundTime = 0;
            avgResponseTime = 0;
            return;
        }
        double totalWaiting = 0;
        double totalTurnaround = 0;
        double totalResponse = 0;
        for (Process process : completedProcesses) {
            totalWaiting += process.getWaitingTime();
            totalTurnaround += process.getTurnaroundTime();
            totalResponse += process.getResponseTime();
        }
        int count = completedProcesses.size();
        avgWaitingTime = totalWaiting / count;
        avgTurnaroundTime = totalTurnaround / count;
        avgResponseTime = totalResponse / count;
    }
    public void printTraceMatrix() {
        System.out.println();
        System.out.println("==============================================================");
        System.out.println("                       EXECUTION TRACE");
        System.out.println("==============================================================");
        System.out.printf("%-8s | %-16s | %s%n", "Time", "Process", "Tier / Event");
        System.out.println("--------------------------------------------------------------");

        for (TimeStepLog log : executionTrace) {
            String process = log.getActiveProcessId();
            String event = log.getStatusEvent();
            StringBuilder details = new StringBuilder();

            if (event != null && !event.isEmpty() && !"RUN".equals(event)) {
                details.append(event);
            }
            if (log.getTier1State() != null && !log.getTier1State().isEmpty()) {
                if (details.length() > 0) details.append(" | ");
                details.append(log.getTier1State());
            }
            if (log.getTier2State() != null && !log.getTier2State().isEmpty()) {
                if (details.length() > 0) details.append(" | ");
                details.append(log.getTier2State());
            }
            if (details.length() == 0) details.append("-");

            // The active process is printed on every time-step row so its ID/order
            // is never lost in the console table.
            System.out.printf("%-8d | %-16s | %s%n",
                    log.getTime(),
                    process == null || process.isEmpty() || "-".equals(process) ? "-" : process,
                    details);
        }
        System.out.println("==============================================================");
    }

    public void printMetricsTable() {
        System.out.println();
        System.out.println("==========================================================================");
        System.out.println("                           PROCESS METRICS");
        System.out.println("==========================================================================");
        System.out.printf("%-12s | %-10s | %-10s | %-14s | %-12s | %-10s%n",
                "Process", "Arrival", "Finish", "Turnaround", "Waiting", "Response");
        System.out.println("--------------------------------------------------------------------------");

        // Sort a separate display list only; keep the simulation result untouched.
        List<Process> displayProcesses = new ArrayList<>(completedProcesses);
        displayProcesses.sort(java.util.Comparator
                .comparingInt(Process::getArrivalTime)
                .thenComparing(Process::getPro));

        for (Process process : displayProcesses) {
            System.out.printf("%-12s | %-10d | %-10d | %-14d | %-12d | %-10d%n",
                    process.getPro(),
                    process.getArrivalTime(),
                    process.getFinishTime(),
                    process.getTurnaroundTime(),
                    process.getWaitingTime(),
                    process.getResponseTime());
        }

        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-12s | %-10s | %-10s | %-14.2f | %-12.2f | %-10.2f%n",
                "Average", "-", "-", avgTurnaroundTime, avgWaitingTime, avgResponseTime);
        System.out.println("==========================================================================");
    }
    public String getAlgorithmName() { return algorithmName; }
    public int getQuantum() { return quantum; }
    public int getSwitchTime() { return switchTime; }
    public List<Process> getCompletedProcesses() { return completedProcesses; }
    public List<TimeStepLog> getExecutionTrace() { return executionTrace; }
    public double getAvgWaitingTime() { return avgWaitingTime; }
    public double getAvgTurnaroundTime() { return avgTurnaroundTime; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }
    public void setQuantum(int quantum) { this.quantum = quantum; }
    public void setSwitchTime(int switchTime) { this.switchTime = switchTime; }
}
