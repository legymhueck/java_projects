package de.micleh.snake;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public record Apple(int x, int y, int size) {

    public void draw(GraphicsContext gc) {
        gc.setFill(Color.RED);
        gc.fillOval(x, y, size, size);
    }
}
