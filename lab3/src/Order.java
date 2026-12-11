import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;


public final class Order {
    public enum State {
        PLACED,
        PACKED,
        EN_ROUTE,
        DELIVERED,
        DECLINED
    }

    private static int sequence;

    private final int number;
    private final Client client;
    private final Map<Item, Integer> lines;
    private State state = State.PLACED;
    private Staff assembler;
    private Courier courier;

    Order(Client client, Map<Item, Integer> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("заказ не может быть пустым");
        }
        sequence++;
        this.number = sequence;
        this.client = client;
        this.lines = new LinkedHashMap<>(lines);
    }

    public int getNumber() {
        return number;
    }

    public Client getClient() {
        return client;
    }

    public Map<Item, Integer> getLines() {
        return Collections.unmodifiableMap(lines);
    }

    public State getState() {
        return state;
    }

    void setState(State state) {
        this.state = state;
    }

    public Staff getAssembler() {
        return assembler;
    }

    void setAssembler(Staff assembler) {
        this.assembler = assembler;
    }

    public Courier getCourier() {
        return courier;
    }

    void setCourier(Courier courier) {
        this.courier = courier;
    }


    public int lineCount() {
        return lines.size();
    }

    public int unitCount() {
        return lines.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isFinished() {
        return state == State.DELIVERED || state == State.DECLINED;
    }

    @Override
    public String toString() {
        return "заказ #" + number
                + " для " + client.getName()
                + " (" + lineCount() + " поз., " + state + ")";
    }
}
