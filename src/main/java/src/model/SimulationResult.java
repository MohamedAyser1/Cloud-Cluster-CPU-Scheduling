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
        System.out.println("\n------------- EXECUTION TRACE --------------");
        System.out.println("Time | Active Process | Event | Tier 1 | Tier 2");
        for (TimeStepLog log : executionTrace) {
            System.out.println(log);
        }
    }
    public void printMetricsTable() {
        System.out.println("\n------------- PROCESS METRICS --------------");
        System.out.println("Process | Waiting | Turnaround | Response");
        for (Process process : completedProcesses) {
            System.out.println(
                    process.getPro() + " | "
                            + process.getWaitingTime() + " | "
                            + process.getTurnaroundTime() + " | "
                            + process.getResponseTime()
            );
        }
        System.out.println("*******************************************");
        System.out.println(
                "Average | "
                        + avgWaitingTime + " | "
                        + avgTurnaroundTime + " | "
                        + avgResponseTime
        );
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
