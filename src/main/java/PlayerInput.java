import zero.GameApp;
import zero.Key;

/**
 * Reads keyboard movement input from arrow keys or WASD.
 */
public class PlayerInput {
    private final GameApp game;

    /**
     * Creates an input handler bound to the active game instance.
     *
     * @param game active GameApp instance
     */
    public PlayerInput(GameApp game) {
        this.game = game;
    }

    /**
     * Returns horizontal movement direction (-1 left, 0 none, 1 right).
     *
     * @return horizontal input value
     */
    public int horizontal() {
        int direction = 0;
        if (game.keyDown(Key.LEFT) || game.keyDown(Key.A)) direction--;
        if (game.keyDown(Key.RIGHT) || game.keyDown(Key.D)) direction++;
        return direction;
    }

    /**
     * Returns vertical movement direction (-1 up, 0 none, 1 down).
     *
     * @return vertical input value
     */
    public int vertical() {
        int direction = 0;
        if (game.keyDown(Key.UP) || game.keyDown(Key.W)) direction--;
        if (game.keyDown(Key.DOWN) || game.keyDown(Key.S)) direction++;
        return direction;
    }
}