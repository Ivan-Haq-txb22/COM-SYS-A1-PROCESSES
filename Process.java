import java.lang.Math;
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

    public static Process[] generate_process()
    {
        Process[] processes = {};

        return processes;
    }

    public static void FIFO(Process[] processes)
    {

    }

    public static void main(String [] args)
    {
        Process[] processes = generate_process();
        FIFO(processes);
    }
}

