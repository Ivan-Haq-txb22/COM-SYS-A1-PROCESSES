import java.lang.Math;
import java.util.Random;

public class Process
{
    int pid;
    int arrival_time;
    int service_time;
    String state = "NEW";
    static int start_time;
    static int end_time;

    public Process(int pid, int arrival_time, int service_time)
    {
        this.pid = pid;
        this.arrival_time = arrival_time;
        this.service_time = service_time;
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

