package pong;

import common.*;

public class PongGame extends Game {
    private Entity ball;
    private Entity paddle;
    private int speedX = 2;
    private int speedY = 2;
    private int bounceCount = 0;
    private final int WIN_BOUNCES = 5;
    private View view;
    private int screenWidth = 400;
    private int screenHeight = 400;
    private static final int PADDLE_SPEED = 5;

    public PongGame(View view) {
        this.view = view;
        init();
    }

    @Override
    public void init() {
        entities.clear();
        ball = new Entity("/assets/pong/balle.png", screenWidth / 2 - 10, 50);
        paddle = new Entity("/assets/pong/paddle.png", screenWidth / 2 - 30, screenHeight - 50);
        entities.add(ball);
        entities.add(paddle);
        ball.addObserver(view);
        paddle.addObserver(view);
        speedX = 2;
        speedY = 2;
        bounceCount = 0;
        score = 0;
        lives = 3;
        alive = true;
        pause = false;
        state = GameState.PLAY;
    }

    @Override
    public void update() {
        if (!alive || pause || state != GameState.PLAY) return;
        moveBall();

        if (ball.getY() > screenHeight) {
            ball.kill();
            loseLife();
            if (lives > 0) {
                ball = new Entity("/assets/pong/balle.png", screenWidth / 2 - 10, 50);
                entities.add(ball);
                ball.addObserver(view);
                bounceCount = 0;
            } else {
                state = GameState.LOST;
            }
        }

        if (bounceCount >= WIN_BOUNCES) {
            state = GameState.WIN;
        }
    }

    public void moveBall() {
        if (ball == null || !ball.isAlive()) return;

        if (ball.getX() <= 0) speedX = Math.abs(speedX);
        else if (ball.getX() + ball.getWidth() >= screenWidth) speedX = -Math.abs(speedX);
        if (ball.getY() <= 0) speedY = Math.abs(speedY);
        if (paddle != null && ball.collides(paddle)) {
            speedY = -Math.abs(speedY);
            bounceCount++;
            addScore(10);
        }

        ball.move(speedX, speedY);
    }

    @Override
    public void moveLeft() {
        if (paddle != null && paddle.getX() > 0) {
            paddle.setX(Math.max(0, paddle.getX() - PADDLE_SPEED));
        }
    }

    @Override
    public void moveRight() {
        if (paddle != null) {
            int maxX = screenWidth - paddle.getWidth();
            if (paddle.getX() < maxX) {
                paddle.setX(Math.min(maxX, paddle.getX() + PADDLE_SPEED));
            }
        }
    }

    @Override
    public void action() {
        togglePlayPause();
    }

    @Override
    public void reset() {
        init();
    }

    @Override
    public String getBackgroundImagePath() {
        return "/assets/pong/background.png";
    }

    public Entity getBall() { return ball; }
    public Entity getPaddle() { return paddle; }
}