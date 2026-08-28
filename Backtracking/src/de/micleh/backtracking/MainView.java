package de.micleh.backtracking;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.transform.Affine;
import javafx.stage.FileChooser;

class MainView extends VBox {
    private static final int MIN_SPEED = 1;
    private static final int MAX_SPEED = 100;
    private static final int DEFAULT_SPEED = 50;
    private static final int MIN_PERCENT = 0;
    private static final int MAX_PERCENT = 100;
    private static final int DEFAULT_PERCENT = 25;
    private static final int MAX_DELAY_MS = 200;

    private final Canvas canvas;
    private final ToolBar toolBar;
    private final Board board;
    private final Affine affine;
    private final TextField tf_percent;
    private final TextField tf_speed = new TextField(Integer.toString(DEFAULT_SPEED));
    private volatile boolean solving;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public MainView(int pWidth, int pHeight, int pSimulationWidth, int pSimulationHeight) {
        board = new Board(pSimulationWidth, pSimulationHeight);

        affine = new Affine();
        affine.appendScale((double) pWidth / pSimulationWidth, (double) pHeight / pSimulationHeight);

        toolBar = new ToolBar();
        toolBar.setPrefHeight(40);
        Button b_play = new Button("play");

        b_play.setOnAction(event -> {
            if (solving) {
                return;
            }

            int speed = parseBoundedInt(tf_speed, MIN_SPEED, MAX_SPEED, DEFAULT_SPEED);
            int delayMs = speedToDelayMs(speed);
            solving = true;
            b_play.setDisable(true);

            executor.execute(() -> {
                try {
                    findWay(0, 0, true, delayMs);
                } finally {
                    solving = false;
                    Platform.runLater(() -> b_play.setDisable(false));
                }
            });
        });

        Button b_stop = new Button("stop");
        b_stop.setOnAction(event -> {
            board.stop();
        });

        Button b_new = new Button("new");
        b_new.setOnAction(event -> paintBlackRectangle());

        Button b_clear = new Button("clear");
        b_clear.setOnAction(event -> clearBoard());

        Button b_save = new Button("save");
        b_save.setOnAction(event -> saveBoard());

        Button b_load = new Button("load");
        b_load.setOnAction(event -> loadBoard());

        Button b_debug = new Button();
        updateDebugButtonText(b_debug);
        b_debug.setOnAction(event -> {
            DebugConfig.setFlowEnabled(!DebugConfig.isFlowEnabled());
            updateDebugButtonText(b_debug);
        });

        Text t_percent = new Text("Percent:");
        tf_percent = new TextField();
        tf_percent.setText(Integer.toString(DEFAULT_PERCENT));
        tf_percent.setPrefWidth(30);

        Text t_speed = new Text("Speed (1-100):");
        tf_speed.setPrefWidth(50);

        toolBar.getItems().addAll(b_new, b_play, b_clear, b_stop, b_save, b_load, b_debug, t_percent, tf_percent, t_speed, tf_speed);

        canvas = new Canvas(pWidth, pHeight);
        getChildren().addAll(toolBar, canvas);
    }

