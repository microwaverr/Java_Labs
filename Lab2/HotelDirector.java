import java.util.Objects;

public final class HotelDirector {
    private HotelBuilder builder;
    private String defaultCity;
    private String defaultName;

    public HotelDirector(HotelBuilder builder) {
        setBuilder(builder);
        setDefaultCity("Москва");
        setDefaultName("Hotel");
    }

    public HotelBuilder getBuilder() {
        return builder;
    }

    public void setBuilder(HotelBuilder builder) {
        this.builder = Objects.requireNonNull(builder, "builder");
    }

    public String getDefaultCity() {
        return defaultCity;
    }

    public void setDefaultCity(String defaultCity) {
        if (defaultCity == null || defaultCity.isBlank()) {
            throw new IllegalArgumentException("Invalid default city");
        }

        this.defaultCity = defaultCity;
    }

    public String getDefaultName() {
        return defaultName;
    }

    public void setDefaultName(String defaultName) {
        if (defaultName == null || defaultName.isBlank()) {
            throw new IllegalArgumentException("Invalid default name");
        }

        this.defaultName = defaultName;
    }

    public Hotel buildDefaultHotel() {
        return buildStandardHotel(defaultName, defaultCity);
    }

    public Hotel buildStandardHotel(String name, String city) {
        builder.reset();

        builder.setName(name);
        builder.setCity(city);
        builder.applyDefaults();

        return builder.build();
    }

    public Hotel buildCustomHotel(String name, String city, int stars, int rooms, double price) {
        builder.reset();

        builder.setName(name);
        builder.setCity(city);
        builder.setStars(stars);
        builder.setRoomCount(rooms);
        builder.setPricePerNight(price);

        return builder.build();
    }
}
