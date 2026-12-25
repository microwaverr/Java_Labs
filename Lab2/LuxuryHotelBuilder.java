public final class LuxuryHotelBuilder extends HotelBuilder {
    private double premiumSurchargePercent;

    @Override
    public HotelType getType() {
        return HotelType.LUXURY;
    }

    public LuxuryHotelBuilder withPremiumSurchargePercent(double percent) {
        premiumSurchargePercent = percent;
        return this;
    }

    @Override
    void applyDefaults() {
        withStars(5);
        withRoomCount(250);
        withPricePerNight(350);
        withPremiumSurchargePercent(10);
    }

    @Override
    protected boolean supportsStars(int stars) {
        return stars >= 4;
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
    }
}
