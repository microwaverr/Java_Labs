import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Warehouse {
    private final String name;
    private final Coordinate location;
    private final int openingHour;
    private final int closingHour;
    private final SimulationClock clock;
    private final Stock stock = new Stock();
    private final List<Worker> workers = new ArrayList<>();

    public Warehouse(String name, Coordinate location, int openingHour,
                     int closingHour, SimulationClock clock) {
        if (openingHour < 0 || openingHour >= 24 || closingHour < 0 || closingHour > 24
                || openingHour == closingHour)
            throw new IllegalArgumentException("Invalid opening hours; use 0, 24 for all day");
        this.name = Objects.requireNonNull(name);
        this.location = Objects.requireNonNull(location);
        this.openingHour = openingHour;
        this.closingHour = closingHour;
        this.clock = Objects.requireNonNull(clock);
    }

    public String getName() { return name; }
    public Coordinate getLocation() { return location; }
    public int getOpeningHour() { return openingHour; }
    public int getClosingHour() { return closingHour; }
    public int getQuantity(Product product) { return stock.quantity(product); }
    public Map<Product, Integer> getStock() { return stock.snapshot(); }
    public List<Worker> getWorkers() { return List.copyOf(workers); }
    SimulationClock clock() { return clock; }

    public boolean isOpen() { return closingTime(clock.now()) > clock.now(); }

    private long closingTime(long now) {
        long hour = SimulationClock.SECONDS_PER_HOUR;
        long day = SimulationClock.SECONDS_PER_DAY;
        if (openingHour == 0 && closingHour == 24) return Long.MAX_VALUE;
        long offset = now % day;
        long base = now - offset;
        long open = openingHour * hour;
        long close = closingHour * hour;
        if (open < close) {
            return offset >= open && offset < close ? base + close : now;
        }
        if (offset >= open) return base + day + close;
        if (offset < close) return base + close;
        return now;
    }

    public Map<Product, Integer> restock(Supplier supplier, Map<Product, Integer> requested) {
        Map<Product, Integer> goods = supplier.available(Stock.validate(requested));
        stock.add(goods);
        supplier.ship(goods);
        return goods;
    }

    public boolean startShift(Worker worker, int hours) {
        long now = clock.now();
        long close = closingTime(now);
        if (close <= now) throw new IllegalStateException("Warehouse is closed");
        if (worker.getWarehouse() != null && worker.getWarehouse() != this)
            throw new IllegalStateException("Worker belongs to another warehouse");
        worker.settle(now);
        boolean attended = worker.beginShift(this, now, hours, close);
        if (!workers.contains(worker)) workers.add(worker);
        return attended;
    }

    void settleWorkers() {
        for (Worker worker : workers) worker.settle(clock.now());
    }

    DeliveryPlan plan(User user, Map<Product, Integer> requested) {
        long now = clock.now();
        long close = closingTime(now);
        if (close <= now) return null;
        Map<Product, Integer> items = stock.available(requested);
        if (items.isEmpty()) return null;
        DeliveryPlan best = null;
        for (Worker worker : workers) {
            if (!(worker instanceof Picker)) continue;
            Picker picker = (Picker) worker;
            long start = Math.max(now, picker.getBusyUntil());
            long assembled = start + picker.assemblyDuration(items.size());
            if (!picker.canWork(start, assembled)) continue;
            for (Worker candidate : workers) {
                if (!(candidate instanceof Courier)) continue;
                Courier courier = (Courier) candidate;
                long pickup = Math.max(assembled, courier.getBusyUntil());
                long delivered = pickup + courier.deliveryDuration(location, user.getAddress());
                long returned = delivered + courier.travelDuration(location, user.getAddress());
                if (!courier.canWork(pickup, returned) || returned > close) continue;
                if (best == null || delivered < best.delivered()) {
                    best = new DeliveryPlan(this, items, picker, courier, start, assembled,
                                            pickup, delivered, returned);
                }
            }
        }
        return best;
    }

    void accept(DeliveryPlan plan) {
        if (plan.warehouse() != this || plan.assemblyStart() < clock.now()
                || plan.returned() > closingTime(clock.now())
                || !plan.picker().canWork(plan.assemblyStart(), plan.assemblyEnd())
                || !plan.courier().canWork(plan.pickup(), plan.returned()))
            throw new IllegalStateException("Delivery plan is no longer available");
        stock.remove(plan.items());
        plan.picker().reserve(plan.assemblyStart(), plan.assemblyEnd());
        plan.courier().reserve(plan.pickup(), plan.returned());
    }
}
