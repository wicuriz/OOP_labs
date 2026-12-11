import java.util.LinkedHashMap;
import java.util.Map;

public class Task1 {
    public static void main(String[] args) {
        Time.reset(0);

        Hub hub = new Hub("Аптека «Здоровье»", new GeoPoint(20, 30));
        Item aspirin = new Item(1, "Аспирин", 250);
        Item bandage = new Item(2, "Бинт", 80);
        Item vitamins = new Item(3, "Витамины", 600);

        Supplier supplier = new Supplier("ФармОпт");
        supplier.load(aspirin, 20);
        supplier.load(bandage, 15);
        supplier.load(vitamins, 6);
        hub.replenishFrom(supplier, demand(aspirin, 15, bandage, 10, vitamins, 4));

        assert hub.stockOf(aspirin) == 15;
        assert hub.stockOf(bandage) == 10;
        assert hub.stockOf(vitamins) == 4;
        assert supplier.stockOf(aspirin) == 5;

        Assembler assembler = new Assembler("Ирина");
        Courier courier = new Courier("Максим");
        hub.hire(assembler);
        hub.hire(courier);
        assembler.startShift(8);
        courier.startShift(8);

        Client client = new Client("Ольга", new GeoPoint(24, 33));
        Order order = hub.placeOrder(client, demand(aspirin, 3, bandage, 2, vitamins, 1));

        assert order.getState() == Order.State.PLACED;
        assert order.lineCount() == 3;
        assert order.unitCount() == 6;
        assert hub.stockOf(aspirin) == 12;
        assert hub.stockOf(bandage) == 8;
        assert hub.stockOf(vitamins) == 3;

        Assembler assignedAssembler = hub.assignAssembler(order);
        long assemblyTime = assignedAssembler.pack(order);

        assert assignedAssembler == assembler;
        assert assemblyTime == 3 * 45;
        assert Time.now() == 135;
        assert order.getState() == Order.State.PACKED;

        Courier assignedCourier = hub.assignCourier(order);
        assert assignedCourier == courier;
        System.out.println(assignedAssembler + " и " + assignedCourier + " назначены на заказ");

        long timeBeforeDelivery = Time.now();
        boolean delivered = assignedCourier.deliver(order, hub.getLocation());
        long deliveryTime = Time.now() - timeBeforeDelivery;

        assert delivered;
        assert deliveryTime == 60 + 5 * 30 + 60;
        assert order.getState() == Order.State.DELIVERED;

        assert !assignedCourier.isReady();
        assignedCourier.returnToWarehouse();
        assert Time.now() == 555;
        assert assignedCourier.isReady();

        assignedAssembler.finishShift();
        assignedCourier.finishShift();
        assert assignedAssembler.getEarned() == 2400;
        assert assignedCourier.getEarned() == 2400;

        assignedAssembler.startShift(4);
        assert assignedAssembler.isOnDuty();

        System.out.println(order + ": сборка " + assemblyTime
                + " сек, доставка " + deliveryTime + " сек");
        System.out.println("все проверки прошли");
    }

    private static Map<Item, Integer> demand(Item item, int amount) {
        Map<Item, Integer> request = new LinkedHashMap<>();
        request.put(item, amount);
        return request;
    }

    private static Map<Item, Integer> demand(Item first, int firstAmount,
                                             Item second, int secondAmount) {
        Map<Item, Integer> request = demand(first, firstAmount);
        request.put(second, secondAmount);
        return request;
    }

    private static Map<Item, Integer> demand(Item first, int firstAmount,
                                             Item second, int secondAmount,
                                             Item third, int thirdAmount) {
        Map<Item, Integer> request = demand(first, firstAmount, second, secondAmount);
        request.put(third, thirdAmount);
        return request;
    }
}
