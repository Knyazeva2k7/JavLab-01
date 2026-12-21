module com.example {
    requires javafx.controls;
    requires javafx.fxml;
    opens com.example.calculator to javafx.fxml;
    opens com.example.shapes to javafx.fxml;
    exports com.example.calculator;
    exports com.example.shapes;
    exports com.example.geometry2d;
}