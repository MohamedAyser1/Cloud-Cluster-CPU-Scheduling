package src.scheduler;

import src.model.SimulationResult;

import java.util.List;


public class PreemptiveSJFScheduler implements Scheduler {

    @Override
    public SimulationResult schedule(List<Process> processes, int contextSwitchTime) {
        return null;
    }

    @Override
    public String getAlgorithmName() {
        return "";
    }
}
