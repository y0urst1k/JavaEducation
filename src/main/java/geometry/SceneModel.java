package geometry;

import geometry2d.Figure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class SceneModel {
    private final List<Figure> figures = new ArrayList<>(); // конец списка = верхний слой

    public void add(Figure shape) {
        figures.add(shape);
    }
    public void bringToFront(Figure shape) {
        figures.remove(shape);
        figures.add(shape);
    }
    public Optional<Figure> topmostAt(double x, double y) {
        for (int i = figures.size() - 1; i >= 0; i--) {
            if (figures.get(i).contains(x, y))
                return Optional.of(figures.get(i));
        }
        return Optional.empty();
    }
    public void forEach(Consumer<Figure> action) {
        figures.forEach(action);
    }
}
