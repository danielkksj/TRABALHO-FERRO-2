package unoeste.fipp.dentistafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import unoeste.fipp.dentistafx.utils.FichaPaciente;

import java.io.IOException;

public class DentalFXApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        String fxml = "login-view.fxml";
        FXMLLoader fxmlLoader = new FXMLLoader(DentalFXApplication.class.getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Login: ");
        stage.setScene(scene);
        stage.show();
    }
}
