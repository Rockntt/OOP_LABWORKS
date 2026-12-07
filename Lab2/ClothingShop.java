public class ClothingShop {
    private ClothingFactory[] factories;
    private String requiredSize;
    private int quantity;

    public ClothingShop(ClothingFactory[] factories, String requiredSize, int quantity) {
        this.factories = factories;
        this.requiredSize = requiredSize;
        this.quantity = quantity;
    }

    public ClothingFactory[] getFactories() {
        return factories;
    }

    public void setFactories(ClothingFactory[] factories) {
        this.factories = factories;
    }

    public String getRequiredSize() {
        return requiredSize;
    }

    public void setRequiredSize(String requiredSize) {
        this.requiredSize = requiredSize;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void showOutfits() {
        for (ClothingFactory factory : factories) {
            showOutfit(factory);
        }
    }

    private void showOutfit(ClothingFactory factory) {
        Jacket jacket = factory.createJacket();
        Trousers trousers = factory.createTrousers();

        System.out.println(factory);
        System.out.println(jacket);
        System.out.println(trousers);
        if (jacket.fits(requiredSize) && trousers.fits(requiredSize)) {
            int total = jacket.priceFor(quantity) + trousers.priceFor(quantity);
            System.out.printf("Комплектов — %d, общая стоимость — %d руб.%n", quantity, total);
        } else {
            System.out.println("Требуемый размер — " + requiredSize);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        ClothingFactory[] factories = {
            new SummerClothingFactory("M", 3500, 2500),
            new WinterClothingFactory("M", 8500, 4500)
        };
        new ClothingShop(factories, "M", 2).showOutfits();
    }
}
