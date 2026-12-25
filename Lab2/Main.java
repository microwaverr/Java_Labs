public final class Main {
    public static void main(String[] args) {
        System.out.println("1. Director + LuxuryHotelBuilder");
        HotelDirector director = new HotelDirector(new LuxuryHotelBuilder());
        Hotel grand = director.buildLuxuryHotel("Grand Royale");
        System.out.println(grand.getFullDescription());
        System.out.println("Category - " + grand.getCategory()
                + "\nIs luxury - " + grand.isLuxury()
                + "\nPrice for 3 nights - " + String.format("%.2f", grand.calculateStayPrice(3)));

        System.out.println("\n2. Director + BudgetHotelBuilder");
        director.setBuilder(new BudgetHotelBuilder());
        Hotel economy = director.buildBudgetHotel("Sunrise Inn", "Казань");
        System.out.println(economy.getFullDescription());
        System.out.println("Category - " + economy.getCategory()
                + "\nPrice for 5 nights - " + String.format("%.2f", economy.calculateStayPrice(5)));

        System.out.println("\n3. Only builders");
        LuxuryHotelBuilder luxury = new LuxuryHotelBuilder();
        luxury.withName("Sky Palace");
        luxury.withCity("Сочи");
        luxury.withStars(5);
        luxury.withRoomCount(120);
        luxury.withPricePerNight(420.0);
        luxury.withPremiumSurchargePercent(15);

        Hotel custom = luxury.build();
        System.out.println(custom.getFullDescription());
        System.out.println("Estimated revenue for 10 nights: "
                + String.format("%.2f", custom.calculateEstimatedRevenue(10)));

        BudgetHotelBuilder budget = new BudgetHotelBuilder();
        budget.withName("Hostel Mini");
        budget.withCity("Тверь");
        budget.withStars(1);
        budget.withRoomCapacity(15);
        budget.withDiscountPercent(10);
        budget.withMinNightsForDiscount(7);
        budget.withPricePerNight(300.0);

        Hotel small = budget.build();
        System.out.println(small.getFullDescription());
        System.out.println("Full price for 7 nights with discount: "
                + String.format("%.2f", small.calculateStayPrice(7)));

        runTests();
    }

    private static void runTests() {
        testDirector();
        testManualBuilders();
        testResetAndIndependence();
        testValidation();
        System.out.println("\nAll 4 test scenarios passed.");
    }

    private static void testDirector() {
        HotelDirector director = new HotelDirector(new LuxuryHotelBuilder());

        Hotel luxury = director.buildLuxuryHotel("Grand Royale");
        check(luxury.getStars() == 5 && luxury.getRoomCount() == 250, "Luxury preset");
        check(luxury.getCity().equals("Москва") && luxury.isLuxury(), "Luxury classification");
        checkPrice(385, luxury.getPricePerNight());

        director.setBuilder(new BudgetHotelBuilder());
        Hotel budget = director.buildBudgetHotel("Sunrise Inn", "Казань");
        check(budget.getStars() == 2 && budget.getRoomCount() == 40, "Budget preset");
        checkPrice(70, budget.calculateStayPrice(2));
        checkPrice(89.25, budget.calculateStayPrice(3));
        checkPrice(148.75, budget.calculateStayPrice(5));

        Hotel custom = director.buildCustomHotel("Custom", "Тверь", 3, 10, 50.5);
        check(custom.getStars() == 3 && custom.getRoomCount() == 10, "Custom budget");
        checkPrice(101, custom.calculateStayPrice(2));
        expectException(IllegalStateException.class, () -> director.buildLuxuryHotel("Wrong type"));

        director.setBuilder(new LuxuryHotelBuilder());
        Hotel customLuxury = director.buildCustomHotel("Custom luxury", "Сочи", 4, 20, 200);
        check(customLuxury.getCategory().equals("Business"), "Custom luxury");
        checkPrice(200, customLuxury.getPricePerNight());
        expectException(IllegalStateException.class, () -> director.buildBudgetHotel("Wrong", "City"));
        System.out.println("PASS: director and polymorphic builders");
    }

    private static void testManualBuilders() {
        LuxuryHotelBuilder luxury = new LuxuryHotelBuilder();
        luxury.withName("Sky Palace").withCity("Сочи").withStars(5)
                .withRoomCount(120).withPricePerNight(420);
        luxury.withPremiumSurchargePercent(15);
        Hotel premium = luxury.build();
        checkPrice(483, premium.getPricePerNight());
        checkPrice(579600, premium.calculateEstimatedRevenue(10));

        BudgetHotelBuilder budget = new BudgetHotelBuilder();
        budget.withName("Hostel").withCity("Тверь").withStars(1)
                .withRoomCount(15).withPricePerNight(300);
        budget.withDiscountPercent(10).withMinNightsForDiscount(7);
        Hotel economy = budget.build();
        checkPrice(1800, economy.calculateStayPrice(6));
        checkPrice(1890, economy.calculateStayPrice(7));
        checkPrice(2160, economy.calculateStayPrice(8));
        System.out.println("PASS: manual building, surcharge and discount");
    }

    private static void testResetAndIndependence() {
        BudgetHotelBuilder builder = new BudgetHotelBuilder();
        HotelDirector director = new HotelDirector(builder);
        Hotel first = director.buildBudgetHotel("First", "City");
        builder.reset();

        check(!builder.validate(), "Builder is empty after reset");
        expectException(IllegalStateException.class, builder::build);

        Hotel second = director.buildCustomHotel("Second", "Other city", 2, 20, 100);
        check(first != second, "Separate hotel objects");
        check(first.getName().equals("First"), "First product preserved");
        check(first.getRoomCount() == 40 && second.getRoomCount() == 20, "Independent room counts");
        checkPrice(148.75, first.calculateStayPrice(5));
        checkPrice(500, second.calculateStayPrice(5));
        checkPrice(15, first.getDiscountPercent());
        checkPrice(0, second.getDiscountPercent());
        System.out.println("PASS: reset and independent immutable products");
    }

    private static void testValidation() {
        LuxuryHotelBuilder luxury = new LuxuryHotelBuilder();
        luxury.withName("Luxury").withCity("City").withStars(5)
                .withRoomCount(20).withPricePerNight(100);
        luxury.withStars(6);
        expectException(IllegalStateException.class, luxury::build);
        luxury.withStars(5);
        luxury.withPremiumSurchargePercent(-1);
        expectException(IllegalStateException.class, luxury::build);
        luxury.withPremiumSurchargePercent(0);
        luxury.withPricePerNight(Double.NaN);
        expectException(IllegalStateException.class, luxury::build);
        luxury.withPricePerNight(100);
        Hotel hotel = luxury.build();
        expectException(IllegalArgumentException.class, () -> hotel.calculateStayPrice(0));
        expectException(IllegalArgumentException.class, () -> hotel.calculateEstimatedRevenue(-1));

        BudgetHotelBuilder budget = new BudgetHotelBuilder();
        budget.withName("Budget").withCity("City").withStars(2)
                .withRoomCount(10).withPricePerNight(35);
        budget.withDiscountPercent(10);
        expectException(IllegalStateException.class, budget::build);
        budget.withMinNightsForDiscount(3).withDiscountPercent(101);
        expectException(IllegalStateException.class, budget::build);
        budget.withDiscountPercent(10);
        budget.withRoomCount(0);
        expectException(IllegalStateException.class, budget::build);
        budget.withRoomCount(10);
        check(budget.validate(), "Valid budget");
        System.out.println("PASS: invalid configurations and arguments");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void checkPrice(double expected, double actual) {
        check(Double.isFinite(actual) && Math.abs(expected - actual) < 0.000001,
                "Expected " + expected + ", got " + actual);
    }

    private static void expectException(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            check(type.isInstance(exception), "Unexpected exception: " + exception);
            return;
        }
        throw new AssertionError("Expected exception: " + type.getSimpleName());
    }
}
