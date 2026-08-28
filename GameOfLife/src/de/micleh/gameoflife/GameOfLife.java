package de.micleh.gameoflife;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class GameOfLife extends Application {
    // Constants
    private static final int DEFAULT_ROWS = 30;
    private static final int DEFAULT_COLS = 30;
    private static final int MAX_ROWS = 50;
    private static final int MAX_COLS = 50;
    private static final int CELL_SIZE = 20;
    private static final double DEFAULT_ALIVE_PERCENTAGE = 20.0;
    private static final long DEFAULT_SPEED_MS = 300;

    // Game state
    private int rows = DEFAULT_ROWS;
    private int cols = DEFAULT_COLS;
    private Rectangle[][] cellGrid;
    private GridPane grid;
    private AnimationTimer timer;
    private boolean isRunning = false;
    private long generationCount = 0;
    private long simulationSpeedMs = DEFAULT_SPEED_MS;

    // UI components
    private TextField speedField;
    private TextField percentField;
    private TextField rowsField;
    private TextField colsField;
    private Button startStopButton;
    private Label statsLabel;
    private ComboBox<String> patternSelector;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // Statistics display
        statsLabel = new Label("Generation: 0 | Population: 0");
        statsLabel.setStyle("-fx-font-weight: bold");

        // Create grid
        grid = new GridPane();
        grid.setStyle("-fx-background-color: white; -fx-border-color: gray; -fx-border-width: 1px;");

        // Create size controls
        HBox sizeControls = createSizeControls();

        // Create main controls
        HBox mainControls = createMainControls();

        // Create pattern controls
        HBox patternControls = createPatternControls();

        // Initialize the grid
        cellGrid = new Rectangle[rows][cols];
        initializeGrid();

        root.getChildren().addAll(statsLabel, grid, sizeControls, mainControls, patternControls);

        Scene scene = new Scene(root);
        // Add CSS styles
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("gameoflife.css")).toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Conway's Game of Life");
        primaryStage.show();

        // Initialize animation timer
        timer = new AnimationTimer() {
            private long lastUpdate = 0;

            @Override
            public void handle(long now) {
                simulationSpeedMs = getPositiveLongOrFallback(speedField.getText(), simulationSpeedMs);
                if (now - lastUpdate >= simulationSpeedMs * 1_000_000) {
                    updateGrid();
                    lastUpdate = now;
                }
            }
        };
    }

    private HBox createSizeControls() {
        Label rowsLabel = new Label("Rows:");
        rowsField = new TextField(String.valueOf(rows));
        rowsField.setPrefWidth(60);

        Label colsLabel = new Label("Columns:");
        colsField = new TextField(String.valueOf(cols));
        colsField.setPrefWidth(60);

        Button resizeButton = new Button("Resize Grid");
        resizeButton.getStyleClass().add("game-button");
        resizeButton.setOnAction(e -> resizeGrid());

        HBox controls = new HBox(10, rowsLabel, rowsField, colsLabel, colsField, resizeButton);
        controls.setPadding(new Insets(5));
        return controls;
    }

    private HBox createMainControls() {
        Button fillButton = new Button("Random Fill");
        fillButton.getStyleClass().add("game-button");

        startStopButton = new Button("Start");
        startStopButton.getStyleClass().add("game-button");

        Button stepButton = new Button("Step");
        stepButton.getStyleClass().add("game-button");

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("game-button");

        Label speedLabel = new Label("Speed (ms):");
        speedField = new TextField(String.valueOf(DEFAULT_SPEED_MS));
        speedField.setPrefWidth(60);

        Label percentLabel = new Label("Fill %:");
        percentField = new TextField(String.valueOf(DEFAULT_ALIVE_PERCENTAGE));
        percentField.setPrefWidth(60);

        fillButton.setOnAction(e -> {
            double percent = getValidatedPercentage(percentField, DEFAULT_ALIVE_PERCENTAGE, true);
            randomFill(percent);
        });

        startStopButton.setOnAction(e -> toggleSimulation());

        stepButton.setOnAction(e -> updateGrid());

        clearButton.setOnAction(e -> {
            clearGrid();
            generationCount = 0;
            updateStatistics();
        });

        HBox controls = new HBox(10, fillButton, startStopButton, stepButton, clearButton,
                               speedLabel, speedField, percentLabel, percentField);
        controls.setPadding(new Insets(5));
        return controls;
    }

    private HBox createPatternControls() {
        patternSelector = new ComboBox<>();
        patternSelector.getItems().addAll(
            "Select Pattern...", "Glider", "Blinker", "Beacon", "Pulsar", "Gosper Glider Gun"
        );
        patternSelector.getSelectionModel().selectFirst();

        Button applyPatternButton = new Button("Apply Pattern");
        applyPatternButton.getStyleClass().add("game-button");
        applyPatternButton.setOnAction(e -> applySelectedPattern());

        Button saveButton = new Button("Save Pattern");
        saveButton.getStyleClass().add("game-button");
        saveButton.setOnAction(e -> savePattern());

        Button loadButton = new Button("Load Pattern");
        loadButton.getStyleClass().add("game-button");
        loadButton.setOnAction(e -> loadPattern());

        HBox controls = new HBox(10, patternSelector, applyPatternButton, saveButton, loadButton);
        controls.setPadding(new Insets(5));
        return controls;
    }

    private void initializeGrid() {
        grid.getChildren().clear();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Rectangle cell = new Rectangle(CELL_SIZE, CELL_SIZE);
                cell.setFill(Color.WHITE);
                cell.setStroke(Color.LIGHTGRAY);

                // Add click event to toggle cell state
                cell.setOnMouseClicked(this::handleCellClick);

                grid.add(cell, j, i);
                cellGrid[i][j] = cell;
            }
        }

        updateStatistics();
    }

    private void handleCellClick(MouseEvent event) {
        Rectangle cell = (Rectangle) event.getSource();
        // Toggle cell state
        if (cell.getFill().equals(Color.WHITE)) {
            cell.setFill(Color.BLACK);
        } else {
            cell.setFill(Color.WHITE);
        }

        updateStatistics();
    }

    private void randomFill(double percentage) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cellGrid[i][j].setFill(Math.random() < percentage / 100 ? Color.BLACK : Color.WHITE);
            }
        }
        generationCount = 0;
        updateStatistics();
    }

    private void clearGrid() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cellGrid[i][j].setFill(Color.WHITE);
            }
        }
        updateStatistics();
    }

    private void updateGrid() {
        boolean[][] nextGen = new boolean[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int liveNeighbors = countLiveNeighbors(i, j);
                boolean isAlive = cellGrid[i][j].getFill().equals(Color.BLACK);

                if (isAlive && (liveNeighbors == 2 || liveNeighbors == 3)) {
                    nextGen[i][j] = true;
                } else if (!isAlive && liveNeighbors == 3) {
                    nextGen[i][j] = true;
                }
            }
        }

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cellGrid[i][j].setFill(nextGen[i][j] ? Color.BLACK : Color.WHITE);
            }
        }

        generationCount++;
        updateStatistics();
    }

    private int countLiveNeighbors(int row, int col) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int newRow = (row + i + rows) % rows;
                int newCol = (col + j + cols) % cols;
                if (cellGrid[newRow][newCol].getFill().equals(Color.BLACK)) {
                    count++;
                }
            }
        }
        return count;
    }

    private void resizeGrid() {
        // Get new dimensions
        int newRows = getValidatedDimension(rowsField, rows, "Rows", MAX_ROWS);
        int newCols = getValidatedDimension(colsField, cols, "Columns", MAX_COLS);

        stopSimulation();

        // Update dimensions
        rows = newRows;
        cols = newCols;

        // Recreate grid
        cellGrid = new Rectangle[rows][cols];
        initializeGrid();

        // Reset generation counter
        generationCount = 0;
        updateStatistics();
    }

    private void updateStatistics() {
        int population = countPopulation();
        statsLabel.setText(String.format("Generation: %d | Population: %d", generationCount, population));
    }

    private int countPopulation() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cellGrid[i][j].getFill().equals(Color.BLACK)) {
                    count++;
                }
            }
        }
        return count;
    }

    private void toggleSimulation() {
        if (isRunning) {
            stopSimulation();
        } else {
            startSimulation();
        }
    }

    private void startSimulation() {
        simulationSpeedMs = getValidatedPositiveLong(speedField, simulationSpeedMs, "Speed (ms)", true);
        timer.start();
        isRunning = true;
        startStopButton.setText("Stop");
    }

    private void stopSimulation() {
        if (timer != null) {
            timer.stop();
        }
        isRunning = false;
        if (startStopButton != null) {
            startStopButton.setText("Start");
        }
    }

    private int getValidatedPositiveInt(TextField field, int fallbackValue, String fieldName) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            field.setText(String.valueOf(fallbackValue));
            showError("Invalid " + fieldName, fieldName + " must be a whole number greater than 0.");
            return fallbackValue;
        }
    }

    private int getValidatedDimension(TextField field, int fallbackValue, String fieldName, int maximum) {
        int value = getValidatedPositiveInt(field, fallbackValue, fieldName);
        if (value > maximum) {
            field.setText(String.valueOf(fallbackValue));
            showError("Invalid " + fieldName, fieldName + " must be at most " + maximum + ".");
            return fallbackValue;
        }
        return value;
    }

    private long getValidatedPositiveLong(TextField field, long fallbackValue, String fieldName, boolean showAlert) {
        try {
            long value = Long.parseLong(field.getText().trim());
            if (value <= 0) {
                throw new NumberFormatException();
            }
            field.setText(String.valueOf(value));
            return value;
        } catch (NumberFormatException e) {
            field.setText(String.valueOf(fallbackValue));
            if (showAlert) {
                showError("Invalid " + fieldName, fieldName + " must be a whole number greater than 0.");
            }
            return fallbackValue;
        }
    }

    private long getPositiveLongOrFallback(String rawValue, long fallbackValue) {
        try {
            long value = Long.parseLong(rawValue.trim());
            return value > 0 ? value : fallbackValue;
        } catch (NumberFormatException e) {
            return fallbackValue;
        }
    }

    private double getValidatedPercentage(TextField field, double fallbackValue, boolean showAlert) {
        try {
            double value = Double.parseDouble(field.getText().trim());
            if (value < 0 || value > 100) {
                throw new NumberFormatException();
            }
            field.setText(String.valueOf(value));
            return value;
        } catch (NumberFormatException e) {
            field.setText(String.valueOf(fallbackValue));
            if (showAlert) {
                showError("Invalid Fill Percentage", "Fill % must be a number between 0 and 100.");
            }
            return fallbackValue;
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(primaryStage);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void applySelectedPattern() {
        clearGrid();
        String pattern = patternSelector.getValue();

        switch (pattern) {
            case "Glider" -> applyGlider();
            case "Blinker" -> applyBlinker();
            case "Beacon" -> applyBeacon();
            case "Pulsar" -> applyPulsar();
            case "Gosper Glider Gun" -> applyGosperGliderGun();
            default -> {
            }
        }

        generationCount = 0;
        updateStatistics();
    }

    private void applyGlider() {
        // Place a glider in the top-left corner
        int centerRow = 5;
        int centerCol = 5;

        setCellState(centerRow, centerCol);
        setCellState(centerRow, centerCol+1);
        setCellState(centerRow, centerCol+2);
        setCellState(centerRow-1, centerCol+2);
        setCellState(centerRow-2, centerCol+1);
    }

    private void applyBlinker() {
        // Place a blinker in the center
        int centerRow = rows / 2;
        int centerCol = cols / 2;

        setCellState(centerRow, centerCol-1);
        setCellState(centerRow, centerCol);
        setCellState(centerRow, centerCol+1);
    }

    private void applyBeacon() {
        // Place a beacon in the center
        int centerRow = rows / 2;
        int centerCol = cols / 2;

        setCellState(centerRow-1, centerCol-1);
        setCellState(centerRow-1, centerCol);
        setCellState(centerRow, centerCol-1);
        setCellState(centerRow, centerCol);
        setCellState(centerRow+1, centerCol+1);
        setCellState(centerRow+1, centerCol+2);
        setCellState(centerRow+2, centerCol+1);
        setCellState(centerRow+2, centerCol+2);
    }

    private void applyPulsar() {
        int centerRow = rows / 2;
        int centerCol = cols / 2;

        // Apply pulsar pattern (it's large, so make sure your grid is big enough)
        int[][] coordinates = {
            {-6, -4}, {-6, -3}, {-6, -2}, {-6, 2}, {-6, 3}, {-6, 4},
            {-4, -6}, {-4, -1}, {-4, 1}, {-4, 6},
            {-3, -6}, {-3, -1}, {-3, 1}, {-3, 6},
            {-2, -6}, {-2, -1}, {-2, 1}, {-2, 6},
            {-1, -4}, {-1, -3}, {-1, -2}, {-1, 2}, {-1, 3}, {-1, 4},
            {1, -4}, {1, -3}, {1, -2}, {1, 2}, {1, 3}, {1, 4},
            {2, -6}, {2, -1}, {2, 1}, {2, 6},
            {3, -6}, {3, -1}, {3, 1}, {3, 6},
            {4, -6}, {4, -1}, {4, 1}, {4, 6},
            {6, -4}, {6, -3}, {6, -2}, {6, 2}, {6, 3}, {6, 4}
        };

        for (int[] coordinate : coordinates) {
            setCellState(centerRow + coordinate[0], centerCol + coordinate[1]);
        }
    }

    private void applyGosperGliderGun() {
        ensureGridSize(19, 46);

        // Place a Gosper Glider Gun in the top-left corner
        int offsetRow = 10;
        int offsetCol = 10;

        int[][] coordinates = {
            {0, 24},
            {1, 22}, {1, 24},
            {2, 12}, {2, 13}, {2, 20}, {2, 21}, {2, 34}, {2, 35},
            {3, 11}, {3, 15}, {3, 20}, {3, 21}, {3, 34}, {3, 35},
            {4, 0}, {4, 1}, {4, 10}, {4, 16}, {4, 20}, {4, 21},
            {5, 0}, {5, 1}, {5, 10}, {5, 14}, {5, 16}, {5, 17}, {5, 22}, {5, 24},
            {6, 10}, {6, 16}, {6, 24},
            {7, 11}, {7, 15},
            {8, 12}, {8, 13}
        };

        for (int[] coordinate : coordinates) {
            setCellState(offsetRow + coordinate[0], offsetCol + coordinate[1]);
        }
    }

    private void ensureGridSize(int minimumRows, int minimumCols) {
        if (rows >= minimumRows && cols >= minimumCols) {
            return;
        }

        stopSimulation();
        rows = Math.max(rows, minimumRows);
        cols = Math.max(cols, minimumCols);
        rowsField.setText(String.valueOf(rows));
        colsField.setText(String.valueOf(cols));
        cellGrid = new Rectangle[rows][cols];
        initializeGrid();
    }

    private void setCellState(int row, int col) {
        // Check if coordinates are valid
        if (row >= 0 && row < rows && col >= 0 && col < cols) {
            cellGrid[row][col].setFill(Color.BLACK);
        }
    }

    private void savePattern() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Game Pattern");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Game of Life Files", "*.gol")
        );

        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            Path path = file.toPath();
            try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            )) {
                writer.write(rows + "," + cols);
                writer.newLine();
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        writer.write(cellGrid[i][j].getFill().equals(Color.BLACK) ? "1" : "0");
                        if (j < cols - 1) {
                            writer.write(",");
                        }
                    }
                    writer.newLine();
                }
            } catch (IOException e) {
                showError("Save Failed", "Unable to save pattern: " + e.getMessage());
            }
        }
    }

    private void loadPattern() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Game Pattern");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Game of Life Files", "*.gol")
        );

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            Path path = file.toPath();
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String dimensionsLine = reader.readLine();
                if (dimensionsLine == null) {
                    throw new IOException("Pattern file is empty.");
                }

                String[] dimensions = dimensionsLine.split(",");
                if (dimensions.length != 2) {
                    throw new IOException("Pattern header must contain exactly two values: rows,cols.");
                }

                int fileRows = parsePatternDimension(dimensions[0], "rows");
                int fileCols = parsePatternDimension(dimensions[1], "columns");
                boolean[][] loadedCells = readPatternCells(reader, fileRows, fileCols);

                stopSimulation();

                // Update dimensions fields
                rowsField.setText(String.valueOf(fileRows));
                colsField.setText(String.valueOf(fileCols));

                // Resize grid to match file
                rows = fileRows;
                cols = fileCols;
                cellGrid = new Rectangle[rows][cols];
                initializeGrid();

                // Load cell states
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (loadedCells[i][j]) {
                            cellGrid[i][j].setFill(Color.BLACK);
                        }
                    }
                }

                // Reset generation counter
                generationCount = 0;
                updateStatistics();

            } catch (IOException | NumberFormatException e) {
                showError("Load Failed", "Unable to load pattern: " + e.getMessage());
            }
        }
    }

    private int parsePatternDimension(String value, String dimensionName) throws IOException {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed <= 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IOException("Pattern " + dimensionName + " must be a whole number greater than 0.");
        }
    }

    private boolean[][] readPatternCells(BufferedReader reader, int fileRows, int fileCols) throws IOException {
        boolean[][] loadedCells = new boolean[fileRows][fileCols];

        for (int row = 0; row < fileRows; row++) {
            String line = reader.readLine();
            if (line == null) {
                throw new IOException("Pattern ended before row " + (row + 1) + ".");
            }

            String[] cells = line.split(",");
            if (cells.length != fileCols) {
                throw new IOException(
                    "Row " + (row + 1) + " contains " + cells.length + " columns; expected " + fileCols + "."
                );
            }

            for (int col = 0; col < fileCols; col++) {
                String cellValue = cells[col].trim();
                if ("1".equals(cellValue)) {
                    loadedCells[row][col] = true;
                } else if (!"0".equals(cellValue)) {
                    throw new IOException(
                        "Invalid cell value '" + cellValue + "' at row " + (row + 1) + ", column " + (col + 1) + "."
                    );
                }
            }
        }

        String extraLine;
        while ((extraLine = reader.readLine()) != null) {
            if (!extraLine.trim().isEmpty()) {
                throw new IOException("Pattern file contains more rows than declared in the header.");
            }
        }

        return loadedCells;
    }

    public static void main(String[] args) {
        launch(args);
    }
}