import javafx.scene.image.Image;
import zero.Color;
import zero.GameApp;

/**
 * Represents a scavengeable alley trash can with an animated pulsing indicator.
 * Hits Rule #2 requirements using a code-driven pulsing animation.
 */
public class TrashCan {
    private final double x;
    private final double y;
    // Base visual size
    private final double size = 32; 
    private boolean searched;
    
    // The static base image
    private final Image baseImage; 

    // Array driving the pulsing glint animation over the lid
    private final Color[] glintFrames = new Color[] {
        Color.GOLD,
        Color.rgb(255, 225, 100),
        Color.rgb(218, 165, 32)
    };
    private int frameIndex = 0;
    private double timer = 0;

    /**
     * Creates a trash can at the specified alley coordinates.
     *
     * @param x horizontal position
     * @param y vertical position
     * @param baseImage the static 32x32 sprite of the trash can
     */
    public TrashCan(double x, double y, Image baseImage) {
        this.x = x;
        this.y = y;
        this.baseImage = baseImage;
    }

    /**
     * Advances the lid glint animation while unsearched.
     *
     * @param seconds elapsed frame time
     */
    public void update(double seconds) {
        if (searched) {
            return;
        }
        timer += seconds;
        if (timer >= 0.25) {
            timer = 0;
            frameIndex = (frameIndex + 1) % glintFrames.length;
        }
    }

    /**
     * Returns whether this trash can has already been rummaged.
     *
     * @return true if already searched
     */
    public boolean isSearched() {
        return searched;
    }

    /**
     * Marks the trash can as searched, disabling the glint animation.
     */
    public void search() {
        searched = true;
    }

    /**
     * Checks whether the stray cat touches this trash can.
     *
     * @param cat the player cat
     * @return true if colliding
     */
    public boolean touches(Cat cat) {
        return cat.touches(x, y, size);
    }

    /**
     * Draws the trash can image and animated lid indicator.
     *
     * @param app active GameApp canvas
     */
    public void draw(GameApp app) {
        if (baseImage != null) {
            // Draw the base sprite
            app.image(baseImage, x, y, size, size);
        } else {
            // Fallback shape if image loading fails
            app.fill(searched ? Color.rgb(90, 95, 105) : Color.rgb(120, 130, 145));
            app.rect(x, y + 6, size, size - 6);
        }

        // Draw animated indicator over the lid area (searched is gray, unsearched is glint array)
        app.fill(searched ? Color.rgb(70, 75, 85) : glintFrames[frameIndex]);
        // The lid rim
        app.rect(x - 2, y + 2, size + 4, 6); 
    }
}