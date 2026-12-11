import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


public final class DeliveryNetwork {
    private final List<Hub> hubs = new ArrayList<>();

    public void add(Hub hub) {
        if (hub == null) {
            throw new IllegalArgumentException("склад не задан");
        }
        hubs.add(hub);
    }

    public List<Hub> getHubs() {
        return Collections.unmodifiableList(hubs);
    }


    public Hub fastestHub(Client client, Map<Item, Integer> request) {
        Hub best = null;
        long bestTime = Long.MAX_VALUE;

        for (Hub hub : hubs) {
            if (!hub.isOpen() || !hub.hasFreeCrew() || !hub.hasAnyRequestedItem(request)) {
                continue;
            }
            long estimate = hub.estimateSeconds(client, request);
            if (estimate < bestTime) {
                bestTime = estimate;
                best = hub;
            }
        }
        return best;
    }

    public Order placeOrder(Client client, Map<Item, Integer> request, boolean acceptPartial) {
        Hub hub = fastestHub(client, request);
        if (hub == null) {
            throw new IllegalStateException("нет открытого склада со свободными работниками");
        }
        return hub.placeOrder(client, request, acceptPartial);
    }
}
