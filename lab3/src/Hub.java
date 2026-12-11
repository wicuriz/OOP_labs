import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public final class Hub {
    private final String name;
    private final GeoPoint location;
    private final int opensAtHour;
    private final int closesAtHour;
    private final Map<Item, Integer> stock = new LinkedHashMap<>();
    private final List<Staff> staff = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    public Hub(String name, GeoPoint location) {
        this(name, location, 0, 24);
    }

    public Hub(String name, GeoPoint location, int opensAtHour, int closesAtHour) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("название склада не может быть пустым");
        }
        if (opensAtHour < 0 || opensAtHour > 24 || closesAtHour < 0 || closesAtHour > 24) {
            throw new IllegalArgumentException("часы работы должны быть в диапазоне 0..24");
        }
        if (opensAtHour >= closesAtHour) {
            throw new IllegalArgumentException("склад должен закрываться позже, чем открываться");
        }
        this.name = name;
        this.location = Objects.requireNonNull(location, "координаты склада не заданы");
        this.opensAtHour = opensAtHour;
        this.closesAtHour = closesAtHour;
    }

    public String getName() {
        return name;
    }

    public GeoPoint getLocation() {
        return location;
    }

    public int getOpensAtHour() {
        return opensAtHour;
    }

    public int getClosesAtHour() {
        return closesAtHour;
    }

    public void hire(Staff worker) {
        staff.add(Objects.requireNonNull(worker, "работник не задан"));
    }


    void receive(Item item, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("количество должно быть положительным");
        }
        stock.merge(item, amount, Integer::sum);
    }

    public int stockOf(Item item) {
        return stock.getOrDefault(item, 0);
    }

    public Map<Item, Integer> stockSnapshot() {
        return Collections.unmodifiableMap(stock);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public boolean isOpen() {
        int hour = Time.hour();
        return hour >= opensAtHour && hour < closesAtHour;
    }

    public boolean hasAnyRequestedItem(Map<Item, Integer> request) {
        for (Item item : request.keySet()) {
            if (stockOf(item) > 0) {
                return true;
            }
        }
        return false;
    }


    public boolean hasFreeCrew() {
        boolean assemblerFound = false;
        boolean courierFound = false;
        for (Staff worker : staff) {
            if (worker instanceof Assembler assembler && assembler.isOnDuty() && !assembler.isBusy()) {
                assemblerFound = true;
            }
            if (worker instanceof Courier courier && courier.isReady()) {
                courierFound = true;
            }
        }
        return assemblerFound && courierFound;
    }

    public void replenishFrom(Supplier supplier, Map<Item, Integer> request) {
        supplier.shipTo(this, request);
    }


    public Order placeOrder(Client client, Map<Item, Integer> request, boolean acceptPartial) {
        Objects.requireNonNull(client, "клиент не задан");
        if (!isOpen()) {
            throw new IllegalStateException(name + " сейчас закрыт");
        }
        if (request.isEmpty()) {
            throw new IllegalArgumentException("заказ не может быть пустым");
        }

        Map<Item, Integer> available = new LinkedHashMap<>();
        boolean somethingMissing = false;

        for (Map.Entry<Item, Integer> entry : request.entrySet()) {
            int wanted = entry.getValue();
            if (wanted <= 0) {
                throw new IllegalArgumentException("количество должно быть положительным");
            }
            int have = stockOf(entry.getKey());
            int taken = Math.min(have, wanted);
            if (taken > 0) {
                available.put(entry.getKey(), taken);
            }
            if (taken < wanted) {
                somethingMissing = true;
            }
        }

        if (somethingMissing && !acceptPartial) {
            Order declined = new Order(client, available.isEmpty() ? request : available);
            declined.setState(Order.State.DECLINED);
            orders.add(declined);
            return declined;
        }

        if (available.isEmpty()) {
            throw new IllegalArgumentException(
                    "на складе " + name + " нет ни одного товара из заказа");
        }

        for (Map.Entry<Item, Integer> entry : available.entrySet()) {
            int left = stockOf(entry.getKey()) - entry.getValue();
            if (left == 0) {
                stock.remove(entry.getKey());
            } else {
                stock.put(entry.getKey(), left);
            }
        }

        Order order = new Order(client, available);
        orders.add(order);
        return order;
    }

    public Order placeOrder(Client client, Map<Item, Integer> request) {
        return placeOrder(client, request, true);
    }


    public long estimateSeconds(Client client, Map<Item, Integer> request) {
        long packing = 45L * request.size();
        long travel = (long) Math.ceil(location.distanceTo(client.getAddress()) * 30);
        return packing + 60 + travel + 60;
    }

    public Assembler assignAssembler(Order order) {
        if (order.getAssembler() != null) {
            throw new IllegalStateException("на заказ уже назначен сборщик");
        }
        if (order.getState() != Order.State.PLACED) {
            throw new IllegalStateException("сборщика можно назначить только на новый заказ");
        }
        for (Staff worker : staff) {
            if (worker instanceof Assembler assembler && assembler.isOnDuty() && !assembler.isBusy()) {
                order.setAssembler(assembler);
                assembler.hold(order);
                return assembler;
            }
        }
        throw new IllegalStateException("на складе " + name + " нет свободного сборщика");
    }

    public Courier assignCourier(Order order) {
        if (order.getCourier() != null) {
            throw new IllegalStateException("на заказ уже назначен курьер");
        }
        if (order.getState() != Order.State.PACKED) {
            throw new IllegalStateException("курьера можно назначить только на собранный заказ");
        }
        for (Staff worker : staff) {
            if (worker instanceof Courier courier && courier.isReady()) {
                order.setCourier(courier);
                courier.hold(order);
                return courier;
            }
        }
        throw new IllegalStateException("на складе " + name + " нет свободного курьера");
    }

    @Override
    public String toString() {
        return name + " " + location;
    }
}
