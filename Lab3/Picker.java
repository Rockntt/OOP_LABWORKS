public final class Picker extends Worker {
    private static final int SECONDS_PER_PRODUCT_ID = 45;

    public Picker(String name) {
        super(name);
    }

    @Override
    void processOrder(Warehouse warehouse, Order order) {
        order.startPicking(this);
        double duration = SECONDS_PER_PRODUCT_ID * (double) order.getItems().size();
        warehouse.schedule(duration, () -> warehouse.finishPicking(order, this));
    }
}
