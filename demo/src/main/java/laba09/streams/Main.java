package laba09.streams;

public class Main {
    public static void main(String[] args){
        System.out.println("ex. 1----------------------------");

        Thread evenThread = new EvenThread();

        Runnable oddTask = new OddRunnable();
        Thread oddThread = new Thread(oddTask);

        evenThread.start();
        oddThread.start();

        
    }
}
