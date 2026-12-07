public class Trousers {
    private String size;
    private String material;
    private int price;

    public Trousers(String size, String material, int price) {
        this.size = size;
        this.material = material;
        this.price = price;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public boolean fits(String requiredSize) {
        return requiredSize.equals(size);
    }

    public int priceFor(int quantity) {
        return price * quantity;
    }

    @Override
    public String toString() {
        return "Брюки, размер " + size + ", " + material + ", " + price + " руб.";
    }
}
