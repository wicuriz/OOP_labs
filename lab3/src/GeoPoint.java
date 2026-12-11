import java.util.Objects;


public final class GeoPoint {
    private static final int MIN = 1;
    private static final int MAX = 100;

    private final int x;
    private final int y;

    public GeoPoint(int x, int y) {
        if (x < MIN || x > MAX || y < MIN || y > MAX) {
            throw new IllegalArgumentException(
                    "координаты должны лежать в диапазоне " + MIN + ".." + MAX);
        }
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double distanceTo(GeoPoint other) {
        Objects.requireNonNull(other, "другая точка не задана");
        int dx = x - other.x;
        int dy = y - other.y;
        return Math.hypot(dx, dy);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof GeoPoint other)) {
            return false;
        }
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
