package snake;

import common.*;
import javax.swing.ImageIcon;
import java.net.URL;
import java.util.*;

public class SnakeGame extends Game {
    private List<Entity> snake = new ArrayList<>();
    private Entity food;
    private Direction currentDirection = Direction.RIGHT;
    private Direction nextDirection = Direction.RIGHT;
    private View view;
    private int screenWidth = 600;
    private int screenHeight = 600;
    private int gridSize = 20;
    private Random random = new Random();
    private static final int INITIAL_SNAKE_LENGTH = 3;
    private static final int INITIAL_MOVE_DELAY = 120;
    private static final int MIN_MOVE_DELAY = 80;
    private int moveDelay = INITIAL_MOVE_DELAY;
    private int moveCounter = 0;

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    public SnakeGame(View view) {
        this.view = view;
        init();
    }

    private ImageIcon getRotatedHeadIcon(Direction direction) {
        String path;
        switch (direction) {
            case RIGHT: path = "/assets/snake/snake_head_right.png"; break;
            case LEFT:  path = "/assets/snake/snake_head_left.png"; break;
            case UP:    path = "/assets/snake/snake_head_up.png"; break;
            case DOWN:  path = "/assets/snake/snake_head_down.png"; break;
            default:    path = "/assets/snake/snake_head.png";
        }
        URL imgUrl = getClass().getResource(path);
        return (imgUrl != null) ? new ImageIcon(imgUrl) : new ImageIcon();
    }
    
    private ImageIcon getRotatedBodyIcon(Direction direction) {
        String suffix;
        switch (direction) {
            case RIGHT: suffix = "right"; break;
            case LEFT:  suffix = "left"; break;
            case UP:    suffix = "up"; break;
            case DOWN:  suffix = "down"; break;
            default:    suffix = "";
        }
        String path = "/assets/snake/snake_body_" + suffix + ".png";
        URL imgUrl = getClass().getResource(path);
        return (imgUrl != null) ? new ImageIcon(imgUrl) : new ImageIcon(getClass().getResource("/assets/snake/snake_body.png"));
    }
    
    private ImageIcon getRotatedTailIcon(Direction direction) {
        String suffix;
        switch (direction) {
            case RIGHT: suffix = "right"; break;
            case LEFT:  suffix = "left"; break;
            case UP:    suffix = "up"; break;
            case DOWN:  suffix = "down"; break;
            default:    suffix = "";
        }
        String path = "/assets/snake/snake_tail_" + suffix + ".png";
        URL imgUrl = getClass().getResource(path);
        return (imgUrl != null) ? new ImageIcon(imgUrl) : new ImageIcon(getClass().getResource("/assets/snake/snake_tail.png"));
    }

    private void initSnakeSegments() {
        int startX = screenWidth / 2;
        int startY = screenHeight / 2;

        // Serpent initial orienté vers la DROITE :
        // Tête à startX (300)
        // Corps à startX - 20 (280)
        // Queue à startX - 40 (260)
        for (int i = 0; i < INITIAL_SNAKE_LENGTH; i++) {
            int x = startX - i * gridSize;
            int y = startY;
            Entity segment;
            if (i == 0) {
                segment = new Entity("/assets/snake/snake_head.png", x, y);
                segment.setImage(getRotatedHeadIcon(Direction.RIGHT));
            } else if (i == INITIAL_SNAKE_LENGTH - 1) {
                segment = new Entity("/assets/snake/snake_tail.png", x, y);
                segment.setImage(getRotatedTailIcon(Direction.RIGHT));
            } else {
                segment = new Entity("/assets/snake/snake_body.png", x, y);
                segment.setImage(getRotatedBodyIcon(Direction.RIGHT));
            }
            snake.add(segment);
            entities.add(segment);
            segment.addObserver(view);
            segment.notifyObservers();
        }
    }

    @Override
    public void init() {
        // Nettoyer proprement les anciennes entités pour enlever leurs JLabels de View
        for (Entity e : new ArrayList<>(entities)) {
            e.kill();
        }
        entities.clear();
        snake.clear();
        if (food != null) {
            food.kill();
            food = null;
        }

        initSnakeSegments();

        currentDirection = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        moveCounter = 0;
        moveDelay = INITIAL_MOVE_DELAY;
        spawnFood();

        score = 0;
        lives = 3;
        alive = true;
        pause = false;
        state = GameState.PLAY;
    }

    private void respawnSnake() {
        // En cas de perte de vie, on recrée uniquement le serpent sans réinitialiser score et nourriture
        for (Entity segment : snake) {
            segment.kill();
            entities.remove(segment);
        }
        snake.clear();

        initSnakeSegments();

        currentDirection = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        moveCounter = 0;
        moveDelay = INITIAL_MOVE_DELAY;
    }

    private void handleDeath() {
        loseLife();
        if (lives > 0) {
            respawnSnake();
        } else {
            alive = false;
            state = GameState.LOST;
        }
    }

    private void spawnFood() {
        if (food != null && food.isAlive()) return;

        int minGridX = 1;                             // 20px (à l'intérieur du mur gauche)
        int maxGridX = (screenWidth / gridSize) - 2;  // 560px (à l'intérieur du mur droit)
        int minGridY = 4;                             // 80px (sous les boutons/labels du HUD)
        int maxGridY = (screenHeight / gridSize) - 2; // 560px (à l'intérieur du mur du bas)

        int x, y;
        int attempts = 0;
        do {
            x = (minGridX + random.nextInt(maxGridX - minGridX + 1)) * gridSize;
            y = (minGridY + random.nextInt(maxGridY - minGridY + 1)) * gridSize;
            attempts++;
            if (attempts > 500) break;
        } while (isOnSnake(x, y));

        food = new Entity("/assets/snake/food.png", x, y);
        entities.add(food);
        food.addObserver(view);
        food.notifyObservers();
    }

