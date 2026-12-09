package cl.duoc.audionorte;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl.duoc.audionorte.view/main-view.fxml")
        );
        Scene scene = new Scene(loader.load(), 1020, 650);
        stage.setTitle("Audio Norte");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}