public final class Time {
    private static long seconds;

    private Time() {
    }

    public static void reset(long startSeconds) {
        if (startSeconds < 0) {
            throw new IllegalArgumentException("время не может быть отрицательным");
        }
        seconds = startSeconds;
    }

    public static long now() {
        return seconds;
    }

    public static void advance(long deltaSeconds) {
        if (deltaSeconds < 0) {
            throw new IllegalArgumentException("время не может идти назад");
        }
        seconds += deltaSeconds;
    }

    public static int hour() {
        return (int) ((seconds / 3600) % 24);
    }
}
