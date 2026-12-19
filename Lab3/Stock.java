import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

final class Stock {
    private final Map<Product, Integer> quantities = new LinkedHashMap<>();

    static Map<Product, Integer> validate(Map<Product, Integer> request) {
        Map<Product, Integer> copy = Map.copyOf(request);
        if (copy.isEmpty()) throw new IllegalArgumentException("Empty request");
        for (int quantity : copy.values()) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        }
        return copy;
    }

    int quantity(Product product) {
        return quantities.getOrDefault(Objects.requireNonNull(product), 0);
    }

    Map<Product, Integer> snapshot() { return Map.copyOf(quantities); }

    Map<Product, Integer> available(Map<Product, Integer> request) {
        Map<Product, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Product, Integer> entry : request.entrySet()) {
            int count = Math.min(entry.getValue(), quantity(entry.getKey()));
            if (count > 0) result.put(entry.getKey(), count);
        }
        return Map.copyOf(result);
    }

    static Map<Product, Integer> missing(Map<Product, Integer> requested,
                                         Map<Product, Integer> available) {
        Map<Product, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            int count = entry.getValue() - available.getOrDefault(entry.getKey(), 0);
            if (count > 0) result.put(entry.getKey(), count);
        }
        return Map.copyOf(result);
    }

    void add(Map<Product, Integer> goods) {
        for (Map.Entry<Product, Integer> entry : goods.entrySet()) {
            Math.addExact(quantity(entry.getKey()), entry.getValue());
        }
        for (Map.Entry<Product, Integer> entry : goods.entrySet()) {
            quantities.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    void remove(Map<Product, Integer> goods) {
        for (Map.Entry<Product, Integer> entry : goods.entrySet()) {
            if (quantity(entry.getKey()) < entry.getValue())
                throw new IllegalStateException("Not enough stock");
        }
        for (Map.Entry<Product, Integer> entry : goods.entrySet()) {
            int left = quantity(entry.getKey()) - entry.getValue();
            if (left == 0) quantities.remove(entry.getKey());
            else quantities.put(entry.getKey(), left);
        }
    }
}
