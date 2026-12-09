import javafx.scene.image.Image;
import zero.Color;
import zero.GameApp;

/**
 * Represents either a fresh dinner scrap (using fishImage, +3 points) 
 * or a spoiled food hazard (using spoiledImage, -1 point).
 * Hits Rule #2 by animating movement across the alley.
 */
public class FoodItem {
    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double size = 20;
    private final boolean spoiled;
    
    // Sprites for both types
    private final Image fishImage; 
    private final Image spoiledImage;

    /**
     * Creates a moving food scrap in the alley.
     *
     * @param x             initial x coordinate
     * @param y             initial y coordinate
     * @param spoiled       true if this item penalizes the player on contact
     * @param fishImage     image used if fresh (+3)
     * @param spoiledImage image used if spoiled (-1)
     */
    public FoodItem(double x, double y, boolean spoiled, Image fishImage, Image spoiledImage) {
        this.x = x;
        this.y = y;
        this.spoiled = spoiled;
        this.fishImage = fishImage;
        this.spoiledImage = spoiledImage;
        // Spoiled mold moves slower than scurrying fresh fish
        this.vx = spoiled ? 75 : 110;
        this.vy = spoiled ? 60 : -85;
    }

    /**
     * Moves the food item and bounces it off the alley boundaries.
     *
     * @param seconds      elapsed frame time
     * @param canvasWidth  width of the canvas
     * @param canvasHeight height of the canvas
     */
    public void update(double seconds, double canvasWidth, double canvasHeight) {
        x += vx * seconds;
        y += vy * seconds;

        // Bounce horizontally
        if (x <= 0 || x >= canvasWidth - size) {
            vx = -vx;
            x = Math.max(0, Math.min(x, canvasWidth - size));
        }
        // Bounce vertically, restricted to alley ground
        if (y <= 55 || y >= canvasHeight - size) {
            vy = -vy;
            y = Math.max(55, Math.min(y, canvasHeight - size));
        }
    }

    /**
     * Relocates the item to a new random spot in the alley after collection.
     *
     * @param canvasWidth  width of the canvas
     * @param canvasHeight height of the canvas
     */
    public void respawn(double canvasWidth, double canvasHeight) {
        x = 40 + Math.random() * (canvasWidth - 100);
        y = 80 + Math.random() * (canvasHeight - 130);
    }

    /**
     * Returns whether this item is spoiled food.
     *
     * @return true if spoiled
     */
    public boolean isSpoiled() {
        return spoiled;
    }

    /**
     * Checks collision with the player cat.
     *
     * @param cat the player cat
     * @return true if overlapping
     */
    public boolean touches(Cat cat) {
        return cat.touches(x, y, size);
    }

    /**
     * Renders the food item using the correct sprite based on type.
     *
     * @param app active GameApp canvas
     */
    public void draw(GameApp app) {
        // Choose the correct sprite based on spoiled status
        Image current = spoiled ? spoiledImage : fishImage;
        
        if (current != null) {
            app.image(current, x, y, size, size);
        } else {
            // Fallback colors if image loading fails
            app.fill(spoiled ? Color.rgb(110, 190, 75) : Color.rgb(100, 180, 255));
            app.rect(x, y, size, size);
        }
    }
}