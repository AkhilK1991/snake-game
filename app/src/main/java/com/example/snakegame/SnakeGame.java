package com.example.snakegame;

import android.graphics.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeGame {
    public static final int BOARD_WIDTH = 20;
    public static final int BOARD_HEIGHT = 30; // Aspect ratio will be handled by scaling in View

    private final List<Point> snake;
    private Point food;
    private Direction currentDirection;
    private Direction nextDirection;
    private boolean isGameOver;
    private int score;
    private final Random random;
    private boolean isBoosting;
    private int boostTicks;

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public SnakeGame() {
        snake = new ArrayList<>();
        random = new Random();
        resetGame();
    }

    public void resetGame() {
        snake.clear();
        // Initial snake size 3
        int startX = BOARD_WIDTH / 2;
        int startY = BOARD_HEIGHT / 2;
        snake.add(new Point(startX, startY));
        snake.add(new Point(startX, startY + 1));
        snake.add(new Point(startX, startY + 2));

        currentDirection = Direction.UP;
        nextDirection = Direction.UP;
        isGameOver = false;
        score = 0;
        isBoosting = false;
        boostTicks = 0;
        spawnFood();
    }

    public void spawnFood() {
        boolean valid = false;
        while (!valid) {
            int x = random.nextInt(BOARD_WIDTH);
            int y = random.nextInt(BOARD_HEIGHT);
            food = new Point(x, y);

            valid = true;
            for (Point p : snake) {
                if (p.equals(food)) {
                    valid = false;
                    break;
                }
            }
        }
    }

    public void setDirection(Direction dir) {
        // Prevent 180 turns
        if ((currentDirection == Direction.UP && dir == Direction.DOWN) ||
            (currentDirection == Direction.DOWN && dir == Direction.UP) ||
            (currentDirection == Direction.LEFT && dir == Direction.RIGHT) ||
            (currentDirection == Direction.RIGHT && dir == Direction.LEFT)) {
            return;
        }
        nextDirection = dir;
    }

    public void setBoosting(boolean boosting) {
        this.isBoosting = boosting;
    }

    public boolean isBoosting() {
        return isBoosting;
    }

    public void update() {
        if (isGameOver) return;

        currentDirection = nextDirection;
        Point head = snake.get(0);
        Point newHead = new Point(head);

        switch (currentDirection) {
            case UP: newHead.y--; break;
            case DOWN: newHead.y++; break;
            case LEFT: newHead.x--; break;
            case RIGHT: newHead.x++; break;
        }

        // Wall collision logic (Die on wall)
        if (newHead.x < 0 || newHead.x >= BOARD_WIDTH || newHead.y < 0 || newHead.y >= BOARD_HEIGHT) {
            isGameOver = true;
            return;
        }

        // Self collision logic
        for (Point p : snake) {
            if (p.equals(newHead)) {
                isGameOver = true;
                return;
            }
        }

        // Move snake
        snake.add(0, newHead);

        // Check food
        if (newHead.equals(food)) {
            score++;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }

        // Boost logic: shrink snake if boosting
        if (isBoosting && snake.size() > 3) {
            boostTicks++;
            // Remove a tail segment every 5 ticks while boosting
            if (boostTicks >= 5) {
                snake.remove(snake.size() - 1);
                boostTicks = 0;
            }
        } else if (!isBoosting) {
            boostTicks = 0;
        }

        // Safety: If snake gets too small during boost, stop shrinking (or stop boosting)
        if (isBoosting && snake.size() <= 3) {
             // Just let it be min size, or we could force stop boosting.
             // Requirement says: "decreases size of the snake"
        }
    }

    public List<Point> getSnake() {
        return snake;
    }

    public Point getFood() {
        return food;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public int getScore() {
        return score;
    }

    public Direction getDirection() {
        return currentDirection;
    }
}
