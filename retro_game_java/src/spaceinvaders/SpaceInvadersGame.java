package spaceinvaders;

import common.*;
import java.util.*;

public class SpaceInvadersGame extends Game {
    private Sprite playerSprite;
    private Enemies enemies;
    private List<Bullet> bullets = new ArrayList<>();
    private View view;
    private int screenWidth = 600;
    private int screenHeight = 600;
    private Random random = new Random();
    private Thread enemyShootThread;
    private volatile boolean enemyShootRunning = false;
    
    // ===== NOUVELLES VARIABLES POUR LES BONUS =====
    private Entity bonus;
    private Entity shield;
    private boolean hasShield = false;
    private long shieldStartTime = 0;
    private static final long SHIELD_DURATION = 20000; // 20 secondes
    private static final double BONUS_SPAWN_PROBABILITY = 0.002; // Probabilité d'apparition du bonus
    private int bonusSpawnCounter = 0;
    private static final int BONUS_SPAWN_INTERVAL = 30; // Toutes les 30 frames (~0.5s)
    private static final int BONUS_FALL_SPEED = 2;
    private static final int BONUS_START_Y = 60;

    public SpaceInvadersGame(View view) {
        this.view = view;
        init();
    }

    @Override
    public void init() {
        entities.clear();
        bullets.clear();

        // Joueur utilise sprite4.png (exclusif)
        playerSprite = new Sprite("/assets/spaceinvaders/sprite4.png", screenWidth / 2 - 15, screenHeight - 50, screenWidth);
        entities.add(playerSprite);
        playerSprite.addObserver(view);
        playerSprite.notifyObservers();

        enemies = new Enemies(screenWidth, screenHeight, 50);
        for (Entity enemy : enemies.getList()) {
            entities.add(enemy);
            enemy.addObserver(view);
            enemy.notifyObservers();
        }

        score = 0;
        lives = 3;
        alive = true;
        pause = false;
        state = GameState.PLAY;
        hasShield = false;
        shieldStartTime = 0;
        bonusSpawnCounter = 0;

        // Supprimer l'ancien bouclier si présent
        if (shield != null) {
            shield.kill();
            entities.remove(shield);
            shield = null;
        }
        
        // Supprimer l'ancien bonus si présent
        if (bonus != null) {
            bonus.kill();
            entities.remove(bonus);
            bonus = null;
        }

        enemies.start();
        startEnemyShootThread();
    }

    private void startEnemyShootThread() {
        enemyShootRunning = true;
        enemyShootThread = new Thread(() -> {
            while (enemyShootRunning && alive) {
                try {
                    Thread.sleep(50); // Plus fréquent pour plus de challenge
                    launchEnemyBullet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    enemyShootRunning = false;
                }
            }
        });
        enemyShootThread.setDaemon(true);
        enemyShootThread.start();
    }

    private void stopEnemyShootThread() {
        enemyShootRunning = false;
        if (enemyShootThread != null) enemyShootThread.interrupt();
    }

    // ===== GESTION DU BONUS =====
    private void spawnBonus() {
        if (hasShield || (bonus != null && bonus.isAlive())) return;
        if (playerSprite == null || !playerSprite.isAlive()) return;

        bonus = new Entity("/assets/spaceinvaders/bonus.png", 0, BONUS_START_Y);
        int maxX = Math.max(1, screenWidth - bonus.getWidth());
        bonus.setX(random.nextInt(maxX));
        entities.add(bonus);
        bonus.addObserver(view);
        bonus.notifyObservers();
    }

    private void updateBonus() {
        if (bonus == null) return;
        if (!bonus.isAlive()) {
            entities.remove(bonus);
            bonus = null;
            return;
        }
        bonus.setY(bonus.getY() + BONUS_FALL_SPEED);
        if (bonus.getY() > screenHeight) {
            bonus.kill();
            entities.remove(bonus);
            bonus = null;
        }
    }

    private void activateShield() {
        if (hasShield) return;
        if (playerSprite == null || !playerSprite.isAlive()) return;

        hasShield = true;
        shieldStartTime = System.currentTimeMillis();
        
        // Créer le bouclier au-dessus du joueur
        int shieldX = playerSprite.getX() + playerSprite.getWidth() / 2 - 25;
        int shieldY = playerSprite.getY() - 20;
        shield = new Entity("/assets/spaceinvaders/bunker.png", shieldX, shieldY);
        entities.add(shield);
        shield.addObserver(view);
        shield.notifyObservers();
    }

    private void deactivateShield() {
        hasShield = false;
        if (shield != null) {
            shield.kill();
            entities.remove(shield);
            shield = null;
        }
    }

    // ===== GESTION DU TEMPS DE BONUS =====
    private void checkShieldTimeout() {
        if (hasShield && System.currentTimeMillis() - shieldStartTime >= SHIELD_DURATION) {
            deactivateShield();
        }
    }