    private boolean isOnSnake(int x, int y) {
        for (Entity segment : snake) {
            if (segment.getX() == x && segment.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private void move() {
        if (snake.isEmpty() || state != GameState.PLAY || !alive || pause) return;

        currentDirection = nextDirection;

        Entity head = snake.get(0);
        int newX = head.getX();
        int newY = head.getY();

        switch (currentDirection) {
            case UP:    newY -= gridSize; break;
            case DOWN:  newY += gridSize; break;
            case LEFT:  newX -= gridSize; break;
            case RIGHT: newX += gridSize; break;
        }

        // Vérifier collisions avec les bords
        if (newX < 0 || newX >= screenWidth || newY < 0 || newY >= screenHeight) {
            handleDeath();
            return;
        }

        // Vérifier collision avec la nourriture
        boolean ateFood = false;
        if (food != null && food.isAlive() && (
            (newX == food.getX() && newY == food.getY()) ||
            (Math.abs(newX - food.getX()) < gridSize && Math.abs(newY - food.getY()) < gridSize)
        )) {
            ateFood = true;
            food.kill();
            entities.remove(food);
            food = null;
            addScore(10);
            moveDelay = Math.max(MIN_MOVE_DELAY, moveDelay - 1);
            spawnFood();
        }

        // Vérifier collisions avec le corps
        // Si on mange, la queue reste sur place ; sinon, elle avance (donc la case libérée est accessible)
        int checkLimit = ateFood ? snake.size() : snake.size() - 1;
        for (int i = 1; i < checkLimit; i++) {
            Entity segment = snake.get(i);
            if (segment.getX() == newX && segment.getY() == newY) {
                handleDeath();
                return;
            }
        }

        // Créer une nouvelle tête
        Entity newHead = new Entity("/assets/snake/snake_head.png", newX, newY);
        newHead.setImage(getRotatedHeadIcon(currentDirection));
        snake.add(0, newHead);
        entities.add(newHead);
        newHead.addObserver(view);
        newHead.notifyObservers();

        // Si on n'a pas mangé, supprimer l'ancienne queue
        if (!ateFood) {
            Entity oldTail = snake.remove(snake.size() - 1);
            oldTail.kill();
            entities.remove(oldTail);
        }

        updateSnakeImages();

        // Condition de victoire
        if (snake.size() >= (screenWidth / gridSize) * (screenHeight / gridSize) / 2) {
            state = GameState.WIN;
        }
    }

    private void updateSnakeImages() {
        if (snake.isEmpty()) return;

        for (int i = 0; i < snake.size(); i++) {
            Entity segment = snake.get(i);
            Direction dir = getSegmentDirection(i);
            ImageIcon icon;
            if (i == 0) {
                icon = getRotatedHeadIcon(dir);
            } else if (i == snake.size() - 1) {
                icon = getRotatedTailIcon(dir);
            } else {
                icon = getRotatedBodyIcon(dir);
            }
            segment.setImage(icon);
        }
    }

    private Direction getSegmentDirection(int index) {
        if (index == 0) {
            return currentDirection;
        }
        Entity curr = snake.get(index);
        Entity prev = snake.get(index - 1);
        int dx = prev.getX() - curr.getX();
        int dy = prev.getY() - curr.getY();
        if (dx > 0) return Direction.RIGHT;
        if (dx < 0) return Direction.LEFT;
        if (dy > 0) return Direction.DOWN;
        if (dy < 0) return Direction.UP;
        return currentDirection;
    }

    public void setDirection(Direction direction) {
        if (direction == null) return;
        // Empêche les inversions instantanées (ex: RIGHT -> LEFT)
        switch (currentDirection) {
            case UP:    if (direction == Direction.DOWN) return; break;
            case DOWN:  if (direction == Direction.UP) return; break;
            case LEFT:  if (direction == Direction.RIGHT) return; break;
            case RIGHT: if (direction == Direction.LEFT) return; break;
        }
        nextDirection = direction;
    }

    @Override
    public void moveLeft() {
        setDirection(Direction.LEFT);
    }

    @Override
    public void moveRight() {
        setDirection(Direction.RIGHT);
    }

    @Override
    public void action() {
        togglePlayPause();
    }

    // Méthodes spécifiques à Snake (appelées par View.keyPressed)
    public void moveUp() {
        setDirection(Direction.UP);
    }

    public void moveDown() {
        setDirection(Direction.DOWN);
    }

    @Override
    public void update() {
        // Déplacement géré par le timer de View (16ms)
        if (alive && !pause && state == GameState.PLAY) {
            moveCounter += 16;
            if (moveCounter >= moveDelay) {
                move();
                moveCounter -= moveDelay;
            }
        }
    }

    @Override
    public void reset() {
        init();
    }

    @Override
    public void kill() {
        super.kill();
        for (Entity e : new ArrayList<>(entities)) {
            e.kill();
        }
        entities.clear();
        snake.clear();
        if (food != null) {
            food.kill();
            food = null;
        }
    }

    @Override
    public String getBackgroundImagePath() {
        return "/assets/snake/background.png";
    }

    public List<Entity> getSnake() { return new ArrayList<>(snake); }
    public Entity getFood() { return food; }
    public Direction getCurrentDirection() { return currentDirection; }
}
