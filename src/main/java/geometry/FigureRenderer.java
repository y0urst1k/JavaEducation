package geometry;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import geometry2d.Triangle;
import javafx.scene.canvas.GraphicsContext;

public class FigureRenderer {
    public void render(Figure shape, GraphicsContext gc) {
        gc.setFill(shape.getColor());
        gc.setStroke(shape.getColor().darker());
        if (shape instanceof Circle c) {
            gc.fillOval(c.getX() - c.getRadius(), c.getY() - c.getRadius(), c.getRadius() * 2, c.getRadius() * 2);
            gc.strokeOval(c.getX() - c.getRadius(), c.getY() - c.getRadius(), c.getRadius() * 2, c.getRadius() * 2);
        } else if (shape instanceof Rectangle r) {
            gc.fillRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
            gc.strokeRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
        } else if (shape instanceof Triangle t) {
            double s = t.getSize();
            gc.fillPolygon(new double[]{t.getX(), t.getX() - s/2, t.getX() + s/2},
                    new double[]{t.getY() - s/2, t.getY() + s/2, t.getY() + s/2}, 3);
            gc.strokePolygon(new double[]{t.getX(), t.getX() - s/2, t.getX() + s/2},
                    new double[]{t.getY() - s/2, t.getY() + s/2, t.getY() + s/2}, 3);
        }
    }
}
