public final class Hotel {
    private String name;
    private String city;
    private int stars;
    private int roomCount;
    private double pricePerNight;
    private double discountPercent;
    private int minNightsForDiscount;
    private double maxDiscountAmount;
    private boolean spaIncluded;
    private boolean breakfastIncluded;

    Hotel(String name, String city, int stars, int roomCount,
          double pricePerNight, double discountPercent, int minNightsForDiscount,
          double maxDiscountAmount, boolean spaIncluded, boolean breakfastIncluded) {
        setName(name);
        setCity(city);
        setStars(stars);
        setRoomCount(roomCount);
        setPricePerNight(pricePerNight);
        setMinNightsForDiscount(minNightsForDiscount);
        setDiscountPercent(discountPercent);
        setMaxDiscountAmount(maxDiscountAmount);
        setSpaIncluded(spaIncluded);
        setBreakfastIncluded(breakfastIncluded);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid hotel name");
        }

        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Invalid city");
        }

        this.city = city;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }

        this.stars = stars;
    }

    public int getRoomCount() {
        return roomCount;
    }

    public void setRoomCount(int roomCount) {
        if (roomCount <= 0) {
            throw new IllegalArgumentException("Room count must be positive");
        }

        this.roomCount = roomCount;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        if (!Double.isFinite(pricePerNight) || pricePerNight <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.pricePerNight = pricePerNight;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        if (!isValidDiscount(discountPercent, minNightsForDiscount, maxDiscountAmount)) {
            throw new IllegalArgumentException("Invalid discount");
        }

        this.discountPercent = discountPercent;
    }

    public int getMinNightsForDiscount() {
        return minNightsForDiscount;
    }

    public void setMinNightsForDiscount(int minNightsForDiscount) {
        if (!isValidDiscount(discountPercent, minNightsForDiscount, maxDiscountAmount)) {
            throw new IllegalArgumentException("Invalid minimum number of nights");
        }

        this.minNightsForDiscount = minNightsForDiscount;
    }

    public double getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(double maxDiscountAmount) {
        if (!isValidDiscount(discountPercent, minNightsForDiscount, maxDiscountAmount)) {
            throw new IllegalArgumentException("Invalid maximum discount");
        }

        this.maxDiscountAmount = maxDiscountAmount;
    }

    public boolean isSpaIncluded() {
        return spaIncluded;
    }

    public void setSpaIncluded(boolean spaIncluded) {
        this.spaIncluded = spaIncluded;
    }

    public boolean isBreakfastIncluded() {
        return breakfastIncluded;
    }

    public void setBreakfastIncluded(boolean breakfastIncluded) {
        this.breakfastIncluded = breakfastIncluded;
    }

    static boolean isValidDiscount(double percent, int minNights, double maxAmount) {
        return Double.isFinite(percent)
                && percent >= 0
                && percent <= 100
                && minNights >= 0
                && (percent == 0 || minNights > 0)
                && Double.isFinite(maxAmount)
                && maxAmount >= 0;
    }

    private double baseStayPrice(int nights) {
        if (nights <= 0) {
            throw new IllegalArgumentException("Nights must be positive");
        }

        double total = pricePerNight * nights;

        if (!Double.isFinite(total)) {
            throw new ArithmeticException("Stay price is too large");
        }

        return total;
    }

    private double discountFor(double total, int nights) {
        if (discountPercent == 0 || nights < minNightsForDiscount) {
            return 0;
        }

        double discount = total * (discountPercent / 100.0);

        if (maxDiscountAmount > 0) {
            discount = Math.min(discount, maxDiscountAmount);
        }

        return discount;
    }

    public double calculateDiscount(int nights) {
        return discountFor(baseStayPrice(nights), nights);
    }

    public double calculateStayPrice(int nights) {
        double total = baseStayPrice(nights);

        return total - discountFor(total, nights);
    }

    public double calculateEstimatedRevenue(int nights) {
        double revenue = calculateStayPrice(nights) * roomCount;

        if (!Double.isFinite(revenue)) {
            throw new ArithmeticException("Revenue is too large");
        }

        return revenue;
    }

    public String getCategory() {
        if (stars >= 5) {
            return "Luxury";
        }

        if (stars >= 4) {
            return "Business";
        }

        if (stars >= 3) {
            return "Standard";
        }

        return "Economy";
    }

    public boolean isLuxury() {
        return stars == 5 && pricePerNight >= 200;
    }

    public String getFullDescription() {
        return String.format(
                "Hotel: %s, city: %s, stars: %d, rooms: %d, price: %.2f%n"
                        + "Discount: %.2f%%, minimum nights: %d, discount cap: %s%n"
                        + "SPA included: %s, breakfast included: %s",
                name, city, stars, roomCount, pricePerNight,
                discountPercent, minNightsForDiscount,
                maxDiscountAmount == 0 ? "none" : String.format("%.2f", maxDiscountAmount),
                spaIncluded, breakfastIncluded);
    }
}
