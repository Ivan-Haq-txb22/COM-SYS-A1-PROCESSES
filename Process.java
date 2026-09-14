import java.lang.Math;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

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

            processes[i] = new Process(i, arrivals, serviceTime);

        }

        return processes;
    }

    public static void FIFO(Process[] processes)
    {
        Queue<Process> readyQueue = new LinkedList<>();

        int currentTime = 0;
        int nextProcess = 0;

        while (nextProcess < processes.length || !readyQueue.isEmpty())
        {
            while (nextProcess < processes.length && processes[nextProcess].getArrivalTime() <= currentTime)
            {
                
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

