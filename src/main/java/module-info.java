module org.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.oracle.database.jdbc;
    requires java.desktop;
    requires java.mail;

    opens org.example.demo to javafx.fxml;
    exports org.example.demo;
    exports org.example.demo.Controller;
    exports org.example.demo.Models;
    exports org.example.demo.Views;
}