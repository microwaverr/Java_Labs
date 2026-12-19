import java.util.Objects;

public final class User {
    private final int id;
    private final String name;
    private final Coordinate address;

    User(int id, String name, Coordinate address) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.address = Objects.requireNonNull(address);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Coordinate getAddress() { return address; }
}
