public abstract class HotelBuilder {
    private String name;
    private String city;
    private int stars;
    private int roomCount;
    private double pricePerNight;

    public final HotelBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public final HotelBuilder withCity(String city) {
        this.city = city;
        return this;
    }

    public final HotelBuilder withStars(int stars) {
        this.stars = stars;
        return this;
    }

    public final HotelBuilder withRoomCount(int roomCount) {
        this.roomCount = roomCount;
        return this;
    }

    public final HotelBuilder withPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
        return this;
    }

    public abstract HotelType getType();

    // Template Method: the algorithm is fixed, subclasses supply individual steps.
    public final Hotel build() {
        if (!validate()) {
            throw new IllegalStateException("Invalid " + getType() + " hotel configuration");
        }

        return new Hotel(name, city, stars, roomCount,
                effectivePrice(pricePerNight), discountPercent(), minNightsForDiscount());
    }

    public final void reset() {
        name = null;
        city = null;
        stars = 0;
        roomCount = 0;
        pricePerNight = 0;
        resetOptions();
    }

    public final boolean validate() {
        return name != null && !name.isBlank()
                && city != null && !city.isBlank()
                && stars >= 1 && stars <= 5 && supportsStars(stars)
                && roomCount > 0
                && Double.isFinite(pricePerNight) && pricePerNight > 0
                && validateOptions()
                && Double.isFinite(effectivePrice(pricePerNight))
                && effectivePrice(pricePerNight) > 0
                && Hotel.isValidDiscount(discountPercent(), minNightsForDiscount());
    }

    // Common construction step for the director. Each builder defines its own preset.
    abstract void applyDefaults();

    protected abstract boolean supportsStars(int stars);
    protected abstract boolean validateOptions();
    protected abstract void resetOptions();

    protected double effectivePrice(double basePrice) { return basePrice; }
    protected double discountPercent() { return 0; }
    protected int minNightsForDiscount() { return 0; }
}
