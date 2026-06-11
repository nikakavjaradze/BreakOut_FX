module com.example.breakoutfx {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.breakoutfx to javafx.fxml;
    exports com.example.breakoutfx;
}