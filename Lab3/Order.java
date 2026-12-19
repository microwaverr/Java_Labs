import java.util.Map;

public final class Order {
    private final int id;
    private final User user;
    private final Map<Product, Integer> requested;
    private final DeliveryPlan plan;
    private final Map<Product, Integer> missingItems;
    private final SimulationClock clock;
    private final long createdAt;
    private final OrderStatus failure;
    private final String reason;

    Order(int id, User user, Map<Product, Integer> requested, DeliveryPlan plan,
          SimulationClock clock, OrderStatus failure, String reason) {
        this.id = id;
        this.user = user;
        this.requested = Map.copyOf(requested);
        this.plan = failure == null ? plan : null;
        this.missingItems = plan == null ? Map.of() : Stock.missing(requested, plan.items());
        this.clock = clock;
        this.createdAt = clock.now();
        this.failure = failure;
        this.reason = reason;
    }

    public int getId() { return id; }
    public User getUser() { return user; }
    public long getCreatedAt() { return createdAt; }
    public String getReason() { return reason; }
    public Map<Product, Integer> getRequested() { return requested; }
    public Map<Product, Integer> getItems() { return plan == null ? Map.of() : plan.items(); }
    public Map<Product, Integer> getMissingItems() { return missingItems; }
    public Warehouse getWarehouse() { return plan == null ? null : plan.warehouse(); }
    public Picker getPicker() { return plan == null ? null : plan.picker(); }
    public Courier getCourier() { return plan == null ? null : plan.courier(); }
    public long getAssemblyStart() { return plan == null ? -1 : plan.assemblyStart(); }
    public long getAssemblyEnd() { return plan == null ? -1 : plan.assemblyEnd(); }
    public long getPickupTime() { return plan == null ? -1 : plan.pickup(); }
    public long getDeliveryTime() { return plan == null ? -1 : plan.delivered(); }
    public long getReturnTime() { return plan == null ? -1 : plan.returned(); }
    public long getExpectedDeliverySeconds() { return plan == null ? -1 : plan.delivered() - createdAt; }

    public OrderStatus getStatus() {
        if (plan == null) return failure;
        long now = clock.now();
        if (now < plan.assemblyStart()) return OrderStatus.WAITING_FOR_PICKER;
        if (now < plan.assemblyEnd()) return OrderStatus.ASSEMBLING;
        if (now < plan.pickup()) return OrderStatus.WAITING_FOR_COURIER;
        if (now < plan.delivered()) return OrderStatus.DELIVERING;
        return OrderStatus.DELIVERED;
    }
}
