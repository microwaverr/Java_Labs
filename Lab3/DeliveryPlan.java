import java.util.Map;

final class DeliveryPlan {
    private final Warehouse warehouse;
    private final Map<Product, Integer> items;
    private final Picker picker;
    private final Courier courier;
    private final long assemblyStart;
    private final long assemblyEnd;
    private final long pickup;
    private final long delivered;
    private final long returned;

    DeliveryPlan(Warehouse warehouse, Map<Product, Integer> items, Picker picker,
                 Courier courier, long assemblyStart, long assemblyEnd,
                 long pickup, long delivered, long returned) {
        this.warehouse = warehouse;
        this.items = Map.copyOf(items);
        this.picker = picker;
        this.courier = courier;
        this.assemblyStart = assemblyStart;
        this.assemblyEnd = assemblyEnd;
        this.pickup = pickup;
        this.delivered = delivered;
        this.returned = returned;
    }

    Warehouse warehouse() { return warehouse; }
    Map<Product, Integer> items() { return items; }
    Picker picker() { return picker; }
    Courier courier() { return courier; }
    long assemblyStart() { return assemblyStart; }
    long assemblyEnd() { return assemblyEnd; }
    long pickup() { return pickup; }
    long delivered() { return delivered; }
    long returned() { return returned; }
}
