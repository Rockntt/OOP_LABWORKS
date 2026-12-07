import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

final class Stock {
    private final Map<Product, Integer> quantities = new HashMap<>();

    int quantityOf(Product product) {
        return quantities.getOrDefault(product, 0);
    }

    void add(Map<Product, Integer> items) {
        validate(items);
        items.forEach((product, quantity) -> quantities.merge(product, quantity, Integer::sum));
    }

    Map<Product, Integer> takeAvailable(Map<Product, Integer> requested) {
        validate(requested);
        Map<Product, Integer> taken = new HashMap<>();
        requested.forEach((product, quantity) -> {
            int available = quantityOf(product);
            int amount = Math.min(quantity, available);
            if (amount > 0) {
                taken.put(product, amount);
                quantities.put(product, available - amount);
            }
        });
        return Map.copyOf(taken);
    }

    private static void validate(Map<Product, Integer> items) {
        items.forEach((product, quantity) -> {
            Objects.requireNonNull(product);
            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Количество товара должно быть положительным");
            }
        });
    }
}
