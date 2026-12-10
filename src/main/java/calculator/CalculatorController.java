package calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

public class CalculatorController {
    @FXML private TextField display;

    private final CalculatorModel model = new CalculatorModel();
    private boolean startNewNumber = true;

    public void attachKeyFilter(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            String c = e.getCharacter();
            if (c.equals("\r") || c.equals("\n") || c.equals("="))
                onEquals();
            else if (c.equals("\b") || c.equals("\u001b"))
                onClear();
            else if ("0123456789.+-*/".contains(c))
                onSymbol(c);
        });
    }

    @FXML
    private void onKey(ActionEvent e) {
        onSymbol(((Button) e.getSource()).getText());
    }

    public void onSymbol(String token) {
        String cur = display.getText();
        boolean isOp = token.length() == 1 && model.isOperator(token.charAt(0));

        if (startNewNumber) {
            cur = isOp && !cur.equals("0") ? cur : "";
        }
        startNewNumber = false;

        String next = isOp ? model.applyOperator(cur, token) : cur + token;
        if (model.isValid(next))
            display.setText(next);
    }

    @FXML
    public void onEquals() {
        try {
            display.setText(model.format(model.evaluate(display.getText())));
            startNewNumber = true;
        } catch (ArithmeticException e) {
            showError("Деление на ноль невозможно");
        } catch (NumberFormatException e) {
            showError("Некорректное выражение");
        }
    }

    @FXML
    public void onClear() {
        display.setText("0");
        startNewNumber = true;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.WARNING, message, ButtonType.OK).showAndWait();
        onClear();
    }
}
