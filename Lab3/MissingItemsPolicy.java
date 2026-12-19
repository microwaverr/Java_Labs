import java.util.Map;

@FunctionalInterface
public interface MissingItemsPolicy {
    boolean accept(User user, Warehouse warehouse, Map<Product, Integer> missing);
}
