public final class Courier extends Worker {
    private static final int SECONDS_PER_DISTANCE_UNIT = 30;
    private static final int EXIT_SECONDS = 60;
    private static final int HANDOFF_SECONDS = 60;

    public Courier(String name) {
        super(name);
    }

    @Override
    void processOrder(Warehouse warehouse, Order order) {
        order.startDelivery(this);
        double distance = warehouse.getLocation().distanceTo(order.getCustomer().getAddress());
        double travelTime = distance * SECONDS_PER_DISTANCE_UNIT;
        double deliveryTime = EXIT_SECONDS + travelTime + HANDOFF_SECONDS;
        warehouse.schedule(deliveryTime, () -> order.markDelivered(warehouse.getTime()));
        warehouse.schedule(deliveryTime + travelTime, this::release);
    }
}
