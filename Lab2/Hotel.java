public final class Hotel {
    private final String name;
    private final String city;
    private final int stars;
    private final int roomCount;
    private final double pricePerNight;
    private final double discountPercent;
    private final int minNightsForDiscount;

    // Only the builders in this package need to construct hotels.
    Hotel(String name, String city, int stars, int roomCount,
          double pricePerNight, double discountPercent, int minNightsForDiscount) {
        if (name == null || name.isBlank() || city == null || city.isBlank()
                || stars < 1 || stars > 5 || roomCount <= 0
                || !Double.isFinite(pricePerNight) || pricePerNight <= 0
                || !isValidDiscount(discountPercent, minNightsForDiscount)) {
            throw new IllegalArgumentException("Invalid hotel configuration");
        }

        this.name = name;
        this.city = city;
        this.stars = stars;
        this.roomCount = roomCount;
        this.pricePerNight = pricePerNight;
        this.discountPercent = discountPercent;
        this.minNightsForDiscount = minNightsForDiscount;
    }

    static boolean isValidDiscount(double percent, int minNights) {
        return Double.isFinite(percent) && percent >= 0 && percent <= 100
                && minNights >= 0 && (percent == 0 || minNights > 0);
    }

    public String getName() { return name; }
    public String getCity() { return city; }
    public int getStars() { return stars; }
    public int getRoomCount() { return roomCount; }
    public double getPricePerNight() { return pricePerNight; }
    public double getDiscountPercent() { return discountPercent; }
    public int getMinNightsForDiscount() { return minNightsForDiscount; }

    public double calculateStayPrice(int nights) {
        if (nights <= 0) {
            throw new IllegalArgumentException("nights must be > 0");
        }

        double total = pricePerNight * nights;
        if (discountPercent > 0 && nights >= minNightsForDiscount) {
            total *= 1 - discountPercent / 100.0;
        }
        return total;
    }

    // Estimated revenue assuming all rooms are occupied for the entire stay.
    public double calculateEstimatedRevenue(int nights) {
        return calculateStayPrice(nights) * roomCount;
    }

    public String getCategory() {
        if (stars >= 5) return "Luxury";
        if (stars >= 4) return "Business";
        if (stars >= 3) return "Standard";
        return "Economy";
    }

    public boolean isLuxury() {
        return stars >= 5 && pricePerNight >= 200;
    }

    public String getFullDescription() {
        return String.format(
                "Hotel{name='%s', city='%s', stars=%d, rooms=%d, price per night=%.2f}",
                name, city, stars, roomCount, pricePerNight);
    }
}
