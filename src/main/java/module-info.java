module com.insurance {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires org.slf4j;

    requires org.xerial.sqlitejdbc;

    requires java.sql;

    opens com.insurance.controller to javafx.fxml;
    opens com.insurance to javafx.fxml;

    exports com.insurance;
    exports com.insurance.model;
    exports com.insurance.service;
    exports com.insurance.dao;
    exports com.insurance.controller;
    exports com.insurance.util;
    exports com.insurance.exception;
}
