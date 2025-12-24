package com.example.snakegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import androidx.core.content.ContextCompat;

public class GameView extends SurfaceView implements Runnable, SurfaceHolder.Callback {

    private Thread gameThread;
    private boolean isPlaying;
    private SnakeGame game;
    private Paint paint;
    private SurfaceHolder surfaceHolder;

    // Colors
    private int colorGrassLight;
    private int colorGrassDark;
    private int colorSnakeBody;
    private int colorSnakeEyes;
    private int colorSnakePupil;
    private int colorFood;
    private int colorControlCircle;
    private int colorControlKnob;

    // Dimensions
    private float cellSize;
    private float screenWidth;
    private float screenHeight;
    private float gameOffsetX;
    private float gameOffsetY;

    // Controls
    private float joystickCenterX;
    private float joystickCenterY;
    private float joystickRadius;
    private float joystickKnobX;
    private float joystickKnobY;
    private float joystickKnobRadius;
    private int joystickPointerId = -1;

    private float boostButtonCenterX;
    private float boostButtonCenterY;
    private float boostButtonRadius;
    private int boostPointerId = -1;

    public GameView(Context context) {
        super(context);
        init(context);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
        game = new SnakeGame();
        paint = new Paint();

        // Load colors
        colorGrassLight = ContextCompat.getColor(context, R.color.grass_light);
        colorGrassDark = ContextCompat.getColor(context, R.color.grass_dark);
        colorSnakeBody = ContextCompat.getColor(context, R.color.snake_body);
        colorSnakeEyes = ContextCompat.getColor(context, R.color.snake_eyes);
        colorSnakePupil = ContextCompat.getColor(context, R.color.snake_pupil);
        colorFood = ContextCompat.getColor(context, R.color.food_color);
        colorControlCircle = ContextCompat.getColor(context, R.color.control_circle);
        colorControlKnob = ContextCompat.getColor(context, R.color.control_knob);
    }

    @Override
    public void run() {
        while (isPlaying) {
            update();
            draw();
            controlFPS();
        }
    }

    private void update() {
        game.update();
    }

    private void draw() {
        if (surfaceHolder.getSurface().isValid()) {
            Canvas canvas = surfaceHolder.lockCanvas();

            // Draw Background (Grass)
            paint.setColor(colorGrassLight);
            canvas.drawRect(0, 0, screenWidth, screenHeight, paint);

            // Calculate grid size
            // We want to fit BOARD_WIDTH * BOARD_HEIGHT into the screen, keeping aspect ratio
            float wRatio = screenWidth / SnakeGame.BOARD_WIDTH;
            float hRatio = screenHeight / SnakeGame.BOARD_HEIGHT;
            cellSize = Math.min(wRatio, hRatio);

            // Center the game board
            float boardPixelWidth = cellSize * SnakeGame.BOARD_WIDTH;
            float boardPixelHeight = cellSize * SnakeGame.BOARD_HEIGHT;
            gameOffsetX = (screenWidth - boardPixelWidth) / 2;
            gameOffsetY = (screenHeight - boardPixelHeight) / 2;

            // Draw checkered grass pattern inside game area
            for (int x = 0; x < SnakeGame.BOARD_WIDTH; x++) {
                for (int y = 0; y < SnakeGame.BOARD_HEIGHT; y++) {
                    if ((x + y) % 2 == 0) {
                        paint.setColor(colorGrassDark);
                        float left = gameOffsetX + x * cellSize;
                        float top = gameOffsetY + y * cellSize;
                        canvas.drawRect(left, top, left + cellSize, top + cellSize, paint);
                    }
                }
            }

            // Draw Food
            Point food = game.getFood();
            paint.setColor(colorFood);
            float foodX = gameOffsetX + food.x * cellSize + cellSize / 2;
            float foodY = gameOffsetY + food.y * cellSize + cellSize / 2;
            canvas.drawCircle(foodX, foodY, cellSize / 2.5f, paint);

            // Draw Snake
            for (int i = 0; i < game.getSnake().size(); i++) {
                Point p = game.getSnake().get(i);
                float px = gameOffsetX + p.x * cellSize + cellSize / 2;
                float py = gameOffsetY + p.y * cellSize + cellSize / 2;

                paint.setColor(colorSnakeBody);
                canvas.drawCircle(px, py, cellSize / 2.1f, paint);

                // Draw Eyes on Head
                if (i == 0) {
                    drawEyes(canvas, px, py, game.getDirection());
                }
            }

            // Draw Controls
            drawControls(canvas);

            // Draw Score
            paint.setColor(colorSnakePupil); // Black
            paint.setTextSize(60);
            paint.setAntiAlias(true);
            canvas.drawText("Score: " + game.getScore(), 50, 100, paint);

            if (game.isGameOver()) {
                paint.setTextSize(100);
                String msg = "Game Over";
                float textWidth = paint.measureText(msg);
                canvas.drawText(msg, (screenWidth - textWidth) / 2, screenHeight / 2, paint);
                String subMsg = "Tap to Restart";
                paint.setTextSize(60);
                float subWidth = paint.measureText(subMsg);
                canvas.drawText(subMsg, (screenWidth - subWidth) / 2, screenHeight / 2 + 120, paint);
            }

            surfaceHolder.unlockCanvasAndPost(canvas);
        }
    }

