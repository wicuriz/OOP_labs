import java.util.Random;


public final class Courier extends Staff {
    private static final long NO_SHOW_FINE = 200;

    private final double noShowProbability;
    private final Random random = new Random();
    private long unavailableUntil;

    public Courier(String name) {
        this(name, 0.0);
    }

    public Courier(String name, double noShowProbability) {
        super(name);
        if (noShowProbability < 0 || noShowProbability > 1) {
            throw new IllegalArgumentException("вероятность должна быть в диапазоне 0..1");
        }
        this.noShowProbability = noShowProbability;
    }

    @Override
    public String role() {
        return "курьер";
    }


    public boolean isReady() {
        return isOnDuty() && !isBusy() && Time.now() >= unavailableUntil;
    }


    public boolean deliver(Order order, GeoPoint warehouseLocation) {
        if (order.getCourier() != this) {
            throw new IllegalStateException(
                    "заказ #" + order.getNumber() + " закреплён не за этим курьером");
        }
        if (order.getState() != Order.State.PACKED) {
            throw new IllegalStateException("доставлять можно только собранный заказ");
        }
        if (!isOnDuty()) {
            throw new IllegalStateException("курьер " + getName() + " не на смене");
        }
        if (Time.now() < unavailableUntil) {
            throw new IllegalStateException("курьер " + getName() + " ещё не вернулся на склад");
        }

        hold(order);

        if (random.nextDouble() < noShowProbability) {
            fine(NO_SHOW_FINE);
            order.setCourier(null);
            release();
            System.out.printf("%s не явился на склад, штраф %d р.%n", getName(), NO_SHOW_FINE);
            return false;
        }

        double distance = warehouseLocation.distanceTo(order.getClient().getAddress());
        long travelSeconds = (long) Math.ceil(distance * 30);
        long totalSeconds = 60 + travelSeconds + 60;

        order.setState(Order.State.EN_ROUTE);
        Time.advance(totalSeconds);
        order.setState(Order.State.DELIVERED);
        release();

        unavailableUntil = Time.now() + travelSeconds;
        return true;
    }


    public void returnToWarehouse() {
        long now = Time.now();
        if (now < unavailableUntil) {
            Time.advance(unavailableUntil - now);
        }
    }
}
