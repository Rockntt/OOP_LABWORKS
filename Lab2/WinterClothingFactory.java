public class WinterClothingFactory implements ClothingFactory {
    private String size;
    private int jacketPrice;
    private int trousersPrice;

    public WinterClothingFactory(String size, int jacketPrice, int trousersPrice) {
        this.size = size;
        this.jacketPrice = jacketPrice;
        this.trousersPrice = trousersPrice;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getJacketPrice() {
        return jacketPrice;
    }

    public void setJacketPrice(int jacketPrice) {
        this.jacketPrice = jacketPrice;
    }

    public int getTrousersPrice() {
        return trousersPrice;
    }

    public void setTrousersPrice(int trousersPrice) {
        this.trousersPrice = trousersPrice;
    }

    @Override
    public Jacket createJacket() {
        return new Jacket(size, "полиэстер с пуховым утеплителем", jacketPrice);
    }

    @Override
    public Trousers createTrousers() {
        return new Trousers(size, "шерсть", trousersPrice);
    }

    @Override
    public String toString() {
        return "Зимний комплект";
    }
}
