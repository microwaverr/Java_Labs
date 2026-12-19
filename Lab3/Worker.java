import java.util.Objects;

public abstract class Worker {
    public static final int HOURLY_RATE = 300;
    private final String name;
    private Warehouse warehouse;
    private long shiftEnd;
    private long busyUntil;
    private long shiftStart;
    private boolean shiftActive;
    private boolean attended;
    private long balance;

    protected Worker(String name) { this.name = Objects.requireNonNull(name); }

    public final String getName() { return name; }
    public final Warehouse getWarehouse() { return warehouse; }
    public final long getShiftEnd() { return shiftEnd; }
    public final long getBusyUntil() { return busyUntil; }
    public final long getBalance() { return balance; }
    public final boolean isOnShift() { return shiftActive && attended; }
    public abstract String getRole();
    protected abstract boolean attendsShift();
    protected abstract int absenceFine();

    protected boolean endsShiftAtClosing() { return false; }

    final boolean beginShift(Warehouse warehouse, long now, int hours, long warehouseClose) {
        if (hours <= 0 || hours > 24) throw new IllegalArgumentException("Invalid shift length");
        if (this.warehouse != null && this.warehouse != warehouse)
            throw new IllegalStateException("Worker belongs to another warehouse");
        if (shiftActive) throw new IllegalStateException("Shift already scheduled");
        this.warehouse = warehouse;
        this.shiftStart = now;
        long requestedEnd = Math.addExact(now, hours * SimulationClock.SECONDS_PER_HOUR);
        this.shiftEnd = endsShiftAtClosing()
                ? Math.min(requestedEnd, warehouseClose)
                : requestedEnd;
        this.busyUntil = now;
        this.attended = attendsShift();
        this.shiftActive = true;
        if (!attended) balance -= absenceFine();
        return attended;
    }

    final boolean canWork(long start, long end) {
        return isOnShift() && start >= busyUntil && end >= start && end <= shiftEnd;
    }

    final void reserve(long start, long end) {
        if (!canWork(start, end)) throw new IllegalStateException("Worker unavailable");
        busyUntil = end;
    }

    final void settle(long now) {
        if (shiftActive && now >= shiftEnd) {
            if (attended)
                balance += (shiftEnd - shiftStart) * HOURLY_RATE
                        / SimulationClock.SECONDS_PER_HOUR;
            shiftActive = false;
        }
    }
}
