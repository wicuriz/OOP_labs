import java.util.Objects;


public final class Client {
    private final String name;
    private final GeoPoint address;

    public Client(String name, GeoPoint address) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("имя клиента не может быть пустым");
        }
        this.name = name;
        this.address = Objects.requireNonNull(address, "адрес клиента не задан");
    }

    public String getName() {
        return name;
    }

    public GeoPoint getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return name + " " + address;
    }
}
