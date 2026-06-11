package com.example.breakoutfx;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;

public class Main extends Application {

    static int width = 600;
    static int height = 400;
    static double paddleX = 250;
    static double paddleY = 360;
    static double paddleW = 100;
    static double paddleH = 15;
    static double paddleS = 6;
    boolean left;
    boolean right;
    static double ballX = 290;
    static double ballY = 250;
    static double ballDX = 3;
    static double ballDY = -3;
    static double ballSize = 15;
    boolean gameOver = false;
    int score = 0;
    boolean victory = false;
    boolean waitingToStart = true;
    boolean paused = true;
    ArrayList<Rectangle> blocks = new ArrayList<>();

    @Override
    public void start(Stage stage) throws Exception {
        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Scene scene = new Scene(new StackPane(canvas));

        createBlocks();

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT) {
                left = true;
            }
            if (e.getCode() == KeyCode.RIGHT) {
                right = true;
            }
        });
        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.LEFT) {
                left = false;
            }
            if (e.getCode() == KeyCode.RIGHT) {
                right = false;
            }
            if (e.getCode() == KeyCode.R) {
                restart();
            }
            if (e.getCode() == KeyCode.SPACE) {
               if (waitingToStart) {
                   waitingToStart = false;
                   paused = false;
               } else if (paused) {
                   paused = false;
               } else {
                   paused = true;
               }
            }
        });

        new AnimationTimer() {
            @Override
            public void handle(long l) {
                if (waitingToStart || paused) {
                    draw(gc);
                    return;
                }
                if (left && paddleX > 0) {
                    paddleX -= paddleS;
                }
                if (right && paddleX + paddleW < width) {
                    paddleX += paddleS;
                }
                ballX += ballDX;
                ballY += ballDY;

                if (!gameOver) {
                    checkWallCollision();
                    checkPaddleCollision();
                    checkBlockCollision();
                    checkVictory();
                }
                if(ballY >= height) {
                    gameOver = true;
                }
                draw(gc);
            }
        }.start();

        draw(gc);

        stage.setScene(scene);
        stage.setTitle("Brake out");
        stage.show();
    }
    private void checkVictory() {
        if (blocks.isEmpty()) {
            victory = true;
            ballDX = 0;
            ballDY = 0;
            paddleS = 0;
        }
    }
    private void checkBlockCollision() {
        Rectangle hitBlock = null;
        for (Rectangle block : blocks) {
            boolean collision = ballX + ballSize >= block.getX() && ballX <= block.getX() + block.getWidth() && ballY + ballSize >= block.getY() && ballY <= block.getY() +block.getHeight();
            if (collision) {
                hitBlock = block;
                ballDY = -ballDY;
                score++;
                break;
            }
        }
        if (hitBlock != null) {
            blocks.remove(hitBlock);
        }
    }
    private void createBlocks() {
        int rows = 4;
        int columns = 8;
        double blockWidth = 65;
        double blockHeight = 20;
        double gap = 5;
        for (int row = 0; row < rows; row++) {
            for (int coll = 0; coll < columns; coll++) {
                double x = 23 + coll * (blockWidth + gap);
                double y = 40 + row * (blockHeight + gap);
                Rectangle block = new Rectangle(x, y, blockWidth, blockHeight);
                blocks.add(block);
            }
        }
    }
    private void restart() {
        paddleX = 250;
        ballX = 290;
        ballY = 250;
        ballDX = 3;
        ballDY = -3;
        gameOver = false;
        createBlocks();
        score = 0;
    }
    private static void checkPaddleCollision() {
        boolean touchesHorizontally = ballX + ballSize >= paddleX && ballX <= paddleX + paddleW;
        boolean touchesVertically = ballY + ballSize >= paddleY && ballY + ballSize <= paddleY + paddleH;
        if (touchesHorizontally && touchesVertically && ballDY > 0) {
            ballY = paddleY - ballSize;
            ballDY = -ballDY;
        }
    }
    private static void checkWallCollision() {
        if (ballX <= 0) {
            ballX = 0;
            ballDX = -ballDX;
        }
        if (ballX + ballSize >= width) {
            ballX = width - ballSize;
            ballDX = -ballDX;
        }
        if (ballY <= 0) {
            ballY = 0;
            ballDY = -ballDY;
        }
    }
    private void draw(GraphicsContext gc) {

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, width, height);

        gc.setFill(Color.WHITE);
        gc.fillRect(paddleX, paddleY, paddleW, paddleH);

        gc.setFill(Color.WHITE);
        gc.fillOval(ballX, ballY, ballSize, ballSize);

        if (waitingToStart) {
            gc.setFill(Color.WHITE);
            gc.setFont(new Font(40));
            gc.fillText("PLAY", width / 2.0 - 35, height / 2.0);

            gc.setFill(Color.WHITE);
            gc.setFont(new Font(20));
            gc.fillText("Prase Space To Start", width / 2.0 - 75, height / 2.0 + 35);
        }

        if (gameOver) {
            gc.setFill(Color.WHITE);
            gc.setFont(new Font(40));
            gc.fillText("GAME OVER", width / 2.0 - 110, height / 2.0);

            gc.setFill(Color.WHITE);
            gc.setFont(new Font(20));
            gc.fillText("Press R To Restart", width / 2.0 - 75, height / 2.0 + 35);
        }

        if (paused && !waitingToStart) {
            gc.setFill(Color.WHITE);
            gc.setFont(new Font(40));
            gc.fillText("PAUSED", width / 2.0 - 80, height / 2.0);
        }

        gc.setFill(Color.ORANGE);
        for(Rectangle block : blocks) {
            gc.fillRect(block.getX(), block.getY(), block.getWidth(), block.getHeight());
        }

        gc.setFill(Color.WHITE);
        gc.setFont(new Font(18));
        gc.fillText("SCORE: " + score, 10, 20);

        if (victory) {
            gc.setFill(Color.WHITE);
            gc.setFont(new Font(40));
            gc.fillText("VICTORY", width / 2.0 - 80, height / 2.0);

            gc.setFill(Color.WHITE);
            gc.setFont(new Font(20));
            gc.fillText("Press R To Restart", width / 2.0 - 75, height / 2.0 + 35);
        }
    }
}
