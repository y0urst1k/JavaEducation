package geometry2d;

import javafx.scene.paint.Color;

public class Rectangle extends Figure {
    private final double width, height;

    public Rectangle(double x, double y, double width, double height, Color color) {
        super(x, y, color);
        this.width = width;
        this.height = height;
    }

    @Override
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public double getWidth()  {
        return width;
    }
    public double getHeight() {
        return height;
    }
}
