package src.model;

public class Process {
    private String pro;
    private int arrivalTime;
    private int burstTime;
    private int remainingTime;
    private int initialPriority;
    private int currentTier;
    private int waitStartTime2;
    private int firstRuntime;
    private int finishTime;
    private int waitingTime;
    private int turnaroundTime;
    private int responseTime;

    public Process(String pro, int arrivalTime, int burstTime, int initialPriority) {
        this.pro = pro;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.initialPriority = initialPriority;
        reset();
    }
    public int getEffectivePriority(int currentTime, int agingInterval) {
        if (waitStartTime2 == -1 || agingInterval <= 0) {
            return initialPriority;
        }
        int waitingDuration = currentTime - waitStartTime2;
        int agingSteps = waitingDuration / agingInterval;
        return initialPriority - agingSteps;
    }
    public void calculateProcessTime() {
        turnaroundTime = finishTime - arrivalTime;
        waitingTime = turnaroundTime - burstTime;
        responseTime = firstRuntime - arrivalTime;
    }
    public void reset() {
        remainingTime = burstTime;
        currentTier = 1;
        waitStartTime2 = -1;
        firstRuntime = -1;
        finishTime = -1;
        waitingTime = 0;
        turnaroundTime = 0;
        responseTime = 0;
    }

    public Process cloneProcess() {
        Process copy = new Process(
                this.pro,
                this.arrivalTime,
                this.burstTime,
                this.initialPriority
        );
        copy.remainingTime = this.remainingTime;
        copy.currentTier = this.currentTier;
        copy.waitStartTime2 = this.waitStartTime2;
        copy.firstRuntime = this.firstRuntime;
        copy.finishTime = this.finishTime;
        copy.waitingTime = this.waitingTime;
        copy.turnaroundTime = this.turnaroundTime;
        copy.responseTime = this.responseTime;
        return copy;
    }
    /** Backward-compatible alias used by the original starter code. */
    public Process copingProcess() { return cloneProcess(); }
    public void calculateMetrics() { calculateProcessTime(); }
    public String getPid() { return pro; }

    public String getPro() { return pro; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingTime() { return remainingTime; }
    public int getInitialPriority() { return initialPriority; }
    public int getCurrentTier() { return currentTier; }
    public int getWaitStartTime2() { return waitStartTime2; }
    public int getFirstRuntime() { return firstRuntime; }
    public int getFinishTime() { return finishTime; }
    public int getWaitingTime() { return waitingTime; }
    public int getTurnaroundTime() { return turnaroundTime; }
    public int getResponseTime() { return responseTime; }

    public void setRemainingTime(int remainingTime) { this.remainingTime = remainingTime; }
    public void setCurrentTier(int currentTier) { this.currentTier = currentTier; }
    public void setWaitStartTime2(int tier2WaitStartTime) { this.waitStartTime2 = tier2WaitStartTime; }
    public void setFirstRunTime(int firstRuntime) { this.firstRuntime = firstRuntime; }
    public void setFinishTime(int finishTime) { this.finishTime = finishTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }
    public void setTurnaroundTime(int turnaroundTime) { this.turnaroundTime = turnaroundTime; }
    public void setResponseTime(int responseTime) { this.responseTime = responseTime; }
}
