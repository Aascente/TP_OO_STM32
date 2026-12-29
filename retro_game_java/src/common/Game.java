package common;

import java.util.ArrayList;
import java.util.List;

public abstract class Game {
    protected volatile boolean alive = true;
    protected boolean pause = false;
    protected int score = 0;
    protected int lives = 3;
    public enum GameState { PLAY, PAUSE, LOST, WIN }
    protected GameState state = GameState.PLAY;
    protected List<Entity> entities = new ArrayList<>();

    public boolean isAlive() { return alive; }
    public void kill() { alive = false; }
    public boolean isPause() { return pause; }
    public void togglePlayPause() { pause = !pause; state = pause ? GameState.PAUSE : GameState.PLAY; }
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public int getScore() { return score; }
    public void addScore(int points) { score += points; }
    public int getLives() { return lives; }
    public void loseLife() { lives--; if (lives <= 0) state = GameState.LOST; }
    public void addLife() { lives++; }
    public List<Entity> getEntities() { return new ArrayList<>(entities); }
    public void addEntity(Entity entity) { entities.add(entity); }
    public void removeEntity(Entity entity) { entities.remove(entity); }
    public boolean hasWon() { return state == GameState.WIN; }
    public boolean hasLost() { return state == GameState.LOST; }
    public String getBackgroundImagePath() { return null; }

    public abstract void init();
    public abstract void update();
    public abstract void moveLeft();
    public abstract void moveRight();
    public abstract void action();
    public abstract void reset();
}