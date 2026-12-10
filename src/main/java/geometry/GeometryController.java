package geometry;

import geometry2d.Figure;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;

public class GeometryController {
    private final SceneModel model = new SceneModel();
    private final RandomFigureFactory factory;
    private final FigureRenderer renderer = new FigureRenderer();

    @FXML
    private Canvas canvas;

    private Figure grabbed;
    private double grabDx, grabDy;

    public GeometryController(RandomFigureFactory factory) {
        this.factory = factory;
    }

    @FXML
    private void initialize() {
        canvas.setOnMousePressed(this::onPressed);
        canvas.setOnMouseDragged(this::onDragged);
        canvas.setOnMouseReleased(e -> grabbed = null);
    }

    @FXML private void onCircle()    {
        draw(factory.circle());
    }
    @FXML private void onRectangle() {
        draw(factory.rectangle());
    }
    @FXML private void onTriangle()  {
        draw(factory.triangle());
    }

    private void draw(Figure shape) {
        model.add(shape);
        redraw();
    }

    private void onPressed(MouseEvent e) {
        model.topmostAt(e.getX(), e.getY()).ifPresent(hit -> {
            if (e.isPrimaryButtonDown()) {
                grabbed = hit;
                model.bringToFront(hit);
                grabDx = e.getX() - hit.getX();
                grabDy = e.getY() - hit.getY();
            } else if (e.isSecondaryButtonDown()) {
                hit.setColor(Figure.randomColor());  // правая кнопка — цвет
            }
            redraw();
        });
    }

    private void onDragged(MouseEvent e) {
        if (grabbed == null)
            return;
        grabbed.setPosition(e.getX() - grabDx, e.getY() - grabDy);
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        model.forEach(shape -> renderer.render(shape, gc));
    }
}
