package spaceinvaders;

import common.Entity;

public class Bullet extends Entity implements Runnable {
    private int maxPositionY;
    private int speed;
    private Thread thread;
    private boolean running = false;

    public Bullet(String imgPath, int x, int y, int maxPositionY, int speed) {
        super(imgPath, x, y);
        this.maxPositionY = maxPositionY;
        this.speed = speed;
    }

    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }

    @Override
    public void run() {
        while (running && alive) {
            try {
                Thread.sleep(10);
                setY(y + speed);
                if (y < 0 || y > maxPositionY) {
                    kill();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    public void start() {
        if (thread != null && thread.isAlive()) return;
        running = true;
        thread = new Thread(this);
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }

    @Override
    public void kill() {
        super.kill();
        stop();
    }
}
