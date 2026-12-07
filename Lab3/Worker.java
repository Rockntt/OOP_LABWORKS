import java.util.Objects;

public abstract sealed class Worker permits Picker, Courier {
    private static final int HOURLY_RATE = 300;
    private static final int SECONDS_PER_HOUR = 3600;

    private final String name;
    private Warehouse warehouse;
    private double shiftEnd;
    private double earnings;
    private boolean busy;

    protected Worker(String name) {
        this.name = Objects.requireNonNull(name);
    }

    public final String getName() {
        return name;
    }

    public final double getEarnings() {
        return earnings;
    }

    public final void startShift(Warehouse warehouse, double hours) {
        warehouse.startShift(this, hours);
    }

    final double beginShift(Warehouse warehouse, double hours) {
        double duration = hours * SECONDS_PER_HOUR;
        double end = warehouse.getTime() + duration;
        if (hours <= 0 || !Double.isFinite(end) || end <= warehouse.getTime()) {
            throw new IllegalArgumentException("Продолжительность смены должна быть положительной и конечной");
        }
        if (this.warehouse != null && this.warehouse != warehouse) {
            throw new IllegalStateException("Работник уже закреплён за складом");
        }
        if (warehouse.getTime() < shiftEnd) {
            throw new IllegalStateException("Текущая смена ещё не закончилась");
        }
        this.warehouse = warehouse;
        shiftEnd = end;
        return duration;
    }

    final void payShift(double hours) {
        earnings += hours * HOURLY_RATE;
    }

    final boolean isAvailable(double time) {
        return time < shiftEnd && !busy;
    }

    final void takeOrder(Warehouse warehouse, Order order) {
        busy = true;
        processOrder(warehouse, order);
    }

    final void release() {
        busy = false;
    }

    abstract void processOrder(Warehouse warehouse, Order order);
}
