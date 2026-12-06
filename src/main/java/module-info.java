module cl.condominio.app.gestorcondominio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.condominio.app.gestorcondominio to javafx.fxml;
    opens cl.condominio.app.gestorcondominio.controller to javafx.fxml;
    exports cl.condominio.app.gestorcondominio;
}