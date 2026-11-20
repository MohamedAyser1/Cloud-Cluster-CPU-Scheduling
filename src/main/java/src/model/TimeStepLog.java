package src.model;

public class TimeStepLog {
    private final int time;
    private final String activeProcessID;
    private final String statusEvent;
    private final String tier1State;
    private final String tier2State;

    public TimeStepLog(int time, String activeProcessId,String statusEvent, String tier1State,String tier2State) {
        this.time = time;
        this.activeProcessID = activeProcessId;
        this.statusEvent = statusEvent;
        this.tier1State = tier1State;
        this.tier2State = tier2State;
    }
    public int getTime() { return time; }
    public String getActiveProcessId() { return activeProcessID; }
    public String getStatusEvent() { return statusEvent; }
    public String getTier1State() { return tier1State; }
    public String getTier2State() { return tier2State; }
    @Override
    public String toString() {
        return time + " | "
                + activeProcessID + " | "
                + statusEvent + " | "
                + tier1State + " | "
                + tier2State;
    }
}
