import java.util.Objects;
import java.util.Random;

public final class Courier extends Worker {
    private static final int SECONDS_PER_DISTANCE = 30;
    private static final int EXIT_SECONDS = 60;
    private static final int HANDOVER_SECONDS = 60;
    private final double absenceProbability;
    private final int fine;
    private final Random random;

    public Courier(String name, double absenceProbability, int fine) {
        this(name, absenceProbability, fine, new Random());
    }

    public Courier(String name, double absenceProbability, int fine, Random random) {
        super(name);
        if (!(absenceProbability >= 0 && absenceProbability <= 1) || fine < 0)
            throw new IllegalArgumentException("Invalid absence settings");
        this.absenceProbability = absenceProbability;
        this.fine = fine;
        this.random = Objects.requireNonNull(random);
    }

    @Override public String getRole() { return "Courier"; }
    @Override protected boolean attendsShift() { return random.nextDouble() >= absenceProbability; }
    @Override protected int absenceFine() { return fine; }
    @Override protected boolean endsShiftAtClosing() { return true; }

    public long travelDuration(Coordinate from, Coordinate to) {
        return (long) Math.ceil(from.distanceTo(to) * SECONDS_PER_DISTANCE);
    }

    public long deliveryDuration(Coordinate from, Coordinate to) {
        return EXIT_SECONDS + travelDuration(from, to) + HANDOVER_SECONDS;
    }
}
