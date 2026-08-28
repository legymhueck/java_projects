package de.micleh.backtracking;

import java.nio.file.Files;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class BacktrackingStart extends Application {
    private final int width;
    private final int height;
    private final int simulationWidth;
    private final int simulationHeight;

    public BacktrackingStart() {
        width = 780;
        height = 780;
        simulationWidth = 20;
        simulationHeight = 20;
    }

    @Override
    public void start(Stage pStage) {
        MainView mainView = new MainView(width, height, simulationWidth, simulationHeight);
        Scene scene = new Scene(mainView, width, height + mainView.getToolBarHeight());

        pStage.getIcons().add(loadLogo());
        pStage.setTitle("MicLeh - Backtracking");
        pStage.setScene(scene);
        pStage.setResizable(false);
        pStage.show();

        mainView.draw();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private static Image loadLogo() {
        Path logoPath = Path.of("assets/logo.png");
        if (!Files.exists(logoPath)) {
            logoPath = Path.of("../assets/logo.png");
        }
        return new Image(logoPath.toUri().toString());
    }
}
