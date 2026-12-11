import java.util.Objects;

public final class Item {
    private final int id;
    private final String title;
    private final int price;

    public Item(int id, String title, int price) {
        if (id <= 0) {
            throw new IllegalArgumentException("артикул должен быть положительным");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("название товара не может быть пустым");
        }
        if (price < 0) {
            throw new IllegalArgumentException("цена не может быть отрицательной");
        }
        this.id = id;
        this.title = title;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Item other)) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return title;
    }
}
