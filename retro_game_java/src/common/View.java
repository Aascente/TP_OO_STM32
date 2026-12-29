package common;

import javax.swing.*;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.*;
import java.net.URL;
import java.util.Hashtable;
import java.util.Map;

public class View implements Observer, ActionListener, KeyListener {
    private JFrame frame;
    private JPanel panel;
    private Game game;
    private Image backgroundImage;
    private Map<Entity, JLabel> entityMap = new Hashtable<>();
    private JComboBox<String> comboBox;
    private JButton playButton;
    private JButton pauseButton;
    private JLabel scoreLabel, livesLabel, stateLabel;
    private Timer timer;
    private boolean inMenu = true;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private int lastHorizontalDirection = 0;

    public View() {
        initMenu();
    }

    public View(Game game) {
        this.game = game;
        initGameView();
        inMenu = false;
    }

    private void initMenu() {
        frame = new JFrame("Arcade Game - Select Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        panel = new JPanel(); panel.setLayout(null);

        String[] games = {"Pong", "Space Invaders", "Snake"};
        comboBox = new JComboBox<>(games);
        comboBox.setFocusable(false);
        comboBox.setBounds(100, 50, 200, 30);
        panel.add(comboBox);

        playButton = new JButton("Play");
        playButton.setFocusable(false);
        playButton.setBounds(150, 100, 100, 30);
        playButton.addActionListener(this);
        panel.add(playButton);

        frame.add(panel);
        frame.setVisible(true);
        frame.addKeyListener(this);
    }

    private void initGameView() {
        if (frame != null) frame.dispose();
        frame = new JFrame("Arcade Game - " + (game != null ? game.getClass().getSimpleName() : "Game"));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 600);

        entityMap.clear();

        backgroundImage = null;
        if (game != null && game.getBackgroundImagePath() != null) {
            URL bgUrl = getClass().getResource(game.getBackgroundImagePath());
            if (bgUrl != null) {
                backgroundImage = new ImageIcon(bgUrl).getImage();
            }
        }

        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, this);
                }
            }
        };
        panel.setLayout(null);

        scoreLabel = new JLabel("Score: 0"); scoreLabel.setBounds(10, 10, 150, 20); panel.add(scoreLabel);
        livesLabel = new JLabel("Lives: 3"); livesLabel.setBounds(10, 30, 150, 20); panel.add(livesLabel);
        stateLabel = new JLabel("State: PLAY"); stateLabel.setBounds(10, 50, 200, 20); panel.add(stateLabel);

        pauseButton = new JButton("Pause");
        pauseButton.setFocusable(false);
        pauseButton.setBounds(250, 10, 100, 30);
        pauseButton.addActionListener(this);
        panel.add(pauseButton);

        JButton menuButton = new JButton("Menu");
        menuButton.setFocusable(false);
        menuButton.setBounds(400, 10, 100, 30);
        menuButton.addActionListener(e -> showMenu());
        panel.add(menuButton);

        frame.add(panel);
        frame.setVisible(true);
        frame.addKeyListener(this);
        frame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                resetMovementKeys();
            }
        });
        resetMovementKeys();

        if (game != null) {
            for (Entity entity : game.getEntities()) {
                createLabelForEntity(entity);
            }
        }

        timer = new Timer(16, e -> {
            if (game != null) {
                updateContinuousMovement();
                game.update();
                updateState();
            }
        });
        timer.start();
    }

    private void createLabelForEntity(Entity entity) {
        JLabel label = new JLabel(entity.getImage());
        label.setBounds(entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight());
        panel.add(label);
        entityMap.put(entity, label);
    }

    @Override
    public void update(Entity entity) {
        JLabel label = entityMap.get(entity);
        if (entity.isAlive()) {
            if (label == null) {
                createLabelForEntity(entity);
                label = entityMap.get(entity);
            }
            if (label != null) {
                label.setBounds(entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight());
                label.setIcon(entity.getImage());
            }
        } else {
            if (label != null) {
                panel.remove(label);
                entityMap.remove(entity);
            }
        }
        panel.repaint();
    }

    private void updateState() {
        if (game != null) {
            scoreLabel.setText("Score: " + game.getScore());
            livesLabel.setText("Lives: " + game.getLives());
            String stateText;
            switch (game.getState()) {
                case PLAY: stateText = "PLAY"; break;
                case PAUSE: stateText = "PAUSE"; break;
                case LOST: stateText = "GAME OVER"; break;
                case WIN: stateText = "YOU WIN!"; break;
                default: stateText = "UNKNOWN";
            }
            stateLabel.setText("State: " + stateText);
            pauseButton.setEnabled(!(game.hasWon() || game.hasLost()));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == playButton) startGame();
        else if (e.getSource() == pauseButton) {
            if (game != null) {
                game.togglePlayPause();
                pauseButton.setText(game.isPause() ? "Resume" : "Pause");
            }
        }
    }

    private void startGame() {
        String selectedGame = (String) comboBox.getSelectedItem();
        try {
            GameFactory.TypeGame type = GameFactory.TypeGame.valueOf(selectedGame.toUpperCase().replace(" ", "_"));
            game = GameFactory.createGame(type, this);
            for (Entity entity : game.getEntities()) entity.addObserver(this);
            inMenu = false;
            initGameView();
            if (timer != null) timer.restart();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public void showMenu() {
        if (game != null) game.kill();
        if (timer != null) timer.stop();
        entityMap.clear();
        backgroundImage = null;
        resetMovementKeys();
        inMenu = true;
        initMenu();
    }

    private void resetMovementKeys() {
        leftPressed = false;
        rightPressed = false;
        lastHorizontalDirection = 0;
    }

    private void updateContinuousMovement() {
        if (inMenu || game == null || game instanceof snake.SnakeGame) return;
        if (!game.isAlive() || game.isPause() || game.getState() != Game.GameState.PLAY) return;

        if (leftPressed && rightPressed) {
            if (lastHorizontalDirection < 0) game.moveLeft();
            else if (lastHorizontalDirection > 0) game.moveRight();
        } else if (leftPressed) {
            game.moveLeft();
        } else if (rightPressed) {
            game.moveRight();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (inMenu) return;
        if (game == null) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                if (game instanceof snake.SnakeGame) {
                    game.moveLeft();
                } else {
                    if (!leftPressed) lastHorizontalDirection = -1;
                    leftPressed = true;
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (game instanceof snake.SnakeGame) {
                    game.moveRight();
                } else {
                    if (!rightPressed) lastHorizontalDirection = 1;
                    rightPressed = true;
                }
                break;
            case KeyEvent.VK_UP:
                if (game instanceof snake.SnakeGame) {
                    ((snake.SnakeGame) game).setDirection(snake.SnakeGame.Direction.UP);
                }
                break;
            case KeyEvent.VK_DOWN:
                if (game instanceof snake.SnakeGame) {
                    ((snake.SnakeGame) game).setDirection(snake.SnakeGame.Direction.DOWN);
                }
                break;
            case KeyEvent.VK_SPACE: game.action(); break;
            case KeyEvent.VK_P: game.togglePlayPause(); pauseButton.setText(game.isPause() ? "Resume" : "Pause"); break;
            case KeyEvent.VK_R: if (game.hasLost() || game.hasWon()) game.reset(); break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: leftPressed = false; break;
            case KeyEvent.VK_RIGHT: rightPressed = false; break;
        }
    }
    @Override public void keyTyped(KeyEvent e) {}

    public JFrame getFrame() { return frame; }
    public JPanel getPanel() { return panel; }
    public boolean isInMenu() { return inMenu; }
    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
}