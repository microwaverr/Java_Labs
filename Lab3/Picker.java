public final class Picker extends Worker {
    public static final int SECONDS_PER_PRODUCT_ID = 45;

    public Picker(String name) { super(name); }

    @Override public String getRole() { return "Picker"; }
    @Override protected boolean attendsShift() { return true; }
    @Override protected int absenceFine() { return 0; }

    public long assemblyDuration(int distinctProducts) {
        if (distinctProducts <= 0) throw new IllegalArgumentException("No products");
        return (long) distinctProducts * SECONDS_PER_PRODUCT_ID;
    }
}
