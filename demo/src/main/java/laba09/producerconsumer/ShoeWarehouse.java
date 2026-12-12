package laba09.producerconsumer;

import java.util.LinkedList;//класс, устроенный как связный список 
import java.util.Queue;//интерфейс, описывающий поведение сд по принципу FIFO

public class ShoeWarehouse {
    public final Queue<Order> orderQueue = new LinkedList<>();//создание очереди заказов, используя связный список 

    private final int CAPACITY = 5;
    // синхронайзд позволяет блокировать поток, пмогает от одновременного изменения
    public synchronized void receiveOrder (Order order){
        while (orderQueue.size() >= CAPACITY) {
            try {
                System.out.println("Storage is full. The producer is waiting...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("The producer was interrupted");
                return;
            }
        }

        orderQueue.add(order);
        System.out.println("The producer add " + order + ". At the storage: " + orderQueue.size());
        notifyAll();
    }

    public synchronized Order fulfillOrder() {
        while (orderQueue.isEmpty()){
            try {
                System.out.println("Storage is empty. The consumer is waiting...");
                wait();
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
                System.out.println("The consumer was interrupted");
                return null;
            }
        }
        Order order = orderQueue.poll();//первый элемент
        System.out.println("The consumer picked up: " + order + "At the storage: " + orderQueue.size());

        notifyAll();
        return order;
    }
}
