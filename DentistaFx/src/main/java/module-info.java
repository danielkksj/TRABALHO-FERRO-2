module unoeste.fipp.dentistafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires javafx.graphics;
    requires jdk.jdi;
    requires javafx.base;
    requires org.json;
    requires kernel;
    requires layout;
    requires io;
    requires jasperreports;
    requires javafx.web;

    opens unoeste.fipp.dentistafx.db.entities to javafx.fxml;
    opens unoeste.fipp.dentistafx to javafx.fxml;
    exports unoeste.fipp.dentistafx;
    exports unoeste.fipp.dentistafx.db.entities;
}