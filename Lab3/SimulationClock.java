public final class SimulationClock {
    public static final long SECONDS_PER_HOUR = 3600;
    public static final long SECONDS_PER_DAY = 86400;
    private long now;

    public SimulationClock(int startHour) {
        if (startHour < 0 || startHour >= 24)
            throw new IllegalArgumentException("Invalid start hour");
        now = startHour * SECONDS_PER_HOUR;
    }

    public long now() { return now; }

    void advance(long seconds) {
        if (seconds < 0) throw new IllegalArgumentException("Cannot go back in time");
        now = Math.addExact(now, seconds);
    }
}
