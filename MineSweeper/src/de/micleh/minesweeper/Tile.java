package de.micleh.minesweeper;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

public class Tile extends StackPane {
    private static final Image FLAG_IMAGE = loadImage("/images/flag.png");
    private static final Image MINE_IMAGE = loadImage("/images/mine.png");

    private final int x;
    private final int y;
    private boolean hasMine;
    private final Minesweeper field;
    private final Rectangle border;
    private final Text text = new Text();
    private final ImageView flag = new ImageView();
    private final ImageView mine = new ImageView();

    private int neighbourMineCount;
    private boolean isOpen;
    private boolean isFlagged;

    public Tile(int x, int y, int size, boolean hasMine, Minesweeper field) {
        this.x = x;
        this.y = y;
        this.hasMine = hasMine;
        this.field = field;

        border = new Rectangle(size - 2, size - 2);
        setTranslateX(x * size);
        setTranslateY(y * size);

        border.setStroke(Color.LIGHTGRAY);
        border.setFill(Color.rgb(2, 16, 18));

        configureImageView(flag, FLAG_IMAGE, 25);
        configureImageView(mine, MINE_IMAGE, 25);

        text.setVisible(false);
        mine.setVisible(false);
        flag.setVisible(false);

        getChildren().addAll(border, text, flag, mine);

        setOnMouseClicked(mouseEvent -> {
            if (mouseEvent.getButton() == MouseButton.PRIMARY && !isFlagged) {
                open();
            } else if (mouseEvent.getButton() == MouseButton.SECONDARY && !isOpen) {
                flag();
            }
        });
    }

    public void flag() {
        if (isFlagged) {
            border.setFill(Color.DARKGREEN);
            text.setVisible(false);
            flag.setVisible(false);
        } else {
            border.setFill(Color.TRANSPARENT);
            flag.setVisible(true);
        }

        isFlagged = !isFlagged;
    }

    public void open() {
        field.openTile(this);
    }

    public void openWithoutUpdate(boolean markMines) {
        if (!isOpen) {
            isOpen = true;
            text.setVisible(true);

            if (isFlagged) {
                flag();
            }

            if (hasMine) {
                border.setFill(markMines ? Color.RED : Color.TRANSPARENT);
                mine.setVisible(true);
            } else {
                border.setFill(null);
            }
        }
    }

    public void setNeighbourMineCount(int neighbourMineCount) {
        this.neighbourMineCount = neighbourMineCount;
        text.setText(neighbourMineCount > 0 ? String.valueOf(neighbourMineCount) : "");
    }

    public boolean hasMine() {
        return hasMine;
    }

    public void removeMine() {
        hasMine = false;
        mine.setVisible(false);
    }

    public boolean isEmpty() {
        return neighbourMineCount == 0 && !hasMine;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    private static void configureImageView(ImageView imageView, Image image, double width) {
        imageView.setImage(image);
        imageView.setFitWidth(width);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);
    }

    private static Image loadImage(String resourcePath) {
        var resource = Tile.class.getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Missing image resource: " + resourcePath);
        }
        return new Image(resource.toExternalForm());
    }
}