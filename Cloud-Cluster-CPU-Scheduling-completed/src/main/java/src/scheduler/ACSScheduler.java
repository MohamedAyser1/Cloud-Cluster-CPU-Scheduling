package src.scheduler;

import src.model.Process;
import src.model.SimulationResult;
import src.model.TimeStepLog;
import java.util.*;

/**
 * ACS policy: Tier 1 RR always has dispatch preference. A Tier 2 process, once
 * dispatched, runs to completion. Smaller effective priority values are better.
 * Aging is applied as initialPriority - floor(waitInTier2 / agingInterval).
 */
public class ACSScheduler implements Scheduler {
    private final int timeQuantum;
    private final int agingInterval;

    public ACSScheduler(int timeQuantum, int agingInterval) {
        if (timeQuantum <= 0) throw new IllegalArgumentException("Quantum must be positive");
        if (agingInterval <= 0) throw new IllegalArgumentException("Aging interval must be positive");
        this.timeQuantum=timeQuantum; this.agingInterval=agingInterval;
    }
    @Override public String getAlgorithmName() { return "Adaptive Container Scheduler (ACS)"; }

    @Override public SimulationResult schedule(List<Process> input, int cs) {
        if (cs<0) throw new IllegalArgumentException("Context switch time cannot be negative");
        List<Process> all=new ArrayList<>();
        for(Process p:input) all.add(p.copingProcess());
        all.sort(Comparator.comparingInt(Process::getArrivalTime).thenComparing(Process::getPro));
        Queue<Process> tier1=new ArrayDeque<>();
        List<Process> tier2=new ArrayList<>();
        SimulationResult result=new SimulationResult(getAlgorithmName(),timeQuantum,cs);
        int time=0, next=0, completed=0;
        Process previous=null;
        while(completed<all.size()) {
            while(next<all.size() && all.get(next).getArrivalTime()<=time) tier1.add(all.get(next++));
            if(tier1.isEmpty() && tier2.isEmpty() && next<all.size()) {
                log(result,time,"IDLE","No ready process",snapshot(tier1),snapshot2(tier2,time));
                time=all.get(next).getArrivalTime(); continue;
            }
            Process current;
            boolean fromTier1=!tier1.isEmpty();
            if(fromTier1) current=tier1.remove();
            else { current=selectTier2(tier2,time); tier2.remove(current); }
            if(previous!=null && previous!=current && cs>0) {
                String from=previous.getPro(),to=current.getPro();
                for(int k=0;k<cs;k++) {
                    log(result,time,"CS","Switch "+from+" -> "+to,snapshot(tier1),snapshot2(tier2,time));
                    time++;
                    while(next<all.size() && all.get(next).getArrivalTime()<=time) tier1.add(all.get(next++));
                }
                // The selected job keeps the CPU dispatch reservation during the CS interval.
            }
            if(fromTier1 && current.getCurrentTier()!=1) fromTier1=false;
            if(current.getFirstRuntime()==-1) current.setFirstRunTime(time);
            int slice=fromTier1?Math.min(timeQuantum,current.getRemainingTime()):current.getRemainingTime();
            int used=0;
            while(used<slice && current.getRemainingTime()>0) {
                current.setRemainingTime(current.getRemainingTime()-1);
                log(result,time,current.getPro(),"RUN",snapshot(tier1),snapshot2(tier2,time));
                time++; used++;
                while(next<all.size() && all.get(next).getArrivalTime()<=time) tier1.add(all.get(next++));
            }
            if(current.getRemainingTime()==0) {
                current.setFinishTime(time); current.calculateProcessTime();
                result.addCompletedProcess(current); completed++;
            } else if(fromTier1) {
                current.setCurrentTier(2); current.setWaitStartTime2(time); tier2.add(current);
                log(result,time,"-","DEMOTE "+current.getPro()+" to Tier 2",snapshot(tier1),snapshot2(tier2,time));
            } else {
                // Tier 2 is non-preemptive; this branch is defensive only.
                tier2.add(current);
            }
            previous=current;
        }
        result.computeAverages();
        return result;
    }
    private Process selectTier2(List<Process> q,int time) {
        return q.stream().min(Comparator.comparingInt((Process p)->p.getEffectivePriority(time,agingInterval))
                .thenComparingInt(Process::getWaitStartTime2).thenComparing(Process::getPro)).orElseThrow();
    }
    private String snapshot(Queue<Process> q) {
        if(q.isEmpty()) return "Tier 1: [Empty]";
        StringJoiner j=new StringJoiner(", ","Tier 1: [","]");
        for(Process p:q) j.add(p.getPro()+" (remaining: "+p.getRemainingTime()+", Priority: "+p.getInitialPriority()+")");
        return j.toString();
    }
    private String snapshot2(List<Process> q,int time) {
        if(q.isEmpty()) return "Tier 2: [Empty]";
        StringJoiner j=new StringJoiner(", ","Tier 2: [","]");
        for(Process p:q) j.add(p.getPro()+" (remaining: "+p.getRemainingTime()+", Priority: "+p.getEffectivePriority(time,agingInterval)+")");
        return j.toString();
    }
    private void log(SimulationResult r,int t,String id,String event,String t1,String t2) {
        r.addLog(new TimeStepLog(t,id,event,t1,t2));
    }
}
