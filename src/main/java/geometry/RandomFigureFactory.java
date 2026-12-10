package geometry;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import geometry2d.Triangle;

import java.util.Random;

public class RandomFigureFactory {
    private final Random random;
    private final double canvasWidth, canvasHeight;

    public RandomFigureFactory(Random random, double canvasWidth, double canvasHeight) {
        this.random = random;
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
    }

    public Figure circle() {
        double r = rand(20, 60);
        return new Circle(rand(r, canvasWidth - r), rand(r, canvasHeight - r), r, Figure.randomColor());
    }

    public Figure rectangle() {
        double w = rand(30, 120), h = rand(30, 120);
        return new Rectangle(rand(0, canvasWidth - w), rand(0, canvasHeight - h), w, h, Figure.randomColor());
    }

    public Figure triangle() {
        double s = rand(40, 100);
        return new Triangle(rand(s / 2, canvasWidth - s / 2), rand(s / 2, canvasHeight - s / 2), s, Figure.randomColor());
    }

    private double rand(double min, double max) {
        return min + random.nextDouble() * (max - min);
    }
}
