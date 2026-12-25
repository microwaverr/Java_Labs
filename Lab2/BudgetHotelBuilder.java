public final class BudgetHotelBuilder extends HotelBuilder {
    private double discountPercent;
    private int minNightsForDiscount;
    private double maxDiscountAmount;

    @Override
    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        if (!Double.isFinite(discountPercent) || discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Invalid discount percent");
        }

        this.discountPercent = discountPercent;
    }

    @Override
    public int getMinNightsForDiscount() {
        return minNightsForDiscount;
    }

    public void setMinNightsForDiscount(int minNightsForDiscount) {
        if (minNightsForDiscount < 0) {
            throw new IllegalArgumentException("Invalid minimum number of nights");
        }

        this.minNightsForDiscount = minNightsForDiscount;
    }

    @Override
    public double getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(double maxDiscountAmount) {
        if (!Double.isFinite(maxDiscountAmount) || maxDiscountAmount < 0) {
            throw new IllegalArgumentException("Invalid maximum discount");
        }

        this.maxDiscountAmount = maxDiscountAmount;
    }

    public BudgetHotelBuilder withRoomCapacity(int capacity) {
        setRoomCount(capacity);
        return this;
    }

    public BudgetHotelBuilder withDiscountPercent(double percent) {
        setDiscountPercent(percent);
        return this;
    }

    public BudgetHotelBuilder withMinNightsForDiscount(int nights) {
        setMinNightsForDiscount(nights);
        return this;
    }

    public BudgetHotelBuilder withMaxDiscountAmount(double amount) {
        setMaxDiscountAmount(amount);
        return this;
    }

    @Override
    void applyDefaults() {
        setStars(2);
        setRoomCount(40);
        setPricePerNight(35);

        setDiscountPercent(15);
        setMinNightsForDiscount(3);
        setMaxDiscountAmount(100);
    }

    @Override
    protected boolean supportsStars(int stars) {
        return stars >= 1 && stars <= 3;
    }

    @Override
    protected boolean validateOptions() {
        return Hotel.isValidDiscount(discountPercent, minNightsForDiscount, maxDiscountAmount);
    }

    @Override
    protected void resetOptions() {
        discountPercent = 0;
        minNightsForDiscount = 0;
        maxDiscountAmount = 0;
    }
}
