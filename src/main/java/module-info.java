module org.example.womenshop {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;

    opens org.example.womenshop to javafx.fxml;
    exports org.example.womenshop;
    exports org.example.womenshop.controller;
    opens org.example.womenshop.controller to javafx.fxml;
    exports org.example.womenshop.model.entities;
    opens org.example.womenshop.model.entities to javafx.fxml;
    exports org.example.womenshop.model.services;
    opens org.example.womenshop.model.services to javafx.fxml;
}