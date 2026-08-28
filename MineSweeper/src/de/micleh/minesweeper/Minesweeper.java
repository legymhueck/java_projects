package de.micleh.minesweeper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Pane;

public class Minesweeper {

    public static final int TILE_SIZE = 40;

    private final RandomGenerator random = RandomGenerator.getDefault();
    private final int width;
    private final int height;
    private final int percentBombs;
    private final int xTiles;
    private final int yTiles;
    private final Tile[][] grid;

    private Pane minesweeperPane;
    private int mineCount;
    private int openCount;
    private boolean stopped;
    private boolean firstOpen;

    public Minesweeper(int percentBombs, int height, int width) {
        this.percentBombs = percentBombs;
        this.height = height;
        this.width = width;

        xTiles = width / TILE_SIZE;
        yTiles = height / TILE_SIZE;

        grid = new Tile[xTiles][yTiles];
    }

    public Scene createScene() {
        minesweeperPane = new Pane();
        minesweeperPane.setPrefSize(width, height);

        resetMineField();
        calculateNeighbourMines();

        return new Scene(minesweeperPane);
    }

    private void resetMineField() {
        minesweeperPane.getChildren().clear();
        stopped = false;
        firstOpen = true;
        openCount = 0;
        mineCount = 0;

        for (int y = 0; y < yTiles; y++) {
            for (int x = 0; x < xTiles; x++) {
                Tile tile = new Tile(x, y, TILE_SIZE, random.nextInt(100) < percentBombs, this);

                if (tile.hasMine()) {
                    mineCount++;
                }

                grid[x][y] = tile;
                minesweeperPane.getChildren().add(tile);
            }
        }
    }

    private void calculateNeighbourMines() {
        for (int y = 0; y < yTiles; y++) {
            for (int x = 0; x < xTiles; x++) {
                Tile tile = grid[x][y];
                if (!tile.hasMine()) {
                    tile.setNeighbourMineCount(getNeighbours(tile, true).size());
                }
            }
        }
    }

    private List<Tile> getNeighbours(Tile tile, boolean minesOnly) {
        List<Tile> neighbours = new ArrayList<>();

        int tileX = tile.getX();
        int tileY = tile.getY();

        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
                if (xOffset == 0 && yOffset == 0) {
                    continue;
                }

                int neighbourX = tileX + xOffset;
                int neighbourY = tileY + yOffset;

                boolean isXInside = neighbourX >= 0 && neighbourX < xTiles;
                boolean isYInside = neighbourY >= 0 && neighbourY < yTiles;

                if (isXInside && isYInside) {
                    Tile neighbour = grid[neighbourX][neighbourY];
                    if (!minesOnly || neighbour.hasMine()) {
                        neighbours.add(neighbour);
                    }
                }
            }
        }

        return neighbours;
    }

    public void openTile(Tile tile) {
        if (stopped || tile.isOpen() || tile.isFlagged()) {
            return;
        }

        if (firstOpen) {
            firstOpen = false;
            if (tile.hasMine()) {
                tile.removeMine();
                mineCount--;
                calculateNeighbourMines();
            }
        }

        tile.openWithoutUpdate(true);
        updateTileOpen(tile);
    }

    private void updateTileOpen(Tile tile) {
        if (stopped) {
            return;
        }

        openCount++;
        if (tile.isEmpty()) {
            Deque<Tile> tilesToOpen = new ArrayDeque<>();
            tilesToOpen.add(tile);

            while (!tilesToOpen.isEmpty()) {
                Tile current = tilesToOpen.removeFirst();
                for (Tile neighbour : getNeighbours(current, false)) {
                    if (!neighbour.isOpen() && !neighbour.isFlagged()) {
                        neighbour.openWithoutUpdate(true);
                        openCount++;
                        if (neighbour.isEmpty()) {
                            tilesToOpen.addLast(neighbour);
                        }
                    }
                }
            }
        } else if (tile.hasMine()) {
            openAllTiles();
            alert("Game Over!", "Schade! Versuchen Sie es noch einmal.");
        }

        if (!stopped && openCount + mineCount == xTiles * yTiles) {
            openAllTiles();
            alert("Gewonnen!", "Herzlichen Glückwunsch!");
        }
    }

    public void checkRestart() {
        if (stopped) {
            resetMineField();
            calculateNeighbourMines();
        }
    }

    private void openAllTiles() {
        stopped = true;
        for (int y = 0; y < yTiles; y++) {
            for (int x = 0; x < xTiles; x++) {
                grid[x][y].openWithoutUpdate(false);
            }
        }
    }

    private void alert(String title, String headerText) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        alert.setContentText("Was möchten Sie tun?");

        ButtonType buttonTypeNewGame = new ButtonType("Neues Spiel");
        ButtonType buttonTypeClose = new ButtonType("Beenden");
        alert.getButtonTypes().setAll(buttonTypeNewGame, buttonTypeClose);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == buttonTypeClose) {
                Platform.exit();
            } else if (result.get() == buttonTypeNewGame) {
                checkRestart();
            }
        }
    }
}