package spaceinvaders;

import common.Entity;

public class Sprite extends Entity {
    private static final int SPEED = 6;
    private int maxPositionX;

    public Sprite(String imgPath, int x, int y, int maxPositionX) {
        super(imgPath, x, y);
        this.maxPositionX = maxPositionX;
    }

    public void moveRight() {
        int maxX = maxPositionX - getWidth();
        if (x < maxX) {
            setX(Math.min(maxX, x + SPEED));
        }
    }

    public void moveLeft() {
        if (x > 0) {
            setX(Math.max(0, x - SPEED));
        }
    }

    public int getMaxPositionX() { return maxPositionX; }
    public void setMaxPositionX(int maxPositionX) { this.maxPositionX = maxPositionX; }
}
