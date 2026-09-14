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

        for (int i = 1; i <= count; i++)
        {
            double newArrive = rand.nextDouble();
            int betweenArrive = (int)Math.ceil(-Math.log(newArrive)/.002);
            arrivals += betweenArrive;

            double newService = rand.nextDouble();
            int serviceTime = (int)Math.ceil(-1000.0 * Math.log(newService));

            processes[i] = new Process(i, arrivals, serviceTime);

        }

        return processes;
    }

    public static void FIFO(Process[] processes)
    {
        Queue<Process> readyQueue = new LinkedList<>();

        int currentTime = 0;
        int nextProcess = 0;

        Process currentProcess = null;
        int remainingService = 0;

        String CPU = "TDLE";
        int cpuPid = -1;

        while (nextProcess < processes.length || !readyQueue.isEmpty() || currentProcess != null)
        {
            while (nextProcess < processes.length && processes[nextProcess].getArrivalTime() <= currentTime)
            {
                Process toQueue = processes[nextProcess];
                toQueue.setState("READY");
                readyQueue.add(toQueue);

                nextProcess++;
            }

            if (currentProcess == null)
            {
                if (!readyQueue.isEmpty())
                {
                    currentProcess = readyQueue.remove();
                    currentProcess.setState("RUNNNING");
                    currentProcess.setStartTime(currentTime);

                    remainingService = currentProcess.getServiceTime();
                    CPU = "BUSY";
                    cpuPid = currentProcess.getPid();
                }
                else
                {
                    CPU = "IDLE";
                    cpuPid = -1;

                    currentTime++;
                    continue;
                }
            }

            remainingService--;
            currentTime++;

            if (remainingService == 0)
            {
                currentProcess.setEndTime(currentTime);
                currentProcess.setState("TERMINATED");
                currentProcess = null;

                CPU = "IDLE";
                cpuPid = -1;
            }
        }
    }


    public static void main(String [] args)
    {
        int count = 3;
        Process[] processes = generate_process(count);
        FIFO(processes);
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