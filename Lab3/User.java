import java.util.Map;
import java.util.Objects;

public final class User {
    private final String name;
    private final Location address;

    User(String name, Location address) {
        this.name = Objects.requireNonNull(name);
        this.address = Objects.requireNonNull(address);
    }

    public String getName() {
        return name;
    }

    public Location getAddress() {
        return address;
    }

    public Order placeOrder(Warehouse warehouse, Map<Product, Integer> items) {
        return warehouse.acceptOrder(this, items);
    }
}
