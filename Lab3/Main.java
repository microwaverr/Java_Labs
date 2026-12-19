import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public final class Main {
    private static final Product MILK = new Product(1, "Milk");
    private static final Product BREAD = new Product(2, "Bread");
    private static final Product APPLE = new Product(3, "Apple");
    private static final MissingItemsPolicy ACCEPT = (user, warehouse, missing) -> true;
    private static final MissingItemsPolicy DECLINE = (user, warehouse, missing) -> false;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactiveDemo();
            return;
        }
        if (!Main.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Enable assertions using java -ea");
        }
        testSupply();
        testOrderTimeline();
        testCourierReturnAndQueue();
        testMultipleWarehouses();
        testPartialOrder();
        testAbsenceAndSalary();
        testShiftAndClosingLimits();
        testCourierShiftAtClosing();
        testValidationAndEncapsulation();
        System.out.println("All 9 test scenarios passed.");
    }

    private static Warehouse warehouse(DeliveryService service, SimulationClock clock,
                                       String name, int x, int y, int open, int close) {
        Warehouse warehouse = new Warehouse(name, new Coordinate(x, y), open, close, clock);
        service.addWarehouse(warehouse);
        return warehouse;
    }

    private static void supply(Warehouse warehouse, Map<Product, Integer> items) {
        Supplier supplier = new Supplier("Supplier");
        supplier.addGoods(items);
        warehouse.restock(supplier, items);
    }

    private static void staff(Warehouse warehouse, int hours) {
        warehouse.startShift(new Picker("Picker"), hours);
        warehouse.startShift(new Courier("Courier", 0, 300), hours);
    }

    private static void testSupply() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 1, 1, 0, 24);
        Supplier supplier = new Supplier("Farm");
        supplier.addGoods(Map.of(MILK, 10, BREAD, 3));
        Map<Product, Integer> received = warehouse.restock(supplier,
                Map.of(MILK, 6, BREAD, 5, APPLE, 2));
        assert received.equals(Map.of(MILK, 6, BREAD, 3));
        assert warehouse.getQuantity(MILK) == 6;
        assert warehouse.getQuantity(BREAD) == 3;
        assert warehouse.getQuantity(APPLE) == 0;
        assert supplier.getQuantity(MILK) == 4;
        assert supplier.getQuantity(BREAD) == 0;
        warehouse.restock(supplier, Map.of(MILK, 10));
        assert warehouse.getQuantity(MILK) == 10;
        assert supplier.getQuantity(MILK) == 0;
        System.out.println("PASS: supply and partial supply");
    }

    private static void testOrderTimeline() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 10, 10, 0, 24);
        supply(warehouse, Map.of(MILK, 10, BREAD, 5));
        Picker picker = new Picker("Anna");
        Courier courier = new Courier("Ivan", 0, 300);
        assert warehouse.startShift(picker, 2);
        assert warehouse.startShift(courier, 2);
        User user = service.registerUser("Customer", new Coordinate(13, 14));
        long start = clock.now();
        Order order = service.placeOrder(user, Map.of(MILK, 3, BREAD, 2), ACCEPT);
        assert order.getPicker() == picker && order.getCourier() == courier;
        assert order.getWarehouse() == warehouse;
        assert order.getAssemblyEnd() == start + 90;
        assert order.getPickupTime() == start + 90;
        assert order.getDeliveryTime() == start + 360;
        assert order.getReturnTime() == start + 510;
        assert order.getExpectedDeliverySeconds() == 360;
        assert warehouse.getQuantity(MILK) == 7 && warehouse.getQuantity(BREAD) == 3;
        assert order.getStatus() == OrderStatus.ASSEMBLING;
        service.advanceTime(89);
        assert order.getStatus() == OrderStatus.ASSEMBLING;
        service.advanceTime(1);
        assert order.getStatus() == OrderStatus.DELIVERING;
        service.advanceTime(270);
        assert order.getStatus() == OrderStatus.DELIVERED;
        assert courier.getBusyUntil() > clock.now();
        service.advanceTime(150);
        assert courier.getBusyUntil() == clock.now();
        service.advanceTime(7200 - 510);
        assert picker.getBalance() == 600 && courier.getBalance() == 600;
        assert !picker.isOnShift() && !courier.isOnShift();
        service.advanceTime(10);
        assert picker.getBalance() == 600;
        assert warehouse.startShift(picker, 1);
        System.out.println("PASS: order lifecycle, delivery duration, salary, new shift");
    }

    private static void testCourierReturnAndQueue() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 10, 10, 0, 24);
        supply(warehouse, Map.of(MILK, 10));
        staff(warehouse, 2);
        User user = service.registerUser("Customer", new Coordinate(13, 14));
        Order first = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        Order second = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert second.getStatus() == OrderStatus.WAITING_FOR_PICKER;
        assert second.getAssemblyStart() == first.getAssemblyEnd();
        assert second.getPickupTime() == first.getReturnTime();
        service.advanceTime(90);
        assert second.getStatus() == OrderStatus.WAITING_FOR_COURIER;
        service.advanceTime(first.getDeliveryTime() - clock.now());
        assert first.getStatus() == OrderStatus.DELIVERED;
        assert second.getStatus() == OrderStatus.WAITING_FOR_COURIER;
        service.advanceTime(first.getReturnTime() - clock.now());
        assert second.getStatus() == OrderStatus.DELIVERING;
        System.out.println("PASS: worker queues and courier return");
    }

    private static void testMultipleWarehouses() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse far = warehouse(service, clock, "Far", 20, 10, 0, 24);
        Warehouse near = warehouse(service, clock, "Near", 10, 10, 8, 22);
        Warehouse closed = warehouse(service, clock, "Closed", 11, 10, 0, 8);
        for (Warehouse warehouse : service.getWarehouses()) supply(warehouse, Map.of(MILK, 10));
        staff(far, 2);
        staff(near, 2);
        User user = service.registerUser("Customer", new Coordinate(11, 10));
        Order first = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert !closed.isOpen() && first.getWarehouse() == near;
        assert first.getExpectedDeliverySeconds() == 195;
        Order second = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert second.getWarehouse() == near;
        Order third = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert third.getWarehouse() == far;
        assert far.getQuantity(MILK) == 9 && near.getQuantity(MILK) == 8;
        assert closed.getQuantity(MILK) == 10;
        System.out.println("PASS: fastest warehouse, workload and opening hours");
    }

    private static void testPartialOrder() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 1, 1, 0, 24);
        supply(warehouse, Map.of(MILK, 3));
        staff(warehouse, 2);
        User user = service.registerUser("Customer", new Coordinate(1, 1));
        Map<Product, Integer> requested = Map.of(MILK, 5, BREAD, 1);
        Order cancelled = service.placeOrder(user, requested, (u, w, missing) -> {
            assert u == user && w == warehouse;
            assert missing.equals(Map.of(MILK, 2, BREAD, 1));
            return DECLINE.accept(u, w, missing);
        });
        assert cancelled.getStatus() == OrderStatus.CANCELLED;
        assert cancelled.getMissingItems().equals(Map.of(MILK, 2, BREAD, 1));
        assert cancelled.getItems().isEmpty();
        assert warehouse.getQuantity(MILK) == 3;
        assert warehouse.getWorkers().get(0).getBusyUntil() == clock.now();
        Order accepted = service.placeOrder(user, requested, ACCEPT);
        assert accepted.getItems().equals(Map.of(MILK, 3));
        assert accepted.getMissingItems().equals(Map.of(MILK, 2, BREAD, 1));
        assert warehouse.getQuantity(MILK) == 0;
        Order rejected = service.placeOrder(user, Map.of(BREAD, 1), ACCEPT);
        assert rejected.getStatus() == OrderStatus.REJECTED;
        assert rejected.getExpectedDeliverySeconds() == -1;
        System.out.println("PASS: partial order, cancellation and empty stock");
    }

    private static void testAbsenceAndSalary() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 1, 1, 0, 24);
        supply(warehouse, Map.of(MILK, 4));
        Picker picker = new Picker("Picker");
        Courier absent = new Courier("Absent", 1, 300, new Random(1));
        Courier present = new Courier("Present", 0, 300, new Random(1));
        assert warehouse.startShift(picker, 1);
        assert !warehouse.startShift(absent, 1);
        assert !absent.isOnShift() && absent.getBalance() == -300;
        User user = service.registerUser("Customer", new Coordinate(1, 2));
        assert service.placeOrder(user, Map.of(MILK, 1), ACCEPT).getStatus() == OrderStatus.REJECTED;
        assert warehouse.getQuantity(MILK) == 4;
        assert warehouse.startShift(present, 1);
        Order order = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert order.getCourier() == present;
        service.advanceTime(3600);
        assert absent.getBalance() == -300;
        assert present.getBalance() == 300 && picker.getBalance() == 300;
        assert warehouse.startShift(present, 1);
        service.advanceTime(3600);
        assert present.getBalance() == 600;
        System.out.println("PASS: no-show, fine, substitute courier and payroll");
    }

    private static void testShiftAndClosingLimits() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse shortHours = warehouse(service, clock, "Short", 1, 1, 9, 10);
        Warehouse always = warehouse(service, clock, "Always", 1, 1, 0, 24);
        supply(shortHours, Map.of(MILK, 2));
        supply(always, Map.of(MILK, 2));
        staff(shortHours, 2);
        staff(always, 1);
        User user = service.registerUser("Far customer", new Coordinate(100, 100));
        assert service.placeOrder(user, Map.of(MILK, 1), ACCEPT).getStatus() == OrderStatus.REJECTED;
        assert shortHours.getQuantity(MILK) == 2 && always.getQuantity(MILK) == 2;
        service.advanceTime(3600);
        assert !shortHours.isOpen();
        assert shortHours.getWorkers().get(0).isOnShift();
        assert !shortHours.getWorkers().get(1).isOnShift();
        assert shortHours.getWorkers().get(1).getBalance() == 300;
        User nearby = service.registerUser("Nearby", new Coordinate(1, 1));
        assert service.placeOrder(nearby, Map.of(MILK, 1), ACCEPT).getStatus() == OrderStatus.REJECTED;
        assert always.isOpen();
        assert !always.getWorkers().get(0).isOnShift();
        SimulationClock nightClock = new SimulationClock(23);
        DeliveryService nightService = new DeliveryService(nightClock);
        Warehouse night = warehouse(nightService, nightClock, "Night", 1, 1, 22, 6);
        assert night.isOpen();
        nightService.advanceTime(3 * 3600);
        assert night.isOpen();
        nightService.advanceTime(4 * 3600);
        assert !night.isOpen();
        System.out.println("PASS: shift boundaries, closing time and overnight hours");
    }

    private static void testCourierShiftAtClosing() {
        SimulationClock clock = new SimulationClock(21);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 1, 1, 8, 22);
        supply(warehouse, Map.of(MILK, 3));
        service.advanceTime(1800); // 21:30
        Picker picker = new Picker("Picker");
        Courier courier = new Courier("Courier", 0, 300);
        Courier absent = new Courier("Absent", 1, 300);
        long start = clock.now();
        assert warehouse.startShift(picker, 2);
        assert warehouse.startShift(courier, 2);
        assert !warehouse.startShift(absent, 2);
        assert picker.getShiftEnd() == start + 7200;
        assert courier.getShiftEnd() == start + 1800;
        assert absent.getShiftEnd() == start + 1800;

        User user = service.registerUser("Customer", new Coordinate(1, 1));
        service.advanceTime(1800 - 165); // 21:57:15
        Order last = service.placeOrder(user, Map.of(MILK, 1), ACCEPT);
        assert last.getReturnTime() == courier.getShiftEnd();
        service.advanceTime(105); // 21:59
        assert courier.isOnShift() && picker.isOnShift();
        assert service.placeOrder(user, Map.of(MILK, 1), ACCEPT).getStatus()
                == OrderStatus.REJECTED;
        assert warehouse.getQuantity(MILK) == 2;
        service.advanceTime(60); // 22:00
        assert last.getStatus() == OrderStatus.DELIVERED;
        assert !warehouse.isOpen() && !courier.isOnShift() && picker.isOnShift();
        assert courier.getBalance() == 150 && picker.getBalance() == 0;
        assert absent.getBalance() == -300;
        expectException(IllegalStateException.class, () -> warehouse.startShift(courier, 1));

        service.advanceTime(5400); // 23:30
        assert !picker.isOnShift() && picker.getBalance() == 600;
        assert courier.getBalance() == 150;
        service.advanceTime(30600); // next day, 08:00
        assert warehouse.isOpen() && !courier.isOnShift();
        assert warehouse.startShift(courier, 1);
        assert !warehouse.startShift(absent, 1);
        assert absent.getBalance() == -600;
        service.advanceTime(3600);
        assert courier.getBalance() == 450 && !courier.isOnShift();

        // Skip the entire closed interval and settle after reopening.
        SimulationClock nightClock = new SimulationClock(23);
        DeliveryService nightService = new DeliveryService(nightClock);
        Warehouse night = warehouse(nightService, nightClock, "Night", 1, 1, 22, 6);
        Courier nightCourier = new Courier("Night courier", 0, 300);
        assert night.startShift(nightCourier, 24);
        assert nightCourier.getShiftEnd() == nightClock.now() + 7 * 3600;
        nightService.advanceTime(23 * 3600); // next day, 22:00
        assert night.isOpen() && !nightCourier.isOnShift();
        assert nightCourier.getBalance() == 2100;
        System.out.println("PASS: courier shift ends at closing, prorated salary, reopening");
    }

    private static void testValidationAndEncapsulation() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 1, 1, 0, 24);
        supply(warehouse, Map.of(MILK, 4));
        staff(warehouse, 1);
        User user = service.registerUser("Customer", new Coordinate(1, 1));
        expectException(IllegalArgumentException.class, () -> new Coordinate(0, 2));
        expectException(IllegalArgumentException.class, () -> service.advanceTime(-1));
        expectException(IllegalArgumentException.class, () -> service.placeOrder(user, Map.of(MILK, 0), ACCEPT));
        expectException(IllegalArgumentException.class, () -> service.placeOrder(user, Map.of(), ACCEPT));
        expectException(IllegalArgumentException.class, () -> new Courier("Bad", Double.NaN, 300));
        expectException(UnsupportedOperationException.class, () -> warehouse.getStock().clear());
        expectException(UnsupportedOperationException.class, () -> warehouse.getWorkers().clear());
        expectException(IllegalStateException.class, () -> warehouse.startShift(warehouse.getWorkers().get(0), 1));
        Map<Product, Integer> requested = new HashMap<>(Map.of(MILK, 1));
        Order order = service.placeOrder(user, requested, ACCEPT);
        requested.put(MILK, 100);
        assert order.getRequested().get(MILK) == 1;
        expectException(UnsupportedOperationException.class, () -> order.getItems().clear());
        assert warehouse.getQuantity(new Product(1, "Same ID")) == 3;
        System.out.println("PASS: validation and encapsulation");
    }

    private static void expectException(Class<? extends RuntimeException> type, Runnable action) {
        boolean caught = false;
        try {
            action.run();
        } catch (RuntimeException exception) {
            assert type.isInstance(exception) : exception;
            caught = true;
        }
        assert caught : "Expected " + type.getSimpleName();
    }

    private static void interactiveDemo() {
        SimulationClock clock = new SimulationClock(9);
        DeliveryService service = new DeliveryService(clock);
        Warehouse warehouse = warehouse(service, clock, "Central", 10, 10, 0, 24);
        supply(warehouse, Map.of(MILK, 3));
        staff(warehouse, 2);
        User user = service.registerUser("Customer", new Coordinate(13, 14));
        try (Scanner scanner = new Scanner(System.in)) {
            Order order = service.placeOrder(user, Map.of(MILK, 5, BREAD, 1),
                    (customer, selected, missing) -> {
                        System.out.println("Missing: " + missing);
                        System.out.print("Accept partial order? (yes/no): ");
                        return scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("yes");
                    });
            System.out.println("Status: " + order.getStatus());
            if (order.getWarehouse() != null) {
                System.out.println("Expected delivery: " + order.getExpectedDeliverySeconds() + " seconds");
                service.advanceTime(order.getExpectedDeliverySeconds());
                System.out.println("Status: " + order.getStatus());
            }
        }
    }
}
