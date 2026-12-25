public abstract class HotelBuilder {
    private String name;
    private String city;
    private int stars;
    private int roomCount;
    private double pricePerNight;

    public final String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid hotel name");
        }

        this.name = name;
    }

    public final String getCity() {
        return city;
    }

    public final void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        this.city = city;
    }

    public final int getStars() {
        return stars;
    }

    public final void setStars(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }

        this.stars = stars;
    }

    public final int getRoomCount() {
        return roomCount;
    }

    public final void setRoomCount(int roomCount) {
        if (roomCount <= 0) {
            throw new IllegalArgumentException("Room count must be positive");
        }

        this.roomCount = roomCount;
    }

    public final double getPricePerNight() {
        return pricePerNight;
    }

    public final void setPricePerNight(double pricePerNight) {
        if (!Double.isFinite(pricePerNight) || pricePerNight <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.pricePerNight = pricePerNight;
    }

    public final HotelBuilder withName(String name) {
        setName(name);
        return this;
    }

    public final HotelBuilder withCity(String city) {
        setCity(city);
        return this;
    }

    public final HotelBuilder withStars(int stars) {
        setStars(stars);
        return this;
    }

    public final HotelBuilder withRoomCount(int roomCount) {
        setRoomCount(roomCount);
        return this;
    }

    public final HotelBuilder withPricePerNight(double pricePerNight) {
        setPricePerNight(pricePerNight);
        return this;
    }

    public final Hotel build() {
        if (!validate()) {
            throw new IllegalStateException("Invalid hotel configuration");
        }

        return new Hotel(name, city, stars, roomCount,
                effectivePrice(pricePerNight), getDiscountPercent(),
                getMinNightsForDiscount(), getMaxDiscountAmount(),
                isSpaIncluded(), isBreakfastIncluded());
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
        return name != null
                && !name.isBlank()
                && city != null
                && !city.isBlank()
                && stars >= 1
                && stars <= 5
                && supportsStars(stars)
                && roomCount > 0
                && Double.isFinite(pricePerNight)
                && pricePerNight > 0
                && validateOptions()
                && Double.isFinite(effectivePrice(pricePerNight))
                && effectivePrice(pricePerNight) > 0;
    }

    abstract void applyDefaults();

    protected abstract boolean supportsStars(int stars);

    protected abstract boolean validateOptions();

    protected abstract void resetOptions();

    protected double effectivePrice(double basePrice) {
        return basePrice;
    }

    protected double getDiscountPercent() {
        return 0;
    }

    protected int getMinNightsForDiscount() {
        return 0;
    }

    protected double getMaxDiscountAmount() {
        return 0;
    }

    protected boolean isSpaIncluded() {
        return false;
    }

    protected boolean isBreakfastIncluded() {
        return false;
    }
}
