package laba09.streams;

public class EvenThread extends Thread{
    @Override
    public void run(){
        System.out.println("EvenThread: ");

        for (int i = 1; i <= 5; i++){
            int evenNum = i * 2;
            System.out.println("Even: " + evenNum);

            try {
                Thread.sleep(100);
            } catch (InterruptedException e){
                e.printStackTrace();
            }
        }
    }
}
