package de.micleh.minesweeper;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class MinesweeperApp extends Application {
    private static final String SCENE_RESOURCE = "/Scene.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        URL sceneResource = MinesweeperApp.class.getResource(SCENE_RESOURCE);
        if (sceneResource == null) {
            throw new IllegalStateException("Missing FXML resource: " + SCENE_RESOURCE);
        }

        FXMLLoader loader = new FXMLLoader(sceneResource);
        Parent rootScene = loader.load();
        Controller controller = loader.getController();
        controller.setPrimaryStage(stage);

        stage.setScene(new Scene(rootScene));
        stage.setTitle("Minesweeper Spiele-Optionen");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}