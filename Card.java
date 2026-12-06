import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import javax.imageio.ImageIO;

public class Card implements Enlargeable {
    private String name;
    private String description;
    private boolean immediate;
    private int effectType;
    private int amount;
    private String[] options;
    private BufferedImage image;

    // Cache of loaded Fortune Card PNGs mapped by normalized card name
    private static final HashMap<String, BufferedImage> CARD_IMAGES = new HashMap<>();
    private static boolean imagesLoaded = false;

    private static final String[] CARD_FILES = {
        "FC-AGoodStart.png",
        "FC-ASecondChance.png",
        "FC-AnOpportunistMoment.png",
        "FC-Beginner'sBonus.png",
        "FC-Charity.png",
        "FC-ChooseWisely.png",
        "FC-It'sShiningExtraBright.png",
        "FC-JustInTime.png",
        "FC-LessIsMore.png",
        "FC-LivingInLuxury.png",
        "FC-LuckyDevil.png",
        "FC-MagicPotion.png",
        "FC-PumpkinPatchParty.png",
        "FC-RatInfestation.png",
        "FC-RatsAreYourFriends.png",
        "FC-RollTheDie.png",
        "FC-Schadenfreude.png",
        "FC-SeasonedPerfectly.png",
        "FC-StrongIngredient.png",
        "FC-ThePotIsFillingUp.png",
        "FC-ThePotIsFull.png",
        "FC-WellStirred.png",
        "FC-WheelAndDeal.png"
    };

    // Purple (Immediate) constants
    public static final int DROPLET = 1;
    public static final int RUBY_FEWEST = 2;
    public static final int TOKEN_FEWEST_POINTS = 3;
    public static final int DOUBLE_RATS = 4;
    public static final int ROLL_ALL = 5;
    public static final int DRAW_CHIPS = 6;
    public static final int CHOICE = 7;

    // Blue (Ongoing) constants
    public static final int RAISE_LIMIT = 101;
    public static final int ORANGE_BONUS = 102;
    public static final int FLASK_REFILL = 103;
    public static final int EXACT_SEVEN = 104;
    public static final int RUBY_SPACE_RUBY = 105;
    public static final int RUBY_SPACE_POINTS = 106;
    public static final int ROLL_TWICE = 107;

    public static final int WIDTH = 110;
    public static final int HEIGHT = 165;

    public Card(String name, String description, boolean immediate, int effectType, int amount, String[] options, BufferedImage image) {
        this.name = name;
        this.description = description;
        this.immediate = immediate;
        this.effectType = effectType;
        this.amount = amount;
        this.options = options;
        this.image = (image != null) ? image : lookupImage(name);
    }

    /**
     * Preloads all 23 FC-*.png assets from /image/ and matches them by card title
     * (ignoring spaces, punctuation, and case so "A Good Start" matches "FC-AGoodStart.png").
     */
    public static void preloadImages() {
        if (imagesLoaded) return;
        imagesLoaded = true;
        for (String file : CARD_FILES) {
            try {
                URL url = Card.class.getResource("/image/" + file);
                if (url != null) {
                    BufferedImage img = ImageIO.read(url);
                    String key = normalizeKey(file.substring(3, file.length() - 4)); // strip "FC-" and ".png"
                    CARD_IMAGES.put(key, img);
                } else {
                    System.out.println("Missing Fortune Card image: /image/" + file);
                }
            } catch (Exception e) {
                System.out.println("Error loading Fortune Card image: " + file);
            }
        }
    }

    public static BufferedImage lookupImage(String cardName) {
        preloadImages();
        if (cardName == null) return null;
        return CARD_IMAGES.get(normalizeKey(cardName));
    }

