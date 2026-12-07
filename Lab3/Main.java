import java.util.Map;

public class Main {
    public static void main(String[] args) {
        if (!Main.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Запустите программу с флагом -ea");
        }
        checkOrderFlow();
        checkShiftBoundary();
        System.out.println("Все проверки первой части пройдены.");
        System.out.println();
        showDelivery();
    }

    private static void showDelivery() {
        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        Product apples = new Product(3, "Яблоки");
        Warehouse warehouse = new Warehouse(new Location(1, 1));
        warehouse.restock(new Supplier(Map.of(milk, 5, bread, 3)), Map.of(milk, 5, bread, 3));
        System.out.printf("Поставщик пополнил склад: молоко — %d шт., хлеб — %d шт.%n",
                warehouse.stockOf(milk), warehouse.stockOf(bread));

        Picker picker = new Picker("Иван");
        Courier courier = new Courier("Олег");
        picker.startShift(warehouse, 1);
        courier.startShift(warehouse, 1);
        User user = warehouse.registerUser("Анна", new Location(4, 5));
        Map<Product, Integer> requested = Map.of(milk, 2, bread, 1, apples, 1);
        Order order = user.placeOrder(warehouse, requested);
        System.out.printf("%s оформила заказ. В заказе:%n", user.getName());
        order.getItems().forEach((product, quantity) ->
                System.out.printf("  %s — %d шт.%n", product.name(), quantity));
        requested.keySet().stream()
                .filter(product -> !order.getItems().containsKey(product))
                .forEach(product -> System.out.printf("Нет на складе: %s.%n", product.name()));
        System.out.printf("[%.0f с] Кладовщик %s начал сборку.%n",
                warehouse.getTime(), order.getPicker().getName());

        warehouse.advance(90);
        System.out.printf("[%.0f с] Курьер %s забрал заказ со склада.%n",
                warehouse.getTime(), order.getCourier().getName());
        warehouse.advance(270);
        System.out.printf("[%.0f с] Заказ доставлен клиенту.%n", order.getDeliveredAt());
        warehouse.advance(3240);
        System.out.printf("[%.0f с] Смены закончились. %s получил %.0f руб., %s получил %.0f руб.%n",
                warehouse.getTime(), picker.getName(), picker.getEarnings(),
                courier.getName(), courier.getEarnings());
    }

    private static void checkOrderFlow() {
        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        Product apples = new Product(3, "Яблоки");
        Supplier supplier = new Supplier(Map.of(milk, 6, bread, 2));
        Warehouse warehouse = new Warehouse(new Location(1, 1));
        Map<Product, Integer> supplied = warehouse.restock(supplier, Map.of(milk, 8, bread, 2, apples, 1));
        assert supplied.equals(Map.of(milk, 6, bread, 2));
        Map<Product, Integer> secondSupply = warehouse.restock(supplier, Map.of(milk, 1));
        assert secondSupply.isEmpty();

        User user = warehouse.registerUser("Анна", new Location(4, 5));
        Picker picker = new Picker("Иван");
        Courier courier = new Courier("Олег");
        Order first = user.placeOrder(warehouse, Map.of(milk, 3, bread, 1, apples, 1));
        Order second = user.placeOrder(warehouse, Map.of(milk, 5));
        Order unavailable = user.placeOrder(warehouse, Map.of(apples, 1));
        assert first.getItems().equals(Map.of(milk, 3, bread, 1));
        assert second.getItems().equals(Map.of(milk, 3));
        assert unavailable.getStatus() == Order.Status.OUT_OF_STOCK;
        assert warehouse.stockOf(milk) == 0;
        assert warehouse.stockOf(bread) == 1;
        assert first.getStatus() == Order.Status.WAITING_FOR_PICKER;

        picker.startShift(warehouse, 1);
        courier.startShift(warehouse, 1);
        assert first.getPicker() == picker;
        assert second.getStatus() == Order.Status.WAITING_FOR_PICKER;

        warehouse.advance(89);
        assert first.getStatus() == Order.Status.PICKING;
        assert first.getCourier() == null;
        warehouse.advance(1);
        assert first.getStatus() == Order.Status.IN_DELIVERY;
        assert first.getCourier() == courier;
        assert second.getStatus() == Order.Status.PICKING;

        warehouse.advance(45);
        assert second.getStatus() == Order.Status.WAITING_FOR_COURIER;
        warehouse.advance(224);
        assert first.getStatus() == Order.Status.IN_DELIVERY;
        warehouse.advance(1);
        assert first.getStatus() == Order.Status.DELIVERED;
        assert first.getDeliveredAt() == 360;

        warehouse.advance(149);
        assert second.getStatus() == Order.Status.WAITING_FOR_COURIER;
        warehouse.advance(1);
        assert second.getStatus() == Order.Status.IN_DELIVERY;
        assert second.getCourier() == courier;
        warehouse.advance(270);
        assert second.getStatus() == Order.Status.DELIVERED;
        assert second.getDeliveredAt() == 780;
    }

    private static void checkShiftBoundary() {
        Warehouse warehouse = new Warehouse(new Location(1, 1));
        Product bread = new Product(1, "Хлеб");
        warehouse.restock(new Supplier(Map.of(bread, 1)), Map.of(bread, 1));
        User user = warehouse.registerUser("Мария", new Location(1, 1));
        Picker picker = new Picker("Дарья");
        Courier courier = new Courier("Павел");
        picker.startShift(warehouse, 1);
        courier.startShift(warehouse, 45.0 / 3600);
        Order order = user.placeOrder(warehouse, Map.of(bread, 1));

        warehouse.advance(44);
        assert courier.getEarnings() == 0;
        warehouse.advance(1);
        assert courier.getEarnings() == 3.75;
        assert order.getStatus() == Order.Status.WAITING_FOR_COURIER;
        assert order.getCourier() == null;

        courier.startShift(warehouse, 2);
        assert order.getStatus() == Order.Status.IN_DELIVERY;
        warehouse.advance(120);
        assert order.getStatus() == Order.Status.DELIVERED;
        assert order.getDeliveredAt() == 165;
        warehouse.advance(3435);
        assert picker.getEarnings() == 300;
        assert courier.getEarnings() == 3.75;
        warehouse.advance(3645);
        assert courier.getEarnings() == 603.75;
    }
}
