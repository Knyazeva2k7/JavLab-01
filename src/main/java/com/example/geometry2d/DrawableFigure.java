package com.example.geometry2d;
   
import javafx.scene.paint.Color;

/* Хранит координаты центра/левый-верхний угол и цвет */
public class DrawableFigure {

    private final Figure figure;
    private double x;
    private double y;
    private Color color;

    public DrawableFigure(Figure figure, double x, double y, Color color) {
        this.figure = figure;
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public Figure getFigure() {
        return figure; 
    }
    public double getX() { 
        return x; 
    }
    public double getY() { 
        return y; 
    }
    public Color getColor() { 
        return color; 
    }
    public void setX(double x) { 
        this.x = x; 
    }
    public void setY(double y) { 
        this.y = y;
    }
    public void setColor(Color color) { 
        this.color = color; 
    }

    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }
}