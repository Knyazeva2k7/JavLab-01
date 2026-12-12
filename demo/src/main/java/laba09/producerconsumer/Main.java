package laba09.producerconsumer;

public class Main {
    public static void main (String[] args){
        ShoeWarehouse warehouse = new ShoeWarehouse();

        int totalOrders = 15;

        int ordersPerConsumer = 5;

        int consumersCount = totalOrders / ordersPerConsumer;


        Thread producer = new Thread(() -> {
            for (int i = 1; i <= totalOrders; i ++){
                String type = (i % 2 == 0) ? "Sneakers" : "Boots";
                Order order = new Order (i, type, 10);
                warehouse.receiveOrder(order);
            }
        }, "Producer"); 

        Thread[] consumers = new Thread[consumersCount];
        for (int i = 0; i < consumersCount; i++){
            consumers[i] = new Thread(() -> {
                 for (int j = 0; j < ordersPerConsumer; j++ ){
                    warehouse.fulfillOrder();

                    try{
                        Thread.sleep(200);
                    } catch (InterruptedException e) {}
                 }
            }, "Consumer-" + (i + 1));
        }

        System.out.println("Starting storage--------------");
        producer.start();

        for (Thread consumer : consumers){
            consumer.start();
        }

        try{
            producer.join();
            for (Thread consumer : consumers) {
                consumer.join();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        System.out.println("All orders have been processed. The warehouse is closed");
        
    }
}
