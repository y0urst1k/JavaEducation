package geometry2d;

import javafx.scene.paint.Color;

public class Circle extends Figure {
    private final double radius;

    public Circle(double x, double y, double radius, Color color) {
        super(x, y, color);
        this.radius = radius;
    }

    @Override
    public boolean contains(double px, double py) {
        double dx = px - x, dy = py - y;
        return dx * dx + dy * dy <= radius * radius;
    }

    public double getRadius() {
        return radius;
    }
}