    @Override
    public void update() {
        if (!alive || pause) return;

        // Gérer le timeout du bouclier
        checkShieldTimeout();

        // Faire apparaître le bonus aléatoirement (uniquement en mode PLAY)
        if (state == GameState.PLAY) {
            bonusSpawnCounter++;
            if (bonusSpawnCounter >= BONUS_SPAWN_INTERVAL && random.nextDouble() < BONUS_SPAWN_PROBABILITY) {
                spawnBonus();
                bonusSpawnCounter = 0;
            }
        }

        updateBonus();
        updateBullets();
        checkCollisions();

        // Vérifier la victoire
        if (!enemies.isAlive()) {
            state = GameState.WIN;
            kill(); // Nettoie tout proprement (alive=false, stop threads, etc.)
        }

        // Vérifier la défaite du joueur
        if (playerSprite != null && !playerSprite.isAlive()) {
            deactivateShield();
            loseLife(); // PERD UNE VIE
            if (lives <= 0) { // Plus de vies restantes
                state = GameState.LOST;
                alive = false;
                kill(); // Nettoie tout proprement
            } else {
                // Créer un nouveau playerSprite
                playerSprite = new Sprite("/assets/spaceinvaders/sprite4.png", screenWidth / 2 - 15, screenHeight - 50, screenWidth);
                entities.add(playerSprite);
                playerSprite.addObserver(view);
                playerSprite.notifyObservers();
            }
        }

        // Mettre à jour la position du bouclier pour suivre le joueur
        if (hasShield && shield != null && playerSprite != null && playerSprite.isAlive()) {
            int shieldX = playerSprite.getX() + playerSprite.getWidth() / 2 - 25;
            int shieldY = playerSprite.getY() - 20;
            shield.setX(shieldX);
            shield.setY(shieldY);
        }
    }

    private void updateBullets() {
        ListIterator<Bullet> it = bullets.listIterator();
        while (it.hasNext()) {
            Bullet bullet = it.next();
            if (!bullet.isAlive()) {
                it.remove();
                entities.remove(bullet);
            }
        }
    }

    private void checkCollisions() {
        ListIterator<Bullet> bulletIt = bullets.listIterator();

        while (bulletIt.hasNext()) {
            Bullet bullet = bulletIt.next();
            boolean bulletRemoved = false;

            // Collision balle-joueur (balle ENNEMIE: speed > 0)
            if (!bulletRemoved && bullet.getSpeed() > 0 && playerSprite != null && playerSprite.isAlive() && bullet.collides(playerSprite)) {
                // Si le joueur a un bouclier, la balle est bloquée
                if (hasShield && shield != null && bullet.collides(shield)) {
                    bullet.kill();
                    bulletIt.remove();
                    entities.remove(bullet);
                    deactivateShield(); // Le bouclier disparaît après avoir bloqué une balle
                    bulletRemoved = true;
                } else {
                    playerSprite.kill();
                    bullet.kill();
                    bulletIt.remove();
                    entities.remove(bullet);
                    bulletRemoved = true;
                }
            }

            // Collision balle-ennemi (balle JOUEUR: speed < 0)
            if (!bulletRemoved && bullet.getSpeed() < 0) {
                // Iterer sur une COPIE de la liste pour éviter ConcurrentModificationException
                for (Entity enemy : enemies.getList()) {
                    if (enemy.isAlive() && bullet.collides(enemy)) {
                        enemy.kill();
                        bullet.kill();
                        bulletIt.remove();
                        entities.remove(bullet);
                        enemies.removeEntity(enemy); // ✅ Supprime de la liste ORIGINALE
                        entities.remove(enemy);
                        addScore(100);
                        bulletRemoved = true;
                        break; // Une balle ne peut toucher qu'un seul ennemi
                    }
                }
            }
        }

        // ✅ Vérification du bonus : EN DEHORS de la boucle des balles
        if (bonus != null && bonus.isAlive() && playerSprite != null && playerSprite.isAlive() && bonus.collides(playerSprite)) {
            bonus.kill();
            entities.remove(bonus);
            bonus = null;
            activateShield();
        }
    }

    public void launchPlayerBullet() {
        if (playerSprite == null || !playerSprite.isAlive()) return;
        int x = playerSprite.getX() + playerSprite.getWidth() / 2 - 2;
        int y = playerSprite.getY() - 5;
        Bullet bullet = new Bullet("/assets/spaceinvaders/shoot1.png", x, y, screenHeight, -3);
        bullets.add(bullet);
        entities.add(bullet);
        bullet.addObserver(view);
        bullet.notifyObservers();
        bullet.start();
    }

    private void launchEnemyBullet() {
        if (!enemies.isAlive()) return;
        List<Entity> enemyList = enemies.getList();
        if (enemyList.isEmpty()) return;

        // Chaque ennemi a une chance de tirer
        for (Entity shooter : enemyList) {
            if (random.nextDouble() < 0.005) { // Probabilité par ennemi
                int x = shooter.getX() + shooter.getWidth() / 2 - 2;
                int y = shooter.getY() + shooter.getHeight();
                Bullet bullet = new Bullet("/assets/spaceinvaders/shoot2.png", x, y, screenHeight, 3);
                bullets.add(bullet);
                entities.add(bullet);
                bullet.addObserver(view);
                bullet.notifyObservers();
                bullet.start();
            }
        }
    }

    @Override
    public void moveLeft() {
        if (playerSprite != null) playerSprite.moveLeft();
    }

    @Override
    public void moveRight() {
        if (playerSprite != null) playerSprite.moveRight();
    }

    @Override
    public void action() {
        launchPlayerBullet();
    }

    @Override
    public void reset() {
        alive = true;
        pause = false;
        state = GameState.PLAY;
        stopEnemyShootThread();
        deactivateShield();
        if (enemies != null) enemies.stop();
        for (Bullet bullet : bullets) bullet.stop();
        bullets.clear();
        init();
    }

    @Override
    public void kill() {
        super.kill();
        stopEnemyShootThread();
        deactivateShield();
        if (bonus != null) {
            bonus.kill();
            entities.remove(bonus);
            bonus = null;
        }
        if (enemies != null) enemies.stop();
        for (Bullet bullet : bullets) bullet.stop();
    }

    @Override
    public String getBackgroundImagePath() {
        return "/assets/spaceinvaders/background.png";
    }

    public Sprite getPlayerSprite() { return playerSprite; }
    public Enemies getEnemies() { return enemies; }
    public List<Bullet> getBullets() { return new ArrayList<>(bullets); }
    public boolean hasShield() { return hasShield; }
    public Entity getShield() { return shield; }
}
