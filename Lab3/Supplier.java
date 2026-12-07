import java.util.Map;

public final class Supplier {
    private final Stock stock = new Stock();

    public Supplier(Map<Product, Integer> initialStock) {
        stock.add(initialStock);
    }

    public Map<Product, Integer> supply(Map<Product, Integer> requested) {
        return stock.takeAvailable(requested);
    }
}
