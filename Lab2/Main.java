public final class Main {
    public static void main(String[] args) {
        runScenario("Director and different builders", Main::testDirector);
        runScenario("Luxury builder", Main::testLuxuryBuilder);
        runScenario("Budget builder and discount cap", Main::testBudgetBuilder);

        System.out.println();
        System.out.println("All 3 scenarios passed.");
    }

    private static void runScenario(String name, Runnable test) {
        System.out.println("\n " + name);
        test.run();
        System.out.println("PASS: " + name);
    }

    private static void testDirector() {
        HotelDirector director = new HotelDirector(new LuxuryHotelBuilder());
        director.setDefaultName("Grand Royale");

        Hotel grand = director.buildDefaultHotel();

        check(grand.getName().equals("Grand Royale"), "Default name");
        check(grand.getCity().equals("Москва"), "Default city");
        check(grand.getStars() == 5 && grand.getRoomCount() == 250, "Luxury preset");
        check(grand.isLuxury() && grand.getCategory().equals("Luxury"), "Luxury category");
        check(grand.isSpaIncluded() && grand.isBreakfastIncluded(), "Luxury services");
        checkPrice(385, grand.getPricePerNight());
        checkPrice(1155, grand.calculateStayPrice(3));

        System.out.println(grand.getFullDescription());
        System.out.printf("Price for 3 nights: %.2f%n", grand.calculateStayPrice(3));

        director.setBuilder(new BudgetHotelBuilder());
        director.setDefaultName("Sunrise Inn");
        director.setDefaultCity("Казань");

        Hotel economy = director.buildDefaultHotel();

        check(economy.getName().equals("Sunrise Inn") && economy.getCity().equals("Казань"),
                "Updated director defaults");
        check(economy.getStars() == 2 && economy.getRoomCount() == 40, "Budget preset");
        check(economy.getCategory().equals("Economy"), "Budget category");
        check(!economy.isSpaIncluded() && !economy.isBreakfastIncluded(), "Budget services");
        checkPrice(70, economy.calculateStayPrice(2));
        checkPrice(89.25, economy.calculateStayPrice(3));
        checkPrice(148.75, economy.calculateStayPrice(5));
        checkPrice(100, economy.calculateDiscount(30));

        System.out.println();
        System.out.println(economy.getFullDescription());
        System.out.printf("Price for 5 nights: %.2f%n", economy.calculateStayPrice(5));

        Hotel custom = director.buildCustomHotel("Custom", "Тверь", 3, 10, 50.5);

        check(custom.getStars() == 3 && custom.getRoomCount() == 10, "Custom hotel");
        checkPrice(101, custom.calculateStayPrice(2));
        checkPrice(0, custom.getDiscountPercent());

        director.setBuilder(new LuxuryHotelBuilder());

        Hotel another = director.buildCustomHotel("Custom luxury", "Сочи", 4, 20, 200);

        check(another.getCategory().equals("Business"), "Four-star hotel");
        check(!another.isSpaIncluded() && !another.isBreakfastIncluded(), "Custom options reset");
        checkPrice(200, another.getPricePerNight());
    }

    private static void testLuxuryBuilder() {
        LuxuryHotelBuilder builder = new LuxuryHotelBuilder();

        builder.withName("Sky Palace")
                .withCity("Сочи")
                .withStars(5)
                .withRoomCount(120)
                .withPricePerNight(420);

        builder.withPremiumSurchargePercent(15)
                .withSpaIncluded(true)
                .withBreakfastIncluded(false);

        Hotel hotel = builder.build();

        check(builder.getName().equals("Sky Palace"), "Builder getter");
        checkPrice(15, builder.getPremiumSurchargePercent());
        checkPrice(483, hotel.getPricePerNight());
        checkPrice(579600, hotel.calculateEstimatedRevenue(10));
        check(hotel.isSpaIncluded() && !hotel.isBreakfastIncluded(), "Manual luxury services");

        System.out.println(hotel.getFullDescription());
        System.out.printf("Estimated revenue: %.2f%n", hotel.calculateEstimatedRevenue(10));
    }

    private static void testBudgetBuilder() {
        BudgetHotelBuilder builder = new BudgetHotelBuilder();

        builder.withName("Hostel Mini")
                .withCity("Тверь")
                .withStars(1)
                .withRoomCount(15)
                .withPricePerNight(300);

        builder.withDiscountPercent(10)
                .withMinNightsForDiscount(7)
                .withMaxDiscountAmount(250);

        Hotel hotel = builder.build();

        checkPrice(0, hotel.calculateDiscount(6));
        checkPrice(1800, hotel.calculateStayPrice(6));
        checkPrice(210, hotel.calculateDiscount(7));
        checkPrice(1890, hotel.calculateStayPrice(7));
        checkPrice(2160, hotel.calculateStayPrice(8));
        checkPrice(250, hotel.calculateDiscount(10));
        checkPrice(2750, hotel.calculateStayPrice(10));

        hotel.setMaxDiscountAmount(0);
        checkPrice(2700, hotel.calculateStayPrice(10));
        checkPrice(250, builder.getMaxDiscountAmount());

        hotel.setMaxDiscountAmount(250);

        System.out.println(hotel.getFullDescription());
        System.out.printf("Price for 7 nights: %.2f%n", hotel.calculateStayPrice(7));
        System.out.printf("Price for 10 nights (capped discount): %.2f%n",
                hotel.calculateStayPrice(10));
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
}
