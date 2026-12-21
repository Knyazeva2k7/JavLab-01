package com.example.shapes;

import com.example.geometry2d.DrawableFigure;
import com.example.geometry2d.Circle;
import com.example.geometry2d.Figure;
import com.example.geometry2d.Rectangle;
import com.example.geometry2d.Triangle;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ShapesController {

    @FXML private Pane canvasPane;
    @FXML private Canvas canvas;

    /** Список фигур в порядке отрисовки (последний элемент на переднем плане) */
    private final List<DrawableFigure> figures = new ArrayList<>();
    private final Random random = new Random();

    private DrawableFigure dragged = null;
    private double lastMouseX, lastMouseY;

    @FXML
    private void initialize() {
        canvas.widthProperty().bind(canvasPane.widthProperty());
        canvas.heightProperty().bind(canvasPane.heightProperty());
        canvas.widthProperty().addListener((obs, oldV, newV) -> redraw());
        canvas.heightProperty().addListener((obs, oldV, newV) -> redraw());

        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseReleased(this::onMouseReleased);
    }

    //Добавление фигур
    @FXML
    private void onAddRectangle() {
        double w = 40 + random.nextInt(120);
        double h = 40 + random.nextInt(120);
        double x = randomX(w);
        double y = randomY(h);
        Figure fig = new Rectangle(w, h);
        figures.add(new DrawableFigure(fig, x, y, randomColor()));
        redraw();
    }

    @FXML
    private void onAddCircle() {
        double r = 20 + random.nextInt(80);
        double x = randomX(2 * r) + r;//центр по X
        double y = randomY(2 * r) + r;//центр по Y
        Figure fig = new Circle(r);
        figures.add(new DrawableFigure(fig, x, y, randomColor()));
        redraw();
    }

    @FXML
    private void onAddTriangle() {
        double a = 40 + random.nextInt(100);
        double b = 40 + random.nextInt(100);
        double c = 40 + random.nextInt(100);

        if (a + b <= c) c = a + b - 1;
        if (a + c <= b) b = a + c - 1;
        if (b + c <= a) a = b + c - 1;

        Figure fig = new Triangle(a, b, c);
        double h = 2.0 * fig.area() / a;// высота на сторону a
        double x = randomX(a);
        double y = randomY(h);
        figures.add(new DrawableFigure(fig, x, y, randomColor()));
        redraw();
    }

    @FXML
    private void onClear() {
        figures.clear();
        redraw();
    }

    private double randomX(double size) {
        double max = Math.max(0, canvas.getWidth() - size - 10);
        return 10 + random.nextDouble() * max;
    }

    private double randomY(double size) {
        double max = Math.max(0, canvas.getHeight() - size - 10);
        return 10 + random.nextDouble() * max;
    }

    private Color randomColor() {
        return Color.color(
                0.2 + 0.8 * random.nextDouble(),
                0.2 + 0.8 * random.nextDouble(),
                0.2 + 0.8 * random.nextDouble());
    }

    //Отрисовка
    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (DrawableFigure df : figures) {
            gc.setFill(df.getColor());
            drawFigure(gc, df);
        }
    }

    private void drawFigure(GraphicsContext gc, DrawableFigure df) {
        Figure fig = df.getFigure();

        if (fig instanceof Rectangle rect) {
            //x, y левый верхний угол
            gc.fillRect(df.getX(), df.getY(), rect.getA(), rect.getB());
        } else if (fig instanceof Circle circle) {
            //x, y центр
            double r = circle.getR();
            gc.fillOval(df.getX() - r, df.getY() - r, 2 * r, 2 * r);
        } else if (fig instanceof Triangle tri) {
            double base = tri.getA();
            double height = 2.0 * tri.area() / base; //высота опущнная на сторону a
            //Рисуем треугольник: 
            //(x, y + height) левый низ
            //(x + base, y + height) правый низ
            //(x + base/2, y) вершина
            double[] xs = { df.getX(), df.getX() + base, df.getX() + base / 2.0 };
            double[] ys = { df.getY() + height, df.getY() + height, df.getY() };
            gc.fillPolygon(xs, ys, 3);
        }
    }

    //Проверка попадания
    private boolean contains(DrawableFigure df, double px, double py) {
        Figure fig = df.getFigure();
        if (fig instanceof Rectangle rect) {
            return px >= df.getX() && px <= df.getX() + rect.getA()
                && py >= df.getY() && py <= df.getY() + rect.getB();
        } else if (fig instanceof Circle circle) {
            double dx = px - df.getX();
            double dy = py - df.getY();
            return dx * dx + dy * dy <= circle.getR() * circle.getR();
        } else if (fig instanceof Triangle tri) {
            double base = tri.getA();
            double height = 2.0 * tri.area() / base;
            double x1 = df.getX(), y1 = df.getY() + height;
            double x2 = df.getX() + base, y2 = df.getY() + height;
            double x3 = df.getX() + base / 2, y3 = df.getY();

            double d1 = sign(px, py, x1, y1, x2, y2);
            double d2 = sign(px, py, x2, y2, x3, y3);
            double d3 = sign(px, py, x3, y3, x1, y1);

            boolean hasNeg = (d1 < 0) || (d2 < 0) || (d3 < 0);
            boolean hasPos = (d1 > 0) || (d2 > 0) || (d3 > 0);
            return !(hasNeg && hasPos);
        }
        return false;
    }

    private static double sign(double px, double py,
                           double x1, double y1,
                           double x2, double y2) {
        return (px - x2) * (y1 - y2) - (x1 - x2) * (py - y2);
    }

    //Обработка мыши
    private void onMousePressed(MouseEvent e) {
        double px = e.getX();
        double py = e.getY();

        //Ищем верхнюю фигуру с конца списка
        DrawableFigure hit = null;
        for (int i = figures.size() - 1; i >= 0; i--) {
            if (contains(figures.get(i), px, py)) {
                hit = figures.get(i);
                break;
            }
        }

        if (hit == null) 
            return;

        if (e.getButton() == MouseButton.SECONDARY) {
            //Правая кнопка случайный цвет
            hit.setColor(randomColor());
            redraw();
        } else if (e.getButton() == MouseButton.PRIMARY) {
            //Левая кнопка на передний план и начинаем перетаскивание
            figures.remove(hit);
            figures.add(hit);
            dragged = hit;
            lastMouseX = px;
            lastMouseY = py;
            redraw();
        }
    }

    private void onMouseDragged(MouseEvent e) {
        if (dragged == null) return;
        double dx = e.getX() - lastMouseX;
        double dy = e.getY() - lastMouseY;
        dragged.move(dx, dy);
        lastMouseX = e.getX();
        lastMouseY = e.getY();
        redraw();
    }

    private void onMouseReleased(MouseEvent e) {
        dragged = null;
    }
}