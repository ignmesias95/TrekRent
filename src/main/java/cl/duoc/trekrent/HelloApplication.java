package cl.duoc.trekrent;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("trekrent-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 680);
        stage.setTitle("TrekRent - Gestión de Arriendos Outdoor");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}