import java.util.LinkedHashMap;
import java.util.Map;

public class Task2 {
    public static void main(String[] args) {
        Time.reset(15 * 3600);

        Hub center = new Hub("Центральная", new GeoPoint(50, 50), 8, 22);
        Hub north = new Hub("Северная", new GeoPoint(10, 90), 9, 18);
        Hub east = new Hub("Восточная", new GeoPoint(90, 10), 6, 12);

        DeliveryNetwork network = new DeliveryNetwork();
        network.add(center);
        network.add(north);
        network.add(east);

        Item aspirin = new Item(1, "Аспирин", 250);
        Item bandage = new Item(2, "Бинт", 80);
        Item vitamins = new Item(3, "Витамины", 600);
        Item mask = new Item(4, "Маска", 30);

        Supplier base = new Supplier("ФармОпт");
        base.load(aspirin, 100);
        base.load(bandage, 80);
        base.load(vitamins, 10);
        base.load(mask, 4);
        center.replenishFrom(base, demand(aspirin, 30, bandage, 20, vitamins, 5));
        north.replenishFrom(base, demand(aspirin, 20, bandage, 10, mask, 4));
        east.replenishFrom(base, demand(aspirin, 10));

        Supplier smallBase = new Supplier("МедПоставка");
        smallBase.load(vitamins, 3);
        center.replenishFrom(smallBase, demand(vitamins, 10));
        assert center.stockOf(vitamins) == 8;
        assert smallBase.stockOf(vitamins) == 0;

        Assembler centerAssembler = new Assembler("Антон");
        Courier reliable = new Courier("Вера", 0.0);
        Courier unreliable = new Courier("Гоша", 1.0);
        center.hire(centerAssembler);
        center.hire(reliable);
        center.hire(unreliable);

        Assembler northAssembler = new Assembler("Нина");
        Courier northCourier = new Courier("Пётр");
        north.hire(northAssembler);
        north.hire(northCourier);

        Assembler eastAssembler = new Assembler("Олег");
        Courier eastCourier = new Courier("Игорь");
        east.hire(eastAssembler);
        east.hire(eastCourier);

        for (Staff worker : new Staff[]{
                centerAssembler, reliable, unreliable,
                northAssembler, northCourier,
                eastAssembler, eastCourier}) {
            worker.startShift(6);
        }

        Client client = new Client("Дарья", new GeoPoint(53, 54));
        Map<Item, Integer> mixed = demand(aspirin, 1, mask, 1);

        assert center.isOpen();
        assert north.isOpen();
        assert !east.isOpen();
        assert center.hasFreeCrew();
        assert north.hasFreeCrew();
        assert east.hasFreeCrew();

        long centerEstimate = center.estimateSeconds(client, mixed);
        long northEstimate = north.estimateSeconds(client, mixed);
        assert centerEstimate == 45 * 2 + 60 + 5 * 30 + 60;
        assert centerEstimate < northEstimate;

        Hub best = network.fastestHub(client, mixed);
        assert best == center;
        System.out.println("лучший склад: " + best.getName()
                + ", ожидаемое время ~" + centerEstimate + " секунд");

        int aspirinBefore = center.stockOf(aspirin);

        Order refused = center.placeOrder(client, mixed, false);
        Order withoutMask = center.placeOrder(client, mixed, true);
        assert refused.getState() == Order.State.DECLINED;
        assert center.stockOf(aspirin) == aspirinBefore - 1;
        assert withoutMask.getState() == Order.State.PLACED;
        assert withoutMask.lineCount() == 1;
        assert withoutMask.getLines().get(aspirin) == 1;
        assert withoutMask.getLines().get(mask) == null;

        try {
            east.placeOrder(client, demand(aspirin, 1), true);
            assert false;
        } catch (IllegalStateException expected) {
        }

        center.assignAssembler(withoutMask);
        long assemblyTime = centerAssembler.pack(withoutMask);
        assert assemblyTime == 45;
        assert withoutMask.getState() == Order.State.PACKED;

        Courier firstCourier = center.assignCourier(withoutMask);
        assert firstCourier == reliable;
        long timeBeforeDelivery = Time.now();
        boolean firstAttempt = firstCourier.deliver(withoutMask, center.getLocation());
        long deliveryTime = Time.now() - timeBeforeDelivery;
        assert firstAttempt;
        assert deliveryTime == 60 + 5 * 30 + 60;
        assert withoutMask.getState() == Order.State.DELIVERED;
        assert !firstCourier.isReady();

        Order secondOrder = center.placeOrder(client, demand(aspirin, 1), true);
        center.assignAssembler(secondOrder);
        long secondAssemblyTime = centerAssembler.pack(secondOrder);
        assert secondAssemblyTime == 45;
        assert secondOrder.getState() == Order.State.PACKED;

        Courier noShowCourier = center.assignCourier(secondOrder);
        assert noShowCourier == unreliable;
        boolean noShow = noShowCourier.deliver(secondOrder, center.getLocation());
        assert !noShow;
        assert secondOrder.getState() == Order.State.PACKED;
        assert secondOrder.getCourier() == null;
        assert unreliable.getEarned() == -200;
        assert unreliable.isReady();

        reliable.returnToWarehouse();
        assert reliable.isReady();

        Courier retryCourier = center.assignCourier(secondOrder);
        assert retryCourier == reliable;
        long timeBeforeRetry = Time.now();
        boolean retry = retryCourier.deliver(secondOrder, center.getLocation());
        long retryDeliveryTime = Time.now() - timeBeforeRetry;
        assert retry;
        assert retryDeliveryTime == 60 + 5 * 30 + 60;
        assert secondOrder.getState() == Order.State.DELIVERED;

        retryCourier.returnToWarehouse();
        unreliable.returnToWarehouse();
        assert retryCourier.isReady();
        assert unreliable.isReady();

        for (Staff worker : new Staff[]{
                centerAssembler, reliable, unreliable,
                northAssembler, northCourier,
                eastAssembler, eastCourier}) {
            worker.finishShift();
        }

        assert centerAssembler.getEarned() == 1800;
        assert unreliable.getEarned() == 1600;
        assert reliable.getEarned() == 1800;
        assert northAssembler.getEarned() == 1800;
        assert eastCourier.getEarned() == 1800;

        System.out.println("отказ от заказа: " + refused);
        System.out.println(withoutMask + ": сборка " + assemblyTime
                + " сек, доставка " + deliveryTime + " сек");
        System.out.println(secondOrder + ": сборка " + secondAssemblyTime
                + " сек, доставка " + retryDeliveryTime + " сек");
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
