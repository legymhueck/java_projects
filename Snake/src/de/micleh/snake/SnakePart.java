package de.micleh.snake;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public record SnakePart(int x, int y, int size) {

    public void draw(GraphicsContext gc) {
        gc.setFill(Color.DARKGREEN);
        gc.fillRect(x, y, size, size);
    }
}
