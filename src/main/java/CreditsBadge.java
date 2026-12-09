import zero.ui.Label;

/**
 * Displays a small credit label in the control bar.
 */
public class CreditsBadge {
    private final String message;

    /**
     * Creates a credits badge with the given game title or note.
     *
     * @param message text to append to the badge
     */
    public CreditsBadge(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Badge message must not be null.");
        }
        this.message = message;
    }

    /**
     * Formats the full badge text.
     *
     * @return formatted credit string
     */
    public String text() {
        return "Made with Zero: " + message;
    }

    /**
     * Returns a UI Label containing the badge text.
     *
     * @return badge Label
     */
    public Label view() {
        return new Label(text());
    }
}