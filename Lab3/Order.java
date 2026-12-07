import java.util.Map;

public final class Order {
    public enum Status {
        WAITING_FOR_PICKER, PICKING, WAITING_FOR_COURIER, IN_DELIVERY, DELIVERED, OUT_OF_STOCK
    }

    private final User customer;
    private final Map<Product, Integer> items;
    private Status status;
    private Picker picker;
    private Courier courier;
    private Double deliveredAt;

    Order(User customer, Map<Product, Integer> items) {
        this.customer = customer;
        this.items = Map.copyOf(items);
        status = items.isEmpty() ? Status.OUT_OF_STOCK : Status.WAITING_FOR_PICKER;
    }

    public User getCustomer() {
        return customer;
    }

    public Map<Product, Integer> getItems() {
        return items;
    }

    public Status getStatus() {
        return status;
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public Double getDeliveredAt() {
        return deliveredAt;
    }

    void startPicking(Picker picker) {
        this.picker = picker;
        status = Status.PICKING;
    }

    void finishPicking() {
        status = Status.WAITING_FOR_COURIER;
    }

    void startDelivery(Courier courier) {
        this.courier = courier;
        status = Status.IN_DELIVERY;
    }

    void markDelivered(double time) {
        deliveredAt = time;
        status = Status.DELIVERED;
    }
}
