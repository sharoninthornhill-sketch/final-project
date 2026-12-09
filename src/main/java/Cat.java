import javafx.scene.image.Image;
import zero.Color;
import zero.GameApp;

/**
 * Represents the playable stray cat with an animated walk cycle.
 */
public class Cat {
    private double x;
    private double y;
    private final double size = 32;
    private final double speed = 200;
    private final Image sprite;

    // Array used to drive animation bobbing/color frames
    private final double[] bobOffsets = new double[] { 0, -3, 0, -2 };
    private final Color[] coatFrames = new Color[] {
        Color.rgb(255, 165, 79),
        Color.rgb(238, 130, 50),
        Color.rgb(210, 105, 30),
        Color.rgb(238, 130, 50)
    };
    private int frameIndex = 0;
    private double animTimer = 0;

    /**
     * Creates a stray cat at the given starting coordinates.
     *
     * @param startX initial horizontal position
     * @param startY initial vertical position
     * @param sprite cat sprite image (optional; uses fallback shapes if null)
     */
    public Cat(double startX, double startY, Image sprite) {
        this.x = startX;
        this.y = startY;
        this.sprite = sprite;
    }

    /**
     * Updates the cat's position and advances animation frames while moving.
     *
     * @param horizontal   horizontal input (-1, 0, or 1)
     * @param vertical     vertical input (-1, 0, or 1)
     * @param seconds      elapsed frame time
     * @param canvasWidth  width of the play area
     * @param canvasHeight height of the play area
     */
    public void update(int horizontal, int vertical, double seconds,
                       double canvasWidth, double canvasHeight) {
        x += horizontal * speed * seconds;
        y += vertical * speed * seconds;

        x = Math.max(0, Math.min(x, canvasWidth - size));
        y = Math.max(55, Math.min(y, canvasHeight - size));

        if (horizontal != 0 || vertical != 0) {
            animTimer += seconds;
            if (animTimer >= 0.10) {
                animTimer = 0;
                frameIndex = (frameIndex + 1) % bobOffsets.length;
            }
        } else {
            frameIndex = 0;
        }
    }

    /**
     * Checks axis-aligned bounding box overlap with another square object.
     *
     * @param otherX    other object's x coordinate
     * @param otherY    other object's y coordinate
     * @param otherSize other object's width/height
     * @return true if the cat overlaps the other object
     */
    public boolean touches(double otherX, double otherY, double otherSize) {
        return x + size >= otherX && x <= otherX + otherSize
                && y + size >= otherY && y <= otherY + otherSize;
    }

    /**
     * Draws the stray cat on the canvas using its current animation frame.
     *
     * @param app active GameApp canvas
     */
    public void draw(GameApp app) {
        double drawY = y + bobOffsets[frameIndex];
        if (sprite != null) {
            app.image(sprite, x, drawY, size, size);
        } else {
            app.fill(coatFrames[frameIndex]);
            app.rect(x, drawY, size, size);
            app.rect(x + 2, drawY - 6, 8, 6);
            app.rect(x + size - 10, drawY - 6, 8, 6);
        }
    }
}