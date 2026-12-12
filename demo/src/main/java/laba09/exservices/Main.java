package laba09.exservices;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        int totalOrders = 15;
        int ordersPerConsumer = 5;
        int consumersCount = totalOrders / ordersPerConsumer; 

        //создаем склад. внутри создастся пул для потребителей
        ShoeWarehouse2 warehouse = new ShoeWarehouse2(consumersCount);


        //достаточно 1 потока для производителей, так как он у нас один
        ExecutorService producerExecutor = Executors.newSingleThreadExecutor();

        System.out.println("Starting storage (ExecutorService)---------------");


        producerExecutor.submit(() -> {
            for (int i = 1; i <= totalOrders; i++) {
                String type = (i % 2 == 0) ? "Sneakers" : "Boots";
                Order2 order = new Order2(i, type, 10);
                warehouse.receiveOrder(order);
                try { Thread.sleep(50); } catch (InterruptedException e) {}
            }
        });

        for (int i = 0; i < consumersCount; i++) {
            //каждый потребитель отправляет 5 задач (по одному заказу на задачу)
            for (int j = 0; j < ordersPerConsumer; j++) {
                warehouse.submitConsumerTask();
                

                try { 
                    Thread.sleep(10); 
                } catch (InterruptedException e) {}
            }
        }


        producerExecutor.shutdown();
        try {
            producerExecutor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try {
            //даем время, чтобы потребители доработали
            Thread.sleep(1000); 
        } catch (InterruptedException e) {}

        warehouse.shutdown();

        System.out.println("All orders have been processed. The warehouse is closed");
    }
}