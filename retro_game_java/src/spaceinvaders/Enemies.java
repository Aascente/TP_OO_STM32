package spaceinvaders;

import common.Entity;
import java.util.ArrayList;
import java.util.List;

public class Enemies implements Runnable {
    private List<Entity> sprites = new ArrayList<>();
    private int maxPositionX;
    private int maxPositionY;
    private int speed = 1;
    private volatile boolean alive = true;
    private int direction = 1; // 1 = droite, -1 = gauche
    private Thread thread;

    private static final int ROWS = 5;
    private static final int COLS = 10;
    private static final int SPRITE_WIDTH = 30;
    private static final int SPRITE_HEIGHT = 30;
    private static final int HORIZONTAL_SPACING = 10;
    private static final int VERTICAL_SPACING = 10;

    public Enemies(int screenWidth, int screenHeight, int startY) {
        this.maxPositionX = screenWidth;
        this.maxPositionY = screenHeight;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = col * (SPRITE_WIDTH + HORIZONTAL_SPACING) + 50;
                int y = startY + row * (SPRITE_HEIGHT + VERTICAL_SPACING);
                
                // ✅ Exclure sprite4.png (réservé au joueur)
                int enemyIndex = (row * COLS + col) % 8;  // 0 à 7
                int spriteNum = enemyIndex + 1;
                if (spriteNum >= 4) spriteNum++;  // Saute sprite4: 1,2,3,5,6,7,8,9
                String imgPath = "/assets/spaceinvaders/sprite" + spriteNum + ".png";
                
                sprites.add(new Entity(imgPath, x, y));
            }
        }
    }

    public List<Entity> getList() {
        return new ArrayList<>(sprites);
    }

    public int getSpeed() { return speed; }
    public boolean isAlive() { return alive && !sprites.isEmpty(); }

    public void kill() {
        alive = false;
        for (Entity sprite : sprites) sprite.kill();
        stop();
    }

    public void move() {
        if (!alive || sprites.isEmpty()) return;

        boolean moveDown = false;

        for (Entity sprite : sprites) {
            if (direction > 0 && sprite.getX() + sprite.getWidth() >= maxPositionX) {
                moveDown = true;
                break;
            } else if (direction < 0 && sprite.getX() <= 0) {
                moveDown = true;
                break;
            }
        }

        if (moveDown) {
            direction *= -1;
            speed += 0.5;
            for (Entity sprite : sprites) {
                sprite.setY(sprite.getY() + 20);
            }
        } else {
            for (Entity sprite : sprites) {
                sprite.setX(sprite.getX() + direction * speed);
            }
        }

        for (Entity sprite : sprites) {
            if (sprite.getY() + sprite.getHeight() >= maxPositionY - 50) {
                alive = false;
                break;
            }
        }
    }

    public boolean removeEntity(Entity entity) {
        return sprites.remove(entity);
    }

    public void start() {
        if (thread != null && thread.isAlive()) return;
        alive = true;
        thread = new Thread(this);
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        alive = false;
        if (thread != null) thread.interrupt();
    }

    @Override
    public void run() {
        while (alive && !sprites.isEmpty()) {
            try {
                Thread.sleep(50);
                move();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                alive = false;
            }
        }
    }

    public int getCount() { return sprites.size(); }
}
