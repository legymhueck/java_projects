package de.micleh.snake;

import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {

    private static final int CELL_SIZE     = 20;
    private static final int COLS          = 40;
    private static final int ROWS          = 20;
    private static final int WIDTH         = CELL_SIZE * COLS;
    private static final int HEIGHT        = CELL_SIZE * ROWS;
    private static final int INITIAL_SPEED = 10;

    private final Random random = new Random();

    private Snake   snake;
    private Apple   apple;
    private int     speed    = INITIAL_SPEED;
    private int     wait     = 0;
    private boolean gameOver = false;
    private boolean won      = false;

    private void run(Canvas canvas) {
        moveSnake();
        draw(canvas);
    }

    private void moveSnake() {
        if (gameOver) return;

        if (wait > 0) {
            wait--;
        } else if (snake.move(apple)) {
            if (snake.hasEaten()) {
                placeApple();
                if ((snake.length() - 2) % 5 == 0 && speed > 1) {
                    speed--;
                }
            }
            wait = speed;
        } else {
            gameOver = true;
        }
    }

    private void draw(Canvas canvas) {
        var gc = canvas.getGraphicsContext2D();
        gc.setFill(gameOver ? Color.LIGHTCORAL : Color.LIGHTYELLOW);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        snake.draw(gc);
        if (apple != null) {
            apple.draw(gc);
        }
        gc.setFill(Color.BLACK);
        gc.fillText("Score: " + (snake.length() - 2), 10, 20);
        if (gameOver) {
            gc.fillText(won ? "You win! Press Space or Enter to restart."
                    : "Game over! Press Space or Enter to restart.", 10, 40);
        }
    }

    private void handleKeyEvent(KeyEvent e) {
        if (gameOver) {
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                initGame();
            }
        } else {
            switch (e.getCode()) {
                case LEFT  -> snake.turn(Direction.LEFT);
                case RIGHT -> snake.turn(Direction.RIGHT);
                case UP    -> snake.turn(Direction.UP);
                case DOWN  -> snake.turn(Direction.DOWN);
                default    -> { /* ignore other keys */ }
            }
        }
    }

    private void placeApple() {
        if (snake.length() == COLS * ROWS) {
            apple = null;
            gameOver = true;
            won = true;
            return;
        }

        int appleX, appleY;
        do {
            appleX = random.nextInt(COLS) * CELL_SIZE;
            appleY = random.nextInt(ROWS) * CELL_SIZE;
        } while (snake.contains(appleX, appleY));

        apple = new Apple(appleX, appleY, CELL_SIZE);
    }

    private void initGame() {
        snake    = new Snake(WIDTH / 2, HEIGHT / 2, CELL_SIZE, WIDTH, HEIGHT);
        speed    = INITIAL_SPEED;
        wait     = 0;
        gameOver = false;
        won      = false;
        placeApple();
    }

    @Override
    public void start(Stage primaryStage) {
        initGame();

        var canvas = new Canvas(WIDTH, HEIGHT);
        canvas.setFocusTraversable(true);

        var timeline = new Timeline(new KeyFrame(Duration.millis(10), e -> run(canvas)));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        canvas.setOnKeyPressed(this::handleKeyEvent);

        primaryStage.setScene(new Scene(new StackPane(canvas)));
        primaryStage.setTitle("Snake");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
