import java.util.Objects;

public final class Product {
    private final int id;
    private final String name;

    public Product(int id, String name) {
        if (id <= 0) throw new IllegalArgumentException("Invalid product ID");
        this.id = id;
        this.name = Objects.requireNonNull(name);
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Product)) return false;
        return id == ((Product) obj).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return name; }
}
