public final class LuxuryHotelBuilder extends HotelBuilder {
    private double premiumSurchargePercent;
    private boolean spaIncluded;
    private boolean breakfastIncluded;

    public double getPremiumSurchargePercent() {
        return premiumSurchargePercent;
    }

    public void setPremiumSurchargePercent(double premiumSurchargePercent) {
        if (!Double.isFinite(premiumSurchargePercent) || premiumSurchargePercent < 0) {
            throw new IllegalArgumentException("Invalid premium surcharge");
        }

        this.premiumSurchargePercent = premiumSurchargePercent;
    }

    @Override
    public boolean isSpaIncluded() {
        return spaIncluded;
    }

    public void setSpaIncluded(boolean spaIncluded) {
        this.spaIncluded = spaIncluded;
    }

    @Override
    public boolean isBreakfastIncluded() {
        return breakfastIncluded;
    }

    public void setBreakfastIncluded(boolean breakfastIncluded) {
        this.breakfastIncluded = breakfastIncluded;
    }

    public LuxuryHotelBuilder withPremiumSurchargePercent(double percent) {
        setPremiumSurchargePercent(percent);
        return this;
    }

    public LuxuryHotelBuilder withSpaIncluded(boolean included) {
        setSpaIncluded(included);
        return this;
    }

    public LuxuryHotelBuilder withBreakfastIncluded(boolean included) {
        setBreakfastIncluded(included);
        return this;
    }

    @Override
    void applyDefaults() {
        setStars(5);
        setRoomCount(250);
        setPricePerNight(350);

        setPremiumSurchargePercent(10);
        setSpaIncluded(true);
        setBreakfastIncluded(true);
    }

    @Override
    protected boolean supportsStars(int stars) {
        return stars == 4 || stars == 5;
    }

    @Override
    protected boolean validateOptions() {
        return Double.isFinite(premiumSurchargePercent) && premiumSurchargePercent >= 0;
    }

    @Override
    protected double effectivePrice(double basePrice) {
        return basePrice * (1 + premiumSurchargePercent / 100.0);
    }

    @Override
    protected void resetOptions() {
        premiumSurchargePercent = 0;
        spaIncluded = false;
        breakfastIncluded = false;
    }
}
