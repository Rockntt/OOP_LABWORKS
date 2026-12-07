public record Location(double x, double y) {
    public Location {
        if (!(x >= 1 && x <= 100 && y >= 1 && y <= 100)) {
            throw new IllegalArgumentException("Координаты должны быть от 1 до 100");
        }
    }

    public double distanceTo(Location other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