    private boolean findWay(int pX, int pY, boolean pReset, int pDelayMs) {
        if (pReset) {
            board.reset();
            Platform.runLater(this::draw);
        }

        if (board.isStopped())
            return false;

        debugFlow("FindWay: (" + pX + " , " + pY + ")");
        board.setState(pX, pY, State.POSSIBLE);
        Platform.runLater(() -> drawCell(pX, pY));

        if (pDelayMs > 0) {
            try {
                Thread.sleep(pDelayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        if (board.isTargetFound(pX, pY)) {
            return true;
        } else if ((board.stepPossible(pX + 1, pY) && findWay(pX + 1, pY, false, pDelayMs)) ||
                (board.stepPossible(pX, pY + 1) && findWay(pX, pY + 1, false, pDelayMs)) ||
                (board.stepPossible(pX - 1, pY) && findWay(pX - 1, pY, false, pDelayMs)) ||
                (board.stepPossible(pX, pY - 1) && findWay(pX, pY - 1, false, pDelayMs))) {
            debugFlow("OK: (" + pX + " , " + pY + ")");
            return true;

        } else {
            if (!board.isStopped()) {
                debugFlow("FAIL: (" + pX + " , " + pY + ")");
                board.setState(pX, pY, State.IMPOSSIBLE);
                Platform.runLater(() -> drawCell(pX, pY));
            }
            return false;
        }
    }

    private void paintBlackRectangle() {
        clearBoard();
        double percent = parseBoundedInt(tf_percent, MIN_PERCENT, MAX_PERCENT, DEFAULT_PERCENT);

        for (int i = 0; i < board.getBoardWidth(); i++) {
            for (int j = 0; j < board.getBoardHeight(); j++) {

                if ((i == 0 && j == 0) || (i == board.getBoardWidth() - 1 && j == board.getBoardHeight() - 1)) {
                    // oben links oder unten rechts ist immer frei
                    board.setState(i, j, State.FREE);
                } else if (Math.random() < percent / 100) {
                    board.setState(i, j, State.BLOCKED);
                }
            }
        }
        draw();
    }

    private void loadBoard() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Board File");
        fileChooser.setInitialDirectory(getSaveDirectory());
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File file = fileChooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            try {
                board.loadBoardFromFile(file.getAbsolutePath());
                draw();
            } catch (IOException e) {
                System.out.println("Error Loading Board!: " + e.getMessage());
            }
        }
    }

    private void saveBoard() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Board File");
        fileChooser.setInitialDirectory(getSaveDirectory());
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                board.saveBoardToFile(file.getAbsolutePath());
            } catch (IOException e) {
                System.out.println("Error Saving Board!: " + e.getMessage());
            }
        }
    }

    private File getSaveDirectory() {
        File savesDirectory = new File(System.getProperty("user.dir"), "saves");
        return savesDirectory.isDirectory() ? savesDirectory : new File(System.getProperty("user.dir"));
    }

    private void clearBoard() {
        for (int x = 0; x < board.getBoardWidth(); x++) {
            for (int y = 0; y < board.getBoardHeight(); y++) {
                board.setState(x, y, State.FREE);
            }
        }
        draw();
    }

    void draw() {
        // GraphicsContext vom Canvas holen
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setTransform(affine);

        gc.setFill(Color.BEIGE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());


        for (int x = 0; x < board.getBoardWidth(); x++) {
            for (int y = 0; y < board.getBoardHeight(); y++) {
                drawCell(x, y);
            }
        }

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(0.05);
        for (int x = 0; x <= board.getBoardWidth(); x++) {
            gc.strokeLine(x, 0, x, board.getBoardHeight());
        }
        for (int y = 0; y <= board.getBoardHeight(); y++) {
            gc.strokeLine(0, y, board.getBoardWidth(), y);
        }
    }

    private int parseBoundedInt(TextField pField, int pMin, int pMax, int pFallback) {
        int parsed;
        try {
            parsed = Integer.parseInt(pField.getText().trim());
        } catch (NumberFormatException e) {
            parsed = pFallback;
        }

        parsed = Math.max(pMin, Math.min(pMax, parsed));
        pField.setText(Integer.toString(parsed));
        return parsed;
    }

    private int speedToDelayMs(int pSpeed) {
        double ratio = (pSpeed - MIN_SPEED) / (double) (MAX_SPEED - MIN_SPEED);
        return (int) Math.round(MAX_DELAY_MS * (1.0 - ratio));
    }

    private void debugFlow(String pMessage) {
        if (DebugConfig.isFlowEnabled()) {
            System.out.println(pMessage);
        }
    }

    private void updateDebugButtonText(Button pDebugButton) {
        pDebugButton.setText(DebugConfig.isFlowEnabled() ? "debug: on" : "debug: off");
    }

    private void drawCell(int pX, int pY) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setTransform(affine);

        switch (board.getState(pX, pY)) {
            case POSSIBLE -> { gc.setFill(Color.GREEN); gc.fillRect(pX, pY, 1, 1); }
            case IMPOSSIBLE -> { gc.setFill(Color.RED); gc.fillRect(pX, pY, 1, 1); }
            case BLOCKED -> { gc.setFill(Color.BLACK); gc.fillRect(pX, pY, 1, 1); }
            case FREE -> {}
        }

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(0.05);
        gc.strokeLine(pX, pY, pX + 1, pY);
        gc.strokeLine(pX, pY, pX, pY + 1);
        gc.strokeLine(pX, pY + 1, pX + 1, pY + 1);
        gc.strokeLine(pX + 1, pY, pX + 1, pY + 1);
    }

    public int getToolBarHeight() {
        return (int) toolBar.getPrefHeight();
    }
}