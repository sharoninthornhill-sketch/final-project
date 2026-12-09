import javafx.scene.image.Image;
import zero.Color;
import zero.GameApp;

/**
 * Represents the playable stray cat with an array-driven walk animation.
 */
public class Cat {
    private double x;
    private double y;
    private final double size = 36;
    private final double speed = 200;
    private final Image[] frames;

    private final double[] bobOffsets = new double[] { 0, -2 };
    private final Color[] coatFrames = new Color[] {
        Color.rgb(255, 165, 79),
        Color.rgb(238, 130, 50)
    };
    private int frameIndex = 0;
    private double animTimer = 0;

    /**
     * Creates a stray cat at the given starting coordinates.
     *
     * @param startX initial horizontal position
     * @param startY initial vertical position
     * @param frames array of walk-cycle sprite frames
     */
    public Cat(double startX, double startY, Image[] frames) {
        this.x = startX;
        this.y = startY;
        this.frames = frames;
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

        int totalFrames = (frames != null && frames.length > 0) ? frames.length : coatFrames.length;
        if (horizontal != 0 || vertical != 0) {
            animTimer += seconds;
            if (animTimer >= 0.14) {
                animTimer = 0;
                frameIndex = (frameIndex + 1) % totalFrames;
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
     * Draws the stray cat on the canvas using its current array animation frame.
     *
     * @param app active GameApp canvas
     */
    public void draw(GameApp app) {
        double drawY = y + bobOffsets[frameIndex % bobOffsets.length];
        if (frames != null && frames.length > 0 && frames[frameIndex] != null) {
            app.image(frames[frameIndex], x, drawY, size, size);
        } else {
            app.fill(coatFrames[frameIndex % coatFrames.length]);
            app.rect(x, drawY, size, size);
            app.rect(x + 2, drawY - 6, 8, 6);
            app.rect(x + size - 10, drawY - 6, 8, 6);
        }
    }
}