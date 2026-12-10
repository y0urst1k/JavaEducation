package geometry2d;

import javafx.scene.paint.Color;

public class Triangle extends Figure {
    private final double size;

    public Triangle(double x, double y, double size, Color color) {
        super(x, y, color);
        this.size = size;
    }

    private static double side(double ax, double ay, double bx, double by, double px, double py) {
        return (bx - ax) * (py - ay) - (by - ay) * (px - ax);
    }

    @Override
    public boolean contains(double px, double py) {
        double x1 = x,             y1 = y - size / 2; // вершина
        double x2 = x - size / 2,  y2 = y + size / 2; // левый нижний угол
        double x3 = x + size / 2,  y3 = y + size / 2; // правый нижний угол
        double d1 = side(x1, y1, x2, y2, px, py);
        double d2 = side(x2, y2, x3, y3, px, py);
        double d3 = side(x3, y3, x1, y1, px, py);
        boolean hasNeg = d1 < 0 || d2 < 0 || d3 < 0;
        boolean hasPos = d1 > 0 || d2 > 0 || d3 > 0;
        return !(hasNeg && hasPos);
    }

    public double getSize() {
        return size;
    }
}
