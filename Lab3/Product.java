import java.util.Objects;

public record Product(int id, String name) {
    public Product {
        Objects.requireNonNull(name);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Product product && id == product.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
