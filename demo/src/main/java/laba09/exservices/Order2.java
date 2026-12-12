package laba09.exservices;

public record Order2 (int id, String type, int quantity) {
    @Override
    public String toString() {
        return "Order №" + id + " [" + type + ", " + quantity + "]";
    }
}
