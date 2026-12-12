package laba09.exservices;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse2 {
    public final Queue<Order2> orderQueue = new LinkedList<>();
    private final int CAPACITY = 5;
    
    //пул потоков для обработки заказов 
    private final ExecutorService processingExecutor;

    public ShoeWarehouse2(int consumersCount) {
        this.processingExecutor = Executors.newFixedThreadPool(consumersCount);
    }

    public synchronized void receiveOrder(Order2 order) {
        while (orderQueue.size() >= CAPACITY) {
            try {
                System.out.println("Storage is full. The producer is waiting...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        orderQueue.add(order);
        System.out.println("The producer add " + order + "At the storage: " + orderQueue.size());
        notifyAll();
    }

    public synchronized Order2 fulfillOrder() {
        while (orderQueue.isEmpty()) {
            try {
                System.out.println("Storage is empty. The consumer is waiting...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        Order2 order = orderQueue.poll();
        System.out.println("The consumer picked up: " + order + "At the storage: " + orderQueue.size());
        notifyAll();
        return order;
    }

    public void submitConsumerTask() {
        processingExecutor.submit(this::fulfillOrder);
    }

    //корректное завершение пула
    public void shutdown() {
        processingExecutor.shutdown();
        try {
           
            if (!processingExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                processingExecutor.shutdownNow(); //принудительно
            }
        } catch (InterruptedException e) {
            processingExecutor.shutdownNow();
        }
    }
}