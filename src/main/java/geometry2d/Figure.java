package geometry2d;

import javafx.scene.paint.Color;

public abstract class Figure {
    protected double x, y;
    protected Color color;

    protected Figure(double x, double y, Color color) {
        this.x = x; this.y = y; this.color = color;
    }

    public abstract boolean contains(double px, double py);

    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    public Color getColor() {
        return color;
    }
    public void setColor(Color color) {
        this.color = color;
    }

    public static Color randomColor() {
        return Color.color(Math.random(), Math.random(), Math.random());
    }
}
