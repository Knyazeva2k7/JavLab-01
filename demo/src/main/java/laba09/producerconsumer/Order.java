package laba09.producerconsumer;

public record Order (int id, String type, int quantity){
    @Override    
    public String toString(){
        return "Order №" + id +
         "[" + type + ", " + quantity + "]"; 
    }
}
