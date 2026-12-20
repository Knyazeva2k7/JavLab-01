package com.example.geometry2d;

import java.io.Serializable;
import java.io.Serial;

import exceptions.InvalidParameterExceptions;

public class Triangle implements Figure, Serializable {

    @Serial
    private static final long serialVersionUID = 73;

    private final double a;
    private final double b;
    private final double c;

    public Triangle(double a, double b, double c) {
        if (a > 0 && b > 0 && c > 0) {
            //Проверка треугольника: сумма двух сторон должна быть больше третьей
            if (a + b > c && a + c > b && b + c > a) {
                this.a = a;
                this.b = b;
                this.c = c;
            } else {
                throw new InvalidParameterExceptions(
                        "The sides do not form a triangle (triangle inequality violated)");
            }
        } else {
            throw new InvalidParameterExceptions(
                    "The sides of the triangle must be greater than 0");
        }
    }

    @Override
    public double area() {
        //Формула Герона
        double p = perimeter() / 2.0;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    @Override
    public double perimeter() {
        return a + b + c;
    }

    public double getA() {
        return a;
    }

    public double getB() {
        return b;
    }

    public double getC() {
        return c;
    }

    @Override
    public String toString() {
        return "Triangle with sides " + a + ", " + b + ", " + c +
                "\nArea: " + area() +
                "\nPerimeter: " + perimeter() +
                "\n--------------\n";
    }

    @Override
    public String toStringNew() {
        return "Triangle " + a + " " + b + " " + c;
    }
}