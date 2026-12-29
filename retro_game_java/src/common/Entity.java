package common;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Entity {
    protected int x, y;
    protected ImageIcon image;
    protected volatile boolean alive = true;
    private List<Observer> observers = new ArrayList<>();

    public Entity(String imgPath, int x, int y) {
        this.x = x;
        this.y = y;
        this.alive = true;
        java.net.URL imgUrl = getClass().getResource(imgPath);
        if (imgUrl == null && imgPath != null) {
            // Fallback: chercher directement sur le système de fichiers (ex: assets/...)
            String relPath = imgPath.startsWith("/") ? imgPath.substring(1) : imgPath;
            java.io.File file = new java.io.File(relPath);
            if (file.exists()) {
                try {
                    imgUrl = file.toURI().toURL();
                } catch (Exception ignored) {}
            }
        }

        if (imgUrl != null) {
            ImageIcon icon = new ImageIcon(imgUrl);
            if (icon.getImageLoadStatus() == java.awt.MediaTracker.ERRORED) {
                this.image = createPlaceholderImage();
            } else {
                this.image = icon;
            }
        } else {
            this.image = createPlaceholderImage();
        }
    }

    private ImageIcon createPlaceholderImage() {
        BufferedImage img = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, 20, 20);
        g.dispose();
        return new ImageIcon(img);
    }

    public void addObserver(Observer obs) {
        if (obs == null) return;
        synchronized (observers) {
            if (!observers.contains(obs)) {
                observers.add(obs);
            }
        }
    }

    public void removeObserver(Observer obs) {
        synchronized (observers) {
            observers.remove(obs);
        }
    }

    public void notifyObservers() {
        synchronized (observers) {
            for (Observer o : new ArrayList<>(observers)) {
                o.update(this);
            }
        }
    }

    public ImageIcon getImage() { return image; }
    
    public void setImage(ImageIcon image) {
        this.image = image;
        notifyObservers();
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; notifyObservers(); }
    public void setY(int y) { this.y = y; notifyObservers(); }
    public int getWidth() { return image != null ? image.getIconWidth() : 20; }
    public int getHeight() { return image != null ? image.getIconHeight() : 20; }
    public boolean isAlive() { return alive; }
    public void kill() { alive = false; notifyObservers(); }

    public void move(int shiftX, int shiftY) {
        x += shiftX;
        y += shiftY;
        notifyObservers();
    }

    public boolean collides(Entity e) {
        if (!alive || !e.alive) return false;
        int x1 = getX(), y1 = getY(), x2 = getX() + getWidth(), y2 = getY() + getHeight();
        int ex1 = e.getX(), ey1 = e.getY(), ex2 = e.getX() + e.getWidth(), ey2 = e.getY() + e.getHeight();
        return !(ex1 >= x2 || ex2 <= x1 || ey1 >= y2 || ey2 <= y1);
    }
}
