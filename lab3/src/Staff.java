public abstract class Staff {
    private static final long HOURLY_RATE = 300;

    private final String name;
    private int shiftHours;
    private long shiftEndsAt;
    private long earned;
    private Order currentOrder;

    protected Staff(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("имя работника не может быть пустым");
        }
        this.name = name;
    }

    public abstract String role();

    public final void startShift(int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("смена должна длиться хотя бы час");
        }
        if (shiftHours > 0) {
            throw new IllegalStateException(name + " уже на смене");
        }
        shiftHours = hours;
        shiftEndsAt = Time.now() + hours * 3600L;
    }

    public final void finishShift() {
        if (shiftHours == 0) {
            throw new IllegalStateException(name + " не находится на смене");
        }
        if (Time.now() < shiftEndsAt) {
            Time.advance(shiftEndsAt - Time.now());
        }
        earned += HOURLY_RATE * shiftHours;
        shiftHours = 0;
    }

    public final boolean isOnDuty() {
        return shiftHours > 0 && Time.now() < shiftEndsAt;
    }

    public final boolean isBusy() {
        return currentOrder != null;
    }

    public final String getName() {
        return name;
    }

    public final long getEarned() {
        return earned;
    }

    protected final void fine(long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("штраф не может быть отрицательным");
        }
        earned -= amount;
    }

    final void hold(Order order) {
        currentOrder = order;
    }

    final void release() {
        currentOrder = null;
    }

    @Override
    public String toString() {
        return role() + " " + name;
    }
}
