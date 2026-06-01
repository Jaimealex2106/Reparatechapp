module com.reparatech.reparatech {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web; // Por si usas vistas web
    requires org.kordamp.ikonli.javafx;
    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.fontawesome5;
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;

    opens com.reparatech.reparatech to javafx.fxml;
    exports com.reparatech.reparatech;
}

