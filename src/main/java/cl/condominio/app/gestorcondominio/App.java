package cl.condominio.app.gestorcondominio;

import cl.condominio.app.gestorcondominio.controller.PrincipalController;
import cl.condominio.app.gestorcondominio.dao.PersonaJdbcDAO;
import cl.condominio.app.gestorcondominio.dao.PersonaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Aquí se arma la persistencia: el DAO concreto se inyecta al Repository.
        // El controlador solo recibe el Repository y nunca ve el DAO.
        PersonaRepository repository = new PersonaRepository(new PersonaJdbcDAO());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/condominio/app/gestorcondominio/principal.fxml"));
        loader.setControllerFactory(tipo -> new PrincipalController(repository));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1000, 720);
        stage.setTitle("Gestor de Condominio - Residentes");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}