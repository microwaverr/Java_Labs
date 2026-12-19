public final class Coordinate {
    private final int x;
    private final int y;

    public Coordinate(int x, int y) {
        if (x < 1 || x > 100 || y < 1 || y > 100)
            throw new IllegalArgumentException("Coordinates must be in [1, 100]");
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public double distanceTo(Coordinate other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