    private void drawEyes(Canvas canvas, float cx, float cy, SnakeGame.Direction dir) {
        float eyeOffset = cellSize / 5;
        float eyeRadius = cellSize / 8;
        float pupilRadius = cellSize / 16;

        float leftEyeX = cx, leftEyeY = cy;
        float rightEyeX = cx, rightEyeY = cy;

        // Position eyes based on direction
        switch (dir) {
            case UP:
                leftEyeX -= eyeOffset; leftEyeY -= eyeOffset;
                rightEyeX += eyeOffset; rightEyeY -= eyeOffset;
                break;
            case DOWN:
                leftEyeX += eyeOffset; leftEyeY += eyeOffset;
                rightEyeX -= eyeOffset; rightEyeY += eyeOffset;
                break;
            case LEFT:
                leftEyeX -= eyeOffset; leftEyeY += eyeOffset;
                rightEyeX -= eyeOffset; rightEyeY -= eyeOffset;
                break;
            case RIGHT:
                leftEyeX += eyeOffset; leftEyeY -= eyeOffset;
                rightEyeX += eyeOffset; rightEyeY += eyeOffset;
                break;
        }

        paint.setColor(colorSnakeEyes);
        canvas.drawCircle(leftEyeX, leftEyeY, eyeRadius, paint);
        canvas.drawCircle(rightEyeX, rightEyeY, eyeRadius, paint);

        paint.setColor(colorSnakePupil);
        // Pupils look slightly in the direction of movement
        float pupilOffset = eyeRadius / 2;
        float pupilDX = 0, pupilDY = 0;
        switch (dir) {
            case UP: pupilDY = -pupilOffset; break;
            case DOWN: pupilDY = pupilOffset; break;
            case LEFT: pupilDX = -pupilOffset; break;
            case RIGHT: pupilDX = pupilOffset; break;
        }
        canvas.drawCircle(leftEyeX + pupilDX, leftEyeY + pupilDY, pupilRadius, paint);
        canvas.drawCircle(rightEyeX + pupilDX, rightEyeY + pupilDY, pupilRadius, paint);
    }

