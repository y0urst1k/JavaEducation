import calculator.CalculatorController;
import geometry.GeometryController;
import geometry.RandomFigureFactory;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Random;

public class Main extends Application {
    private static final int CANVAS_W = 640;
    private static final int CANVAS_H = 420;

    @Override
    public void start(Stage stage) throws IOException {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // --- калькулятор ---
        FXMLLoader calcLoader = new FXMLLoader(getClass().getResource("/calculator.fxml"));
        Tab calcTab = new Tab("Калькулятор", calcLoader.load());
        CalculatorController calcController = calcLoader.getController();

        // --- геометрия ---
        FXMLLoader geoLoader = new FXMLLoader(getClass().getResource("/geometry.fxml"));
        geoLoader.setController(new GeometryController(
                new RandomFigureFactory(new Random(), CANVAS_W, CANVAS_H)));
        Tab geoTab = new Tab("Геометрия", geoLoader.load());

        tabs.getTabs().addAll(calcTab, geoTab);

        Scene scene = new Scene(tabs, 700, 560);

        scene.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (tabs.getSelectionModel().getSelectedItem() != calcTab)
                return;
            String c = e.getCharacter();
            if (c.equals("\r") || c.equals("\n") || c.equals("="))
                calcController.onEquals();
            else if (c.equals("\b") || c.equals("\u001b"))
                calcController.onClear();
            else if ("0123456789.+-*/".contains(c))
                calcController.onSymbol(c);
        });

        stage.setScene(scene);
        stage.setTitle("Лабораторная работа 11");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
