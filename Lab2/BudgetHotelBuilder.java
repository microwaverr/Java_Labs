public final class BudgetHotelBuilder extends HotelBuilder {
    private double discountPercent;
    private int minNightsForDiscount;

    @Override
    public HotelType getType() {
        return HotelType.BUDGET;
    }

    // Keeps the original method name as an alias for the common room-count step.
    public BudgetHotelBuilder withRoomCapacity(int capacity) {
        withRoomCount(capacity);
        return this;
    }

    public BudgetHotelBuilder withDiscountPercent(double percent) {
        discountPercent = percent;
        return this;
    }

    public BudgetHotelBuilder withMinNightsForDiscount(int nights) {
        minNightsForDiscount = nights;
        return this;
    }

    @Override
    void applyDefaults() {
        withStars(2);
        withRoomCapacity(40);
        withPricePerNight(35);
        withDiscountPercent(15);
        withMinNightsForDiscount(3);
    }

    @Override
    protected boolean supportsStars(int stars) {
        return stars <= 3;
    }

    @Override
    protected boolean validateOptions() {
        return Hotel.isValidDiscount(discountPercent, minNightsForDiscount);
    }

    @Override
    protected double discountPercent() {
        return discountPercent;
    }

    @Override
    protected int minNightsForDiscount() {
        return minNightsForDiscount;
    }

    @Override
    protected void resetOptions() {
        discountPercent = 0;
        minNightsForDiscount = 0;
    }
}
