package common;

public class GameFactory {
    public enum TypeGame { PONG, SPACE_INVADERS, SNAKE }

    public static Game createGame(TypeGame type, View view) {
        switch (type) {
            case PONG: return new pong.PongGame(view);
            case SPACE_INVADERS: return new spaceinvaders.SpaceInvadersGame(view);
            case SNAKE: return new snake.SnakeGame(view);
            default: throw new IllegalArgumentException("Unknown game type: " + type);
        }
    }

    public static Game createGame(String typeName, View view) {
        try {
            TypeGame type = TypeGame.valueOf(typeName.toUpperCase());
            return createGame(type, view);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown game type: " + typeName);
        }
    }
}