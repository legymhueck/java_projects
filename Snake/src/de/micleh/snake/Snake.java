package de.micleh.snake;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;

public class Snake {

    private final List<SnakePart> parts;
    private final int partSize;
    private final int maxX;
    private final int maxY;
    private Direction direction;
    private boolean eaten;

    public Snake(int x, int y, int partSize, int maxX, int maxY) {
        this.partSize  = partSize;
        this.maxX      = maxX;
        this.maxY      = maxY;
        this.direction = Direction.LEFT;
        this.eaten     = false;

        parts = new ArrayList<>();
        parts.add(new SnakePart(x, y, partSize));
        parts.add(new SnakePart(x + partSize, y, partSize));
    }

    public void draw(GraphicsContext gc) {
        for (var part : parts) {
            part.draw(gc);
        }
    }

    public boolean move(Apple apple) {
        eaten = false;
        if (canMove()) {
            eatApple(apple);
            if (!eaten) {
                moveParts();
            }
            return true;
        }
        return false;
    }

    public int length() {
        return parts.size();
    }

    public boolean contains(int x, int y) {
        return parts.stream().anyMatch(p -> p.x() == x && p.y() == y);
    }

    private boolean canMove() {
        var head = parts.getFirst();
        int newX = head.x() + direction.dx() * partSize;
        int newY = head.y() + direction.dy() * partSize;

        return newX >= 0 && newX + partSize <= maxX
            && newY >= 0 && newY + partSize <= maxY
            && !contains(newX, newY);
    }

    private void moveParts() {
        var head = parts.getFirst();
        int newX = head.x() + direction.dx() * partSize;
        int newY = head.y() + direction.dy() * partSize;

        for (int i = 0; i < parts.size(); i++) {
            var part = parts.get(i);
            int tx = part.x();
            int ty = part.y();
            parts.set(i, new SnakePart(newX, newY, partSize));
            newX = tx;
            newY = ty;
        }
    }

    private void eatApple(Apple apple) {
        var head = parts.getFirst();
        int newX = head.x() + direction.dx() * partSize;
        int newY = head.y() + direction.dy() * partSize;

        if (newX == apple.x() && newY == apple.y()) {
            parts.addFirst(new SnakePart(newX, newY, partSize));
            eaten = true;
        }
    }

    /** Turn the snake; only perpendicular direction changes are accepted. */
    public void turn(Direction newDirection) {
        if (direction.isHorizontal() && newDirection.isVertical()
                || direction.isVertical() && newDirection.isHorizontal()) {
            direction = newDirection;
        }
    }

    public boolean hasEaten() {
        return eaten;
    }
}
