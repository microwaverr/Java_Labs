import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class DeliveryService {
    private final SimulationClock clock;
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextUserId = 1;
    private int nextOrderId = 1;

    public DeliveryService(SimulationClock clock) { this.clock = Objects.requireNonNull(clock); }

    public long getCurrentTime() { return clock.now(); }
    public List<Warehouse> getWarehouses() { return List.copyOf(warehouses); }
    public List<User> getUsers() { return List.copyOf(users); }
    public List<Order> getOrders() { return List.copyOf(orders); }

    public void addWarehouse(Warehouse warehouse) {
        if (warehouse.clock() != clock || warehouses.contains(warehouse))
            throw new IllegalArgumentException("Invalid or duplicate warehouse");
        warehouses.add(warehouse);
    }

    public User registerUser(String name, Coordinate address) {
        User user = new User(nextUserId++, name, address);
        users.add(user);
        return user;
    }

    public Order placeOrder(User user, Map<Product, Integer> requested,
                            MissingItemsPolicy policy) {
        if (!users.contains(user)) throw new IllegalArgumentException("Unregistered user");
        Objects.requireNonNull(policy);
        Map<Product, Integer> items = Stock.validate(requested);
        DeliveryPlan best = null;
        for (Warehouse warehouse : warehouses) {
            DeliveryPlan candidate = warehouse.plan(user, items);
            if (candidate != null && (best == null || candidate.delivered() < best.delivered()))
                best = candidate;
        }
        Order order;
        int id = nextOrderId++;
        if (best == null) {
            order = new Order(id, user, items, null, clock, OrderStatus.REJECTED,
                              "No available stock, warehouse or workers");
        } else {
            Map<Product, Integer> missing = Stock.missing(items, best.items());
            if (!missing.isEmpty() && !policy.accept(user, best.warehouse(), missing)) {
                order = new Order(id, user, items, best, clock, OrderStatus.CANCELLED,
                                  "Customer refused partial order");
            } else {
                best.warehouse().accept(best);
                order = new Order(id, user, items, best, clock, null, "");
            }
        }
        orders.add(order);
        return order;
    }

    public void advanceTime(long seconds) {
        clock.advance(seconds);
        for (Warehouse warehouse : warehouses) warehouse.settleWorkers();
    }
}
