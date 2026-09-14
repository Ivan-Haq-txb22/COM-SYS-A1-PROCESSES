import java.lang.Math;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Process
{
    private int pid;
    private int arrival_time;
    private int service_time;
    private String state = "NEW";
    private int start_time = -1;
    private int end_time = -1;

    public Process(int pid, int arrival_time, int service_time)
    {
        this.pid = pid;
        this.arrival_time = arrival_time;
        this.service_time = service_time;
    }

    public int getPid()
    {
        return this.pid;
    }

    public int getArrivalTime()
    {
        return this.arrival_time;
    }

    public int getServiceTime()
    {
        return this.service_time;
    }

    public String getState()
    {
        return this.state;
    }

    public int getStartTime()
    {
        return this.start_time;
    }

    public int getEndTime()
    {
        return this.end_time;
    }

    public void setState(String state)
    {
        this.state = state;
    }

    public void setStartTime(int start_time)
    {
        this.start_time = start_time;
    }

    public void setEndTime(int end_time)
    {
        this.end_time = end_time;
    }

    public static Process[] generate_process(int count)
    {
        Process[] processes = new Process[count];
        Random rand = new Random();

        int arrivals = 0;

        for (int i = 0; i < count; i++)
        {
            double newArrive = rand.nextDouble();
            int betweenArrive = (int)Math.ceil(-Math.log(newArrive)/.002);
            arrivals += betweenArrive;

            double newService = rand.nextDouble();
            int serviceTime = (int)Math.ceil(-1000.0 * Math.log(newService));

            processes[i] = new Process(i + 1, arrivals, serviceTime);

        }

        return processes;
    }

    public static ArrayList<CPURecord> FIFO(Process[] processes)
    {
        Queue<Process> readyQueue = new LinkedList<>();
        ArrayList<CPURecord> CPUTrace = new ArrayList<>();

        int currentTime = 0;
        int nextProcess = 0;

        Process currentProcess = null;
        int remainingService = 0;

        while (nextProcess < processes.length || !readyQueue.isEmpty() || currentProcess != null)
        {
            while (nextProcess < processes.length && processes[nextProcess].getArrivalTime() <= currentTime)
            {
                Process ToQueue = processes[nextProcess];
                ToQueue.setState("READY");
                readyQueue.add(ToQueue);

                nextProcess++;
            }
        

            if (currentProcess == null)
            {
                if (readyQueue.isEmpty())
                {
                    CPUTrace.add(new CPURecord(currentTime, "IDLE",-1));
                    currentTime++;
                    continue;
                }

                currentProcess = readyQueue.remove();
                currentProcess.setState("RUNNING");
                currentProcess.setStartTime(currentTime);

                remainingService = currentProcess.getServiceTime();
            }

            CPUTrace.add(new CPURecord(currentTime, "BUSY", currentProcess.getPid()));

            remainingService--;
            currentTime++;

            if (remainingService == 0){
                currentProcess.setEndTime(currentTime);
                currentProcess.setState("TERMINATED");
                currentProcess = null;
            }
        }
        return CPUTrace;
    }

    public static void printResults(Process[] processes, ArrayList<CPURecord> cpuTrace)
    {

        try (PrintWriter processFile = new PrintWriter(new FileWriter("processes.dat")))
        {
            processFile.println("process_id | arrival_time | requested_service_time");
            for (Process p : processes)
                {
                    processFile.printf("%-10d | %-12d | %d%n", p.getPid(), p.getArrivalTime(), p.getServiceTime());
                }
        } 
        catch (IOException e) 
        {
            System.out.println("Error writing to processes.dat");
        }

        try (PrintWriter timeFile = new PrintWriter(new FileWriter("times.dat")))
        {
            timeFile.println("Time (in ms) | CPU Status | PID");
            if (!cpuTrace.isEmpty()) 
            {
                int rangeStart = cpuTrace.get(0).getTime();
                String currentStatus = cpuTrace.get(0).getStatus();
                int currentPid = cpuTrace.get(0).getPid();
                
                for (int i = 1; i < cpuTrace.size(); i++) 
                {
                    CPURecord record = cpuTrace.get(i);

                    if (!record.getStatus().equals(currentStatus) || record.getPid() != currentPid) 
                    {
                   
                        timeFile.printf("[%4d,%5d) | %-10s | ",rangeStart,record.getTime(),currentStatus);
                        if (currentPid != -1) 
                        {
                            timeFile.println(currentPid);
                        } 
                        else
                        {
                            timeFile.println();
                        }
                        rangeStart = record.getTime();
                        currentStatus = record.getStatus();
                        currentPid = record.getPid();
                    }
                }   
                int finalTime = cpuTrace.get(cpuTrace.size() - 1).getTime() + 1;
                timeFile.printf("[%4d,%5d) | %-10s | ",rangeStart,finalTime,currentStatus);
                if (currentPid != -1)
                {
                    timeFile.println(currentPid);
                } 
                else 
                {
                    timeFile.println();
                }
            }
        } 
        catch (IOException e)
        {
            System.out.println("Error writing to times.dat");
        }

        try (PrintWriter statisticsFile = new PrintWriter(new FileWriter("statistics.dat")))
        {
            int lastArrivalTime = processes[processes.length - 1].getArrivalTime();
            int totalCompleteTime = processes[processes.length - 1].getEndTime();
            long totalServiceTime = 0;
            double totalTurnaroundTime = 0;
            double totalWaitingTime = 0;
            for (Process p : processes) 
            {
                totalServiceTime += p.getServiceTime();
                totalTurnaroundTime += p.getEndTime() - p.getArrivalTime();
                totalWaitingTime += p.getStartTime() - p.getArrivalTime();
            }

            double averageArrivalRate = 1000.0 / (lastArrivalTime / 1000.0);
            double averageServiceTime = (totalServiceTime / 1000.0) / processes.length;
            double averageTurnaroundTime = totalTurnaroundTime / processes.length;
            double averageWaitingTime = totalWaitingTime / processes.length;
            double cpuUtilization = (totalServiceTime / (double) totalCompleteTime) * 100.0;
            double throughput = processes.length / (totalCompleteTime / 1000.0);

            statisticsFile.println("**Generation Statistics**");
            statisticsFile.println();
            statisticsFile.println("Statistics                    | Results");
            statisticsFile.println("------------------------------|-----------------");
            statisticsFile.printf("Expected Average Arrival Rate | " + "2.0 processes per second%n");
            statisticsFile.printf("Computed Average Arrival Rate | " + "%.2f processes per second%n", averageArrivalRate);
            statisticsFile.printf("Expected Average Service Time | " + "1.0 second%n");
            statisticsFile.printf("Computed Average Service Time | " + "%.2f seconds%n", averageServiceTime);
            statisticsFile.println();
            statisticsFile.println("**Simulation Statistics**");
            statisticsFile.println();
            statisticsFile.println("Statistics                    | Results");
            statisticsFile.println("------------------------------|-----------------");
            statisticsFile.printf("Total Complete Time           | " + "%dms%n", totalCompleteTime);
            statisticsFile.printf("Average Turnaround Time       | " + "%.2fms%n", averageTurnaroundTime);
            statisticsFile.printf("Average Waiting Time          | " + "%.2fms%n", averageWaitingTime);
            statisticsFile.printf("Overall CPU utilization       | " + "%.2f%%%n", cpuUtilization);
            statisticsFile.printf("Overall System Throughput     | " + "%.2f processes/sec%n", throughput);
        } 
        catch (IOException e) 
        {
            System.out.println("Error writing to statistics.dat");
        }
    }


    public static void main(String [] args)
    {
        int count = 1000;
        Process[] processes = generate_process(count);
        ArrayList<CPURecord> CPUTrace = FIFO(processes);
        printResults(processes, CPUTrace);
    }
}

class CPURecord {
    private int time;
    private String status = "IDLE";
    private int pid;

    public CPURecord(int time, String status, int pid)
    {
        this.time = time;
        this.status = status;
        this.pid = pid;
    }

    public int getTime()
    {
        return time;
    }

    public String getStatus()
    {
        return status;
    }

    public int getPid()
    {
        return pid;
    }
}