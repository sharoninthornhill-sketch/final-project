import zero.ui.Element;
import zero.ui.Label;

/**
 * Displays and updates the player's current score label in the UI bar.
 */
public class ScoreDisplay {
    private final Label label = new Label("Score: 0");
    private String caption = "Score";
    private int points;

    /**
     * Updates the displayed score value.
     *
     * @param points new score total
     */
    public void setScore(int points) {
        this.points = points;
        refresh();
    }

    private void refresh() {
        label.setText(caption + ": " + points);
    }

    /**
     * Sets the label prefix shown before the score number.
     *
     * @param caption label text prefix
     */
    public void setCaption(String caption) {
        if (caption == null) {
            throw new IllegalArgumentException("Score caption must not be null.");
        }
        this.caption = caption;
        refresh();
    }

    /**
     * Returns the UI element for layout placement.
     *
     * @return label UI element
     */
    public Element view() {
        return label;
    }
}