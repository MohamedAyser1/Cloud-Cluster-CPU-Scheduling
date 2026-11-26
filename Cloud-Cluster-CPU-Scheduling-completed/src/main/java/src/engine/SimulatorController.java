package src.engine;

import src.model.Process;
import src.model.SimulationResult;
import src.scheduler.*;
import java.util.*;

public class SimulatorController {
    private List<Process> inputProcesses=new ArrayList<>();
    public void loadTestCase(List<Process> processes) {
        inputProcesses=new ArrayList<>(processes);
    }
    public SimulationResult runSimulation(Scheduler scheduler,int contextSwitchTime) {
        return scheduler.schedule(inputProcesses,contextSwitchTime);
    }
    public List<SimulationResult> runParameterSweep(List<Integer> qValues,List<Integer> csValues) {
        List<SimulationResult> out=new ArrayList<>();
        for(int q:qValues) for(int cs:csValues) {
            out.add(new ACSScheduler(q,4).schedule(inputProcesses,cs));
            out.add(new PreemptiveSJFScheduler().schedule(inputProcesses,cs));
        }
        return out;
    }
    public List<Process> getInputProcesses() { return Collections.unmodifiableList(inputProcesses); }
}
