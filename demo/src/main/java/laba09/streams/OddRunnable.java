package laba09.streams;

public class OddRunnable implements Runnable {
    @Override
    public void run(){
        System.out.println("OddRunnable: ");
        for (int i = 1; i <= 5; i++){
            int oddNum = (i * 2) - 1;
            System.out.println("Odd: " + oddNum);

            try{
                Thread.sleep(100);
            } catch (InterruptedException e){
                e.printStackTrace();
            }
        }
    }

}
