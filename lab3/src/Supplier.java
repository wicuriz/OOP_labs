import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;


public final class Supplier {
    private final String name;
    private final Map<Item, Integer> available = new LinkedHashMap<>();

    public Supplier(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("название поставщика не может быть пустым");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void load(Item item, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("количество должно быть положительным");
        }
        available.merge(item, amount, Integer::sum);
    }

    public int stockOf(Item item) {
        return available.getOrDefault(item, 0);
    }

    public Map<Item, Integer> stockSnapshot() {
        return Collections.unmodifiableMap(available);
    }


    public void shipTo(Hub hub, Map<Item, Integer> requested) {
        if (hub == null) {
            throw new IllegalArgumentException("склад не задан");
        }
        for (Map.Entry<Item, Integer> entry : requested.entrySet()) {
            if (entry.getValue() <= 0) {
                throw new IllegalArgumentException("количество должно быть положительным");
            }
        }
        for (Map.Entry<Item, Integer> entry : requested.entrySet()) {
            Item item = entry.getKey();
            int wanted = entry.getValue();
            int have = available.getOrDefault(item, 0);
            int shipped = Math.min(have, wanted);
            if (shipped == 0) {
                continue;
            }
            available.put(item, have - shipped);
            hub.receive(item, shipped);
        }
    }

    @Override
    public String toString() {
        return "поставщик " + name;
    }
}