    private static String normalizeKey(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public boolean isImmediate() { return immediate; }
    public String getName() { return name; }
    public String[] getOptions() { return options; }

    public void apply(Board b, Round r) {
        if (!immediate) return;
        ArrayList<Player> players = b.getPlayers();

        switch (effectType) {
            case DROPLET:
                for (Player p : players) {
                    p.getCauldron().moveDroplet(amount);
                }
                break;

            case RUBY_FEWEST:
                int minRubies = Integer.MAX_VALUE;
                for (Player p : players) {
                    if (p.getRubies() < minRubies) minRubies = p.getRubies();
                }
                for (Player p : players) {
                    if (p.getRubies() == minRubies) p.addRubies(amount);
                }
                break;

            case TOKEN_FEWEST_POINTS:
                int minPts = Integer.MAX_VALUE;
                for (Player p : players) {
                    if (p.getVictoryPoints() < minPts) minPts = p.getVictoryPoints();
                }
                for (Player p : players) {
                    if (p.getVictoryPoints() == minPts) {
                        p.getBag().add(new GreenToken(1));
                    }
                }
                break;

            case DOUBLE_RATS:
                for (Player p : players) {
                    int currentRats = b.getRatTailSteps(p);
                    p.getCauldron().setRatSteps(currentRats * 2);
                }
                break;

            case ROLL_ALL:
                for (Player p : players) {
                    int roll = (int) (Math.random() * 6);
                    applyBonusDieFace(p, roll);
                }
                break;

            case DRAW_CHIPS:
                int lowestSum = Integer.MAX_VALUE;
                int[] sums = new int[players.size()];
                for (int i = 0; i < players.size(); i++) {
                    Player p = players.get(i);
                    ArrayList<Token> drawn = new ArrayList<>();
                    int sum = 0;
                    for (int k = 0; k < amount; k++) {
                        Token t = p.drawToken();
                        if (t != null) {
                            drawn.add(t);
                            sum += t.getValue();
                        }
                    }
                    sums[i] = sum;
                    if (sum < lowestSum) lowestSum = sum;
                    p.getBag().addAll(drawn);
                }
                for (int i = 0; i < players.size(); i++) {
                    if (sums[i] == lowestSum) {
                        players.get(i).addRubies(1);
                    }
                }
                break;

            case CHOICE:
                if (options != null && options.length > 0) {
                    r.startChoice(options);
                }
                break;
        }
    }

    public static void applyBonusDieFace(Player p, int face) {
        switch (face) {
            case 0: p.getBag().add(new OrangeToken()); break;
            case 1:
            case 2: p.addVictoryPoints(1); break;
            case 3: p.addVictoryPoints(2); break;
            case 4: p.getCauldron().moveDroplet(1); break;
            case 5: p.addRubies(1); break;
        }
    }

    public int getExplodeLimitBonus() { return effectType == RAISE_LIMIT ? amount : 0; }
    public int getRubyBonus() { return effectType == RUBY_SPACE_RUBY ? amount : 0; }
    public int getRubySpacePoints() { return effectType == RUBY_SPACE_POINTS ? amount : 0; }
    public int getOrangeMoveBonus() { return effectType == ORANGE_BONUS ? amount : 0; }
    public boolean refillsFlasks() { return effectType == FLASK_REFILL; }
    public boolean doublesRatTails() { return effectType == DOUBLE_RATS; }
    public boolean exactSevenDroplet() { return effectType == EXACT_SEVEN; }
    public boolean rollsTwice() { return effectType == ROLL_TWICE; }

    @Override
    public void draw(Graphics g, int x, int y) {
        if (image == null) {
            image = lookupImage(name);
        }
        if (image != null) {
            g.drawImage(image, x, y, WIDTH, HEIGHT, null);
        } else {
            g.setColor(immediate ? new Color(115, 55, 145) : new Color(45, 95, 165));
            g.fillRoundRect(x, y, WIDTH, HEIGHT, 12, 12);
            g.setColor(Color.WHITE);
            g.drawRoundRect(x, y, WIDTH, HEIGHT, 12, 12);

            g.setFont(new Font("Serif", Font.BOLD, 11));
            g.drawString(name, x + 6, y + 18);

            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            drawWrappedText(g, description, x + 6, y + 36, WIDTH - 12);
        }
    }

    private void drawWrappedText(Graphics g, String text, int x, int y, int maxWidth) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String w : words) {
            if (g.getFontMetrics().stringWidth(line + w) > maxWidth) {
                g.drawString(line.toString(), x, lineY);
                line = new StringBuilder(w + " ");
                lineY += 12;
            } else {
                line.append(w).append(" ");
            }
        }
        g.drawString(line.toString(), x, lineY);
    }

    @Override
    public int getWidth() { return WIDTH; }

    @Override
    public int getHeight() { return HEIGHT; }
}
