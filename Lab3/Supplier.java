import java.util.Map;
import java.util.Objects;

public final class Supplier {
    private final String name;
    private final Stock stock = new Stock();

    public Supplier(String name) { this.name = Objects.requireNonNull(name); }
    public String getName() { return name; }
    public int getQuantity(Product product) { return stock.quantity(product); }
    public Map<Product, Integer> getStock() { return stock.snapshot(); }

    public void addGoods(Map<Product, Integer> goods) {
        stock.add(Stock.validate(goods));
    }

    Map<Product, Integer> available(Map<Product, Integer> request) {
        return stock.available(request);
    }

    void ship(Map<Product, Integer> goods) { stock.remove(goods); }
}
