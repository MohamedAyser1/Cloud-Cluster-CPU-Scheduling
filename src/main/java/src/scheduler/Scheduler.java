package src.scheduler;

import src.model.SimulationResult;

import java.util.List;


public interface Scheduler {
    SimulationResult schedule(List<Process> processes, int quantum, int switchTime);
    String getAlgorithmName();
}