    private void drawControls(Canvas canvas) {
        // Joystick (Bottom Right)
        paint.setColor(colorControlCircle);
        canvas.drawCircle(joystickCenterX, joystickCenterY, joystickRadius, paint);

        paint.setColor(colorControlKnob);
        canvas.drawCircle(joystickKnobX, joystickKnobY, joystickKnobRadius, paint);

        // Boost Button (Bottom Left)
        paint.setColor(game.isBoosting() ? colorFood : colorControlCircle); // Turn red when pressed
        canvas.drawCircle(boostButtonCenterX, boostButtonCenterY, boostButtonRadius, paint);
        paint.setColor(colorControlKnob);
        paint.setTextSize(40);
        String boostText = "BOOST";
        float textW = paint.measureText(boostText);
        canvas.drawText(boostText, boostButtonCenterX - textW/2, boostButtonCenterY + 15, paint);
    }

    private void controlFPS() {
        try {
            long sleepTime = game.isBoosting() ? 50 : 150; // Boost speed vs Normal speed
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int index = event.getActionIndex();
        int pointerId = event.getPointerId(index);
        float x = event.getX(index);
        float y = event.getY(index);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (game.isGameOver()) {
                    game.resetGame();
                    return true;
                }

                // Check Boost Button
                if (Math.hypot(x - boostButtonCenterX, y - boostButtonCenterY) <= boostButtonRadius) {
                    boostPointerId = pointerId;
                    game.setBoosting(true);
                }

                // Check Joystick
                else if (Math.hypot(x - joystickCenterX, y - joystickCenterY) <= joystickRadius * 1.5) {
                    joystickPointerId = pointerId;
                    updateJoystick(x, y);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < event.getPointerCount(); i++) {
                    int id = event.getPointerId(i);
                    float px = event.getX(i);
                    float py = event.getY(i);

                    if (id == joystickPointerId) {
                        updateJoystick(px, py);
                    }
                    if (id == boostPointerId) {
                        // Check if still within range (simple hit testing)
                        if (Math.hypot(px - boostButtonCenterX, py - boostButtonCenterY) > boostButtonRadius * 1.2) {
                             game.setBoosting(false);
                             boostPointerId = -1;
                        }
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (pointerId == joystickPointerId) {
                    joystickPointerId = -1;
                    joystickKnobX = joystickCenterX;
                    joystickKnobY = joystickCenterY;
                }
                if (pointerId == boostPointerId) {
                    boostPointerId = -1;
                    game.setBoosting(false);
                }
                break;
        }
        return true;
    }

    private void updateJoystick(float touchX, float touchY) {
        float dx = touchX - joystickCenterX;
        float dy = touchY - joystickCenterY;
        float distance = (float) Math.hypot(dx, dy);

        if (distance > joystickRadius) {
            float ratio = joystickRadius / distance;
            joystickKnobX = joystickCenterX + dx * ratio;
            joystickKnobY = joystickCenterY + dy * ratio;
        } else {
            joystickKnobX = touchX;
            joystickKnobY = touchY;
        }

        // Determine direction
        if (Math.abs(dx) > Math.abs(dy)) {
            if (dx > 0) game.setDirection(SnakeGame.Direction.RIGHT);
            else game.setDirection(SnakeGame.Direction.LEFT);
        } else {
            if (dy > 0) game.setDirection(SnakeGame.Direction.DOWN);
            else game.setDirection(SnakeGame.Direction.UP);
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        screenWidth = getWidth();
        screenHeight = getHeight();

        // Setup control positions
        joystickRadius = screenWidth * 0.15f;
        joystickKnobRadius = joystickRadius * 0.4f;
        joystickCenterX = screenWidth - joystickRadius * 1.2f;
        joystickCenterY = screenHeight - joystickRadius * 1.2f;
        joystickKnobX = joystickCenterX;
        joystickKnobY = joystickCenterY;

        boostButtonRadius = screenWidth * 0.1f;
        boostButtonCenterX = boostButtonRadius * 1.5f;
        boostButtonCenterY = screenHeight - boostButtonRadius * 1.5f;

        isPlaying = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        screenWidth = width;
        screenHeight = height;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isPlaying = false;
        boolean retry = true;
        while (retry) {
            try {
                gameThread.join();
                retry = false;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
