package de.micleh.minesweeper;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class Controller {
    private Stage stage;

    @FXML
    private TextField tf_percentBombs;

    @FXML
    private TextField tf_width;

    @FXML
    private TextField tf_height;

    @FXML
    public void onActionSpielStarten() {
        try {
            Minesweeper minesweeper = new Minesweeper(
                parsePercentBombs(),
                parseBoardDimension(tf_height, "Höhe"),
                parseBoardDimension(tf_width, "Breite")
            );
            Scene minesweeperScene = minesweeper.createScene();

            stage.setScene(minesweeperScene);
            stage.setTitle("Minesweeper");
            stage.setResizable(false);
            stage.show();
        } catch (IllegalArgumentException exception) {
            showValidationError(exception.getMessage());
        }
    }

    public void setPrimaryStage(Stage primaryStage) {
        stage = primaryStage;
    }

    private int parsePercentBombs() {
        int percentBombs = parseRequiredInt(tf_percentBombs, "Bombenanteil");
        if (percentBombs < 0 || percentBombs > 100) {
            throw new IllegalArgumentException("Der Bombenanteil muss zwischen 0 und 100 liegen.");
        }
        return percentBombs;
    }

    private int parseBoardDimension(TextField field, String fieldName) {
        int size = parseRequiredInt(field, fieldName);
        if (size < Minesweeper.TILE_SIZE || size % Minesweeper.TILE_SIZE != 0) {
            throw new IllegalArgumentException(
                fieldName + " muss mindestens " + Minesweeper.TILE_SIZE + " sein und ein Vielfaches davon."
            );
        }
        return size;
    }

    private int parseRequiredInt(TextField field, String fieldName) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " darf nicht leer sein.");
        }

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " muss eine ganze Zahl sein.", exception);
        }
    }

    private void showValidationError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ungültige Eingabe");
        alert.setHeaderText("Die Spieloptionen sind nicht gültig.");
        alert.setContentText(message);
        alert.showAndWait();
    }
}