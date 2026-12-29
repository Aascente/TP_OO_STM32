package common;

import java.awt.event.*;

public class Controller implements KeyListener, ActionListener {
    private Game game;
    private View view;

    public Controller(View view) {
        this.view = view;
        view.getFrame().addKeyListener(this);
    }

    public Controller(Game game, View view) {
        this.game = game;
        this.view = view;
        view.getFrame().addKeyListener(this);
    }

    public void setGame(Game game) { this.game = game; }
    public Game getGame() { return game; }

    @Override
    public void keyPressed(KeyEvent e) {
        if (view.isInMenu()) return;
        if (game == null) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: game.moveLeft(); break;
            case KeyEvent.VK_RIGHT: game.moveRight(); break;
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
            case KeyEvent.VK_P: game.togglePlayPause(); break;
            case KeyEvent.VK_R: if (game.hasLost() || game.hasWon()) game.reset(); break;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void actionPerformed(ActionEvent e) {}
}
