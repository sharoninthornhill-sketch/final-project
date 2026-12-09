import javafx.scene.image.Image;
import zero.Color;
import zero.GameApp;
import zero.Key;
import zero.Sound;
import zero.ui.Button;
import zero.ui.Column;
import zero.ui.Label;
import zero.ui.Row;

/**
 * Main entry point for Alley Cat Dinner, built for the "Somewhere, It's Dinner" Game Jam.
 */
public class Main extends GameApp {
    private static final int STATE_TITLE = 0;
    private static final int STATE_PLAYING = 1;
    private static final int STATE_END = 2;

    private int gameState = STATE_TITLE;

    private Image catSprite;
    private Image trashCanImage;
    private Image fishImage;
    private Image spoiledImage;
    private Sound eatSound;

    private Cat cat;
    private PlayerInput input;
    private TrashCan[] trashCans;
    private FoodItem[] scraps;

    private ScoreDisplay scoreDisplay;
    private Label statusLabel;
    private Button actionButton;

    private int score;
    private int bestScore;
    private double timeLeft;

    /**
     * Configures the window size and padding before setup.
     */
    @Override
    public void settings() {
        padding(20);
        size(640, 420);
    }

    /**
     * Safely attempts to load an image resource, returning null if the file is missing.
     */
    private Image tryLoadImage(String path) {
        try {
            return loadImage(path);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Safely attempts to load a sound resource, returning null if the file is missing.
     */
    private Sound tryLoadSound(String path) {
        try {
            return loadSound(path);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Loads images, initializes UI controls, and displays the title screen.
     */
    @Override
    public void setup() {
        catSprite = tryLoadImage("/media-demo/cat_strip2.png");
        trashCanImage = tryLoadImage("/media-demo/trashcan.png");
        fishImage = tryLoadImage("/media-demo/fish.png");
        spoiledImage = tryLoadImage("/media-demo/spoiled_hazard.png");

        eatSound = tryLoadSound("/media-demo/chime.wav");
        if (eatSound != null) {
            eatSound.setVolume(1);
        }

        input = new PlayerInput(this);
        scoreDisplay = new ScoreDisplay();
        scoreDisplay.setCaption("Dinner Points");

        statusLabel = new Label("Press Start or SPACE to begin.");
        actionButton = new Button("Start Dinner Hunt");
        actionButton.onClick(() -> startRound());

        var badge = new CreditsBadge("Alley Cat Dinner");
        controls(new Column(8,
                new Row(12, scoreDisplay.view(), statusLabel, actionButton),
                badge.view()));

        showGame();
    }

    /**
     * Resets entities, score, and timer to start a fresh round.
     */
    public void startRound() {
        cat = new Cat(60, 200, catSprite);

        trashCans = new TrashCan[] {
            new TrashCan(160, 90, trashCanImage),
            new TrashCan(360, 140, trashCanImage),
            new TrashCan(220, 300, trashCanImage),
            new TrashCan(500, 260, trashCanImage)
        };

        scraps = new FoodItem[] {
            new FoodItem(280, 70, false, fishImage, null),
            new FoodItem(450, 100, false, fishImage, null),
            new FoodItem(140, 240, true, null, spoiledImage),
            new FoodItem(410, 330, true, null, spoiledImage)
        };

        score = 0;
        timeLeft = 35.0;
        scoreDisplay.setScore(score);
        actionButton.setText("Restart");
        statusLabel.setText("Time: 35s | Best: " + bestScore);
        gameState = STATE_PLAYING;
        showGame();
    }

    /**
     * Updates game logic, animations, collisions, and round timer.
     *
     * @param seconds elapsed time since the previous frame
     */
    @Override
    public void update(double seconds) {
        if (gameState == STATE_TITLE || gameState == STATE_END) {
            if (keyDown(Key.SPACE)) {
                startRound();
            }
            return;
        }

        timeLeft -= seconds;
        if (timeLeft <= 0) {
            timeLeft = 0;
            endRound();
            return;
        }

        statusLabel.setText("Time: " + (int) Math.ceil(timeLeft) + "s | Best: " + bestScore);

        cat.update(input.horizontal(), input.vertical(), seconds, width(), height());

        for (TrashCan can : trashCans) {
            can.update(seconds);
            if (!can.isSearched() && can.touches(cat)) {
                can.search();
                score += 2;
                scoreDisplay.setScore(score);
                playSound(eatSound);
            }
        }

        for (FoodItem item : scraps) {
            item.update(seconds, width(), height());
            if (item.touches(cat)) {
                if (item.isSpoiled()) {
                    score = Math.max(0, score - 1);
                } else {
                    score += 3;
                    playSound(eatSound);
                }
                scoreDisplay.setScore(score);
                item.respawn(width(), height());
            }
        }
    }

    private void endRound() {
        gameState = STATE_END;
        if (score > bestScore) {
            bestScore = score;
        }
        statusLabel.setText("Round Over! Best: " + bestScore);
        actionButton.setText("Play Again");
    }

    private void playSound(Sound sound) {
        if (sound != null) {
            sound.play();
        }
    }

    /**
     * Renders the active screen: title screen, alley gameplay, or end screen.
     */
    @Override
    public void draw() {
        background(Color.rgb(34, 38, 52));

        if (gameState == STATE_TITLE) {
            drawTitleScreen();
            return;
        }

        if (gameState == STATE_END) {
            drawEndScreen();
            return;
        }

        fill(Color.rgb(52, 58, 76));
        rect(0, 55, width(), height() - 55);

        fill(Color.rgb(230, 230, 240));
        textSize(16);
        text("WASD / Arrows: Move | Cans: +2 | Fish: +3 | Green Spoiled: -1", 16, 32);

        for (TrashCan can : trashCans) {
            can.draw(this);
        }
        for (FoodItem item : scraps) {
            item.draw(this);
        }
        cat.draw(this);
    }

    private void drawTitleScreen() {
        fill(Color.GOLD);
        textSize(34);
        text("ALLEY CAT DINNER", 165, 130);

        fill(Color.rgb(220, 225, 235));
        textSize(18);
        text("Somewhere, it's dinner—and you're a hungry stray!", 110, 180);
        text("• Move with WASD or Arrow Keys", 165, 225);
        text("• Rummage trash cans (+2) & catch fresh fish (+3)", 165, 255);
        text("• Avoid spoiled scraps (-1) before dusk ends!", 165, 285);

        fill(Color.rgb(144, 238, 144));
        textSize(20);
        text("Click 'Start Dinner Hunt' or press SPACE", 145, 345);
    }

    private void drawEndScreen() {
        fill(Color.GOLD);
        textSize(34);
        text("DINNER TIME IS OVER", 145, 130);

        fill(Color.rgb(235, 240, 245));
        textSize(22);
        text("Final Dinner Score: " + score, 200, 195);
        text("Personal Best: " + bestScore, 220, 235);

        String rank = score >= 20 ? "Alley Feast Legend!" : (score >= 10 ? "Full Belly!" : "Still Hungry...");
        fill(Color.rgb(135, 206, 250));
        text("Result: " + rank, 215, 280);

        fill(Color.rgb(144, 238, 144));
        textSize(18);
        text("Click 'Play Again' or press SPACE to beat your high score!", 105, 340);
    }

    /**
     * Launches the Zero game application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}