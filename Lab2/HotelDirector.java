import java.util.Objects;

public final class HotelDirector {
    private static final String DEFAULT_CITY = "Москва";
    private HotelBuilder builder;

    public HotelDirector(HotelBuilder builder) {
        setBuilder(builder);
    }

    public void setBuilder(HotelBuilder builder) {
        this.builder = Objects.requireNonNull(builder, "builder");
    }

    // A common construction sequence, independent of concrete builder classes.
    public Hotel buildStandardHotel(String name, String city) {
        builder.reset();
        builder.withName(name);
        builder.withCity(city);
        builder.applyDefaults();
        return builder.build();
    }

    public Hotel buildLuxuryHotel(String name) {
        requireType(HotelType.LUXURY);
        return buildStandardHotel(name, DEFAULT_CITY);
    }

    public Hotel buildBudgetHotel(String name, String city) {
        requireType(HotelType.BUDGET);
        return buildStandardHotel(name, city);
    }

    public Hotel buildCustomHotel(String name, String city, int stars, int rooms, double price) {
        builder.reset();
        builder.withName(name);
        builder.withCity(city);
        builder.withStars(stars);
        builder.withRoomCount(rooms);
        builder.withPricePerNight(price);
        return builder.build();
    }

    private void requireType(HotelType expected) {
        if (builder.getType() != expected) {
            throw new IllegalStateException("Director requires " + expected + " builder");
        }
    }
}
