package cl.duoc.tecnofix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/cl/duoc/tecnofix/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1160, 700);
        URL cssUrl = App.class.getResource("/cl/duoc/tecnofix/styles/tecnofix.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        stage.setTitle("TecnoFix - Sistema de Gestión de Mantenimientos Técnicos (EFT)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
