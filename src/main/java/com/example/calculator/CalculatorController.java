package com.example.calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class CalculatorController {

    @FXML private TextField displayField;
    @FXML private Label errorLabel;

    private double accumulator = 0;
    private String pendingOperator = null;
    private boolean startNewNumber = true;

    @FXML
    private void initialize() {
        displayField.setText("0");
        displayField.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
    }

    //Клавиатура
    private void onKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code.isDigitKey()) {
            String text = e.getText();
            if (text != null && text.matches("[0-9]")) {
                appendDigit(text);
                e.consume();
            }
        } else if (code == KeyCode.PERIOD || code == KeyCode.DECIMAL) {
            appendDot();
            e.consume();
        } else if (code == KeyCode.ADD) {
            applyOperator("+");
            e.consume();
        } else if (code == KeyCode.SUBTRACT) {
            applyOperator("-");
            e.consume();
        } else if (code == KeyCode.MULTIPLY) {
            applyOperator("*");
            e.consume();
        } else if (code == KeyCode.DIVIDE) {
            applyOperator("/");
            e.consume();
        } else if (code == KeyCode.ENTER || code == KeyCode.EQUALS) {
            applyEquals();
            e.consume();
        } else if (code == KeyCode.BACK_SPACE) {
            backspace();
            e.consume();
        } else if (code == KeyCode.ESCAPE) {
            clear();
            e.consume();
        }
    }

    //Кнопки 
    @FXML private void onDigit(ActionEvent e) {
        String d = ((Button) e.getSource()).getText();
        appendDigit(d);
    }

    @FXML private void onDot(ActionEvent e) { appendDot(); }

    @FXML private void onOperator(ActionEvent e) {
        String op = ((Button) e.getSource()).getText();
        switch (op) {
            case "+" -> applyOperator("+");
            case "-" -> applyOperator("-");
            case "×" -> applyOperator("*");
            case "÷" -> applyOperator("/");
        }
    }

    @FXML private void onEquals(ActionEvent e) { applyEquals(); }

    @FXML private void onClear(ActionEvent e) { clear(); }

    @FXML private void onBackspace(ActionEvent e) { backspace(); }

    @FXML private void onSign(ActionEvent e) {
        String s = displayField.getText();
        if (s.equals("0") || s.isEmpty()) return;
        if (s.startsWith("-")) displayField.setText(s.substring(1));
        else displayField.setText("-" + s);
    }

    @FXML private void onPercent(ActionEvent e) {
        try {
            double v = Double.parseDouble(displayField.getText()) / 100.0;
            displayField.setText(format(v));
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            errorLabel.setText("Input error");
        }
    }

    //Логика 
    private void appendDigit(String d) {
        errorLabel.setText("");
        String cur = displayField.getText();
        if (startNewNumber || cur.equals("0")) {
            displayField.setText(d);
            startNewNumber = false;
        } else {
            if (cur.length() < 15) displayField.setText(cur + d);
        }
    }

    private void appendDot() {
        errorLabel.setText("");
        String cur = displayField.getText();
        if (startNewNumber) {
            displayField.setText("0.");
            startNewNumber = false;
        } else if (!cur.contains(".")) {
            displayField.setText(cur + ".");
        }
    }

    private void backspace() {
        String cur = displayField.getText();
        if (cur.length() <= 1 || (cur.length() == 2 && cur.startsWith("-"))) {
            displayField.setText("0");
        } else {
            displayField.setText(cur.substring(0, cur.length() - 1));
        }
        errorLabel.setText("");
    }

    private void clear() {
        displayField.setText("0");
        accumulator = 0;
        pendingOperator = null;
        startNewNumber = true;
        errorLabel.setText("");
    }

    private void applyOperator(String op) {
        errorLabel.setText("");
        try {
            double current = Double.parseDouble(displayField.getText());
            if (pendingOperator != null && !startNewNumber) {
                Double res = compute(accumulator, current, pendingOperator);
                if (res == null) return; //ошибка уже установлена
                accumulator = res;
                displayField.setText(format(accumulator));
            } else {
                accumulator = current;
            }
            pendingOperator = op;
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            errorLabel.setText("Incorrect number");
        }
    }

    private void applyEquals() {
        errorLabel.setText("");
        if (pendingOperator == null) return;
        try {
            double current = Double.parseDouble(displayField.getText());
            Double res = compute(accumulator, current, pendingOperator);
            if (res == null) return;
            accumulator = res;
            displayField.setText(format(accumulator));
            pendingOperator = null;
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            errorLabel.setText("Incorrect number");
        }
    }

    //Возвращает null при ошибке деление на 0, иначе результат
    private Double compute(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) {
                    errorLabel.setText("Error: division by 0");
                    return null;
                }
                return a / b;
            default: return b;
        }
    }

    private String format(double v) {
        if (v == (long) v) return String.valueOf((long) v);
        String s = String.format("%.10f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }
}