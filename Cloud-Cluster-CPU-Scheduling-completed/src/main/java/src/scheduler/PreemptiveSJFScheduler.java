package src.scheduler;

import src.model.Process;
import src.model.SimulationResult;
import src.model.TimeStepLog;
import java.util.*;

public class PreemptiveSJFScheduler implements Scheduler {
    @Override public String getAlgorithmName() { return "Preemptive SJF (SRTF)"; }

    @Override public SimulationResult schedule(List<Process> input, int cs) {
        if (cs < 0) throw new IllegalArgumentException("Context switch time cannot be negative");
        List<Process> ps = copies(input);
        SimulationResult result = new SimulationResult(getAlgorithmName(), 0, cs);
        int time = 0, done = 0;
        Process running = null;
        while (done < ps.size()) {
            Process best = choose(ps, time);
            if (best == null) {
                log(result,time,"IDLE","No ready process","","");
                time++;
                running = null;
                continue;
            }
            if (running != null && running != best && cs > 0) {
                String from = running.getPro(), to = best.getPro();
                for (int k=0;k<cs;k++) {
                    log(result,time,"CS", "Switch "+from+" -> "+to, "", "");
                    time++;
                }
                // Re-evaluate after overhead: arrivals during CS may have a shorter remaining time.
                best = choose(ps, time);
                if (best == null) { running=null; continue; }
            }
            if (best.getFirstRuntime() == -1) best.setFirstRunTime(time);
            best.setRemainingTime(best.getRemainingTime()-1);
            log(result,time,best.getPro(),"RUN","", "");
            time++;
            if (best.getRemainingTime()==0) {
                best.setFinishTime(time);
                best.calculateProcessTime();
                result.addCompletedProcess(best);
                done++;
                // Keep the last dispatched process so a following process incurs CS overhead.
                running=best;
            } else running=best;
        }
        result.computeAverages();
        return result;
    }
    private static Process choose(List<Process> ps, int time) {
        return ps.stream().filter(p -> p.getArrivalTime() <= time && p.getRemainingTime() > 0)
                .min(Comparator.comparingInt(Process::getRemainingTime)
                .thenComparingInt(Process::getArrivalTime).thenComparing(Process::getPro)).orElse(null);
    }
    private static List<Process> copies(List<Process> input) {
        List<Process> out=new ArrayList<>();
        for(Process p:input) out.add(p.copingProcess());
        out.sort(Comparator.comparingInt(Process::getArrivalTime));
        return out;
    }
    private static void log(SimulationResult r,int t,String id,String event,String a,String b) {
        r.addLog(new TimeStepLog(t,id,event,a,b));
    }
}
