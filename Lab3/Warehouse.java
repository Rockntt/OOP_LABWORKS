import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

public final class Warehouse {
    private record Event(double time, long sequence, Runnable action) {}

    private final Location location;
    private final Stock stock = new Stock();
    private final Set<User> users = new HashSet<>();
    private final List<Worker> workers = new ArrayList<>();
    private final Queue<Order> waitingForPicking = new ArrayDeque<>();
    private final Queue<Order> waitingForDelivery = new ArrayDeque<>();
    private final PriorityQueue<Event> events = new PriorityQueue<>(
            Comparator.comparingDouble(Event::time).thenComparingLong(Event::sequence));
    private double time;
    private long nextSequence;

    public Warehouse(Location location) {
        this.location = Objects.requireNonNull(location);
    }

    public Location getLocation() {
        return location;
    }

    public double getTime() {
        return time;
    }

    public int stockOf(Product product) {
        return stock.quantityOf(product);
    }

    public Map<Product, Integer> restock(Supplier supplier, Map<Product, Integer> requested) {
        Map<Product, Integer> supplied = supplier.supply(requested);
        stock.add(supplied);
        return supplied;
    }

    public User registerUser(String name, Location address) {
        User user = new User(name, address);
        users.add(user);
        return user;
    }

    void startShift(Worker worker, double hours) {
        double duration = worker.beginShift(this, hours);
        if (!workers.contains(worker)) {
            workers.add(worker);
        }
        schedule(duration, () -> worker.payShift(hours));
        assignOrders();
    }

    Order acceptOrder(User user, Map<Product, Integer> requested) {
        if (!users.contains(user)) {
            throw new IllegalArgumentException("Пользователь не зарегистрирован на складе");
        }
        if (requested.isEmpty()) {
            throw new IllegalArgumentException("Заказ должен содержать хотя бы один товар");
        }
        Order order = new Order(user, stock.takeAvailable(requested));
        if (!order.getItems().isEmpty()) {
            waitingForPicking.add(order);
            assignOrders();
        }
        return order;
    }

    public void advance(double seconds) {
        double targetTime = time + seconds;
        if (seconds < 0 || !Double.isFinite(targetTime)) {
            throw new IllegalArgumentException("Шаг времени должен быть неотрицательным и конечным");
        }
        while (!events.isEmpty() && events.element().time() <= targetTime) {
            time = events.element().time();
            while (!events.isEmpty() && events.element().time() == time) {
                events.remove().action().run();
            }
            assignOrders();
        }
        time = targetTime;
    }

    void schedule(double delay, Runnable action) {
        events.add(new Event(time + delay, nextSequence++, action));
    }

    void finishPicking(Order order, Picker picker) {
        picker.release();
        order.finishPicking();
        waitingForDelivery.add(order);
    }

    private void assignOrders() {
        assignOrders(waitingForPicking, Picker.class);
        assignOrders(waitingForDelivery, Courier.class);
    }

    private void assignOrders(Queue<Order> orders, Class<? extends Worker> role) {
        for (Worker worker : workers) {
            if (orders.isEmpty()) {
                break;
            }
            if (role.isInstance(worker) && worker.isAvailable(time)) {
                worker.takeOrder(this, orders.remove());
            }
        }
    }
}
