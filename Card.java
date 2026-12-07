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
        "FC-WheelAndDeal.png",
        "FC-YouOnlyGetToChooseOne.png"
    };

    // ---- Purple (immediate) cards: carried out at the start of the round ----
    public static final int GOOD_START = 1;        // Use rats normally OR pass 1-3 rat tails for that many rubies
    public static final int OPPORTUNIST = 2;       // Draw 4, may upgrade one; if no trade possible take a green 1-chip
    public static final int BEGINNERS_BONUS = 3;   // Fewest VP get a green 1-chip
    public static final int CHARITY = 4;           // Fewest rubies get 1 ruby
    public static final int CHOOSE_WISELY = 5;     // Droplet +2 OR 1 purple chip
    public static final int JUST_IN_TIME = 6;      // 4 VP OR remove a white 1-chip from your bag
    public static final int LESS_IS_MORE = 7;      // Draw 5; lowest sum gets a blue 2-chip, everyone else 1 ruby
    public static final int RAT_INFESTATION = 8;   // Double rat tails this round
    public static final int RATS_FRIENDS = 9;      // Any one 4-chip OR 1 VP per rat tail this round
    public static final int ROLL_THE_DIE = 10;     // Everyone rolls the bonus die once
    public static final int POT_FILLING_UP = 11;   // Move your droplet 1 space
    public static final int WHEEL_AND_DEAL = 12;   // May trade 1 ruby for any 1-chip (not purple or black)
    public static final int CHOOSE_ONE = 13;       // 1 black chip OR any one 2-chip OR 3 rubies

    // ---- Blue (ongoing) cards: apply during the round or at its end ----
    public static final int SECOND_CHANCE = 101;     // After 5 chips, continue or start over (once)
    public static final int SHINING_BRIGHT = 102;    // Ruby scoring space gives an extra ruby
    public static final int LIVING_IN_LUXURY = 103;  // White threshold is 9 this round
    public static final int LUCKY_DEVIL = 104;       // Ruby scoring space gives 2 extra VP, even if exploded
    public static final int MAGIC_POTION = 105;      // All flasks refilled free at end of round
    public static final int PUMPKIN_PARTY = 106;     // Orange chips move 1 extra space
    public static final int SCHADENFREUDE = 107;     // If your pot explodes, player to your left takes any 2-chip
    public static final int SEASONED = 108;          // White total exactly 7 at end: droplet +1
    public static final int STRONG_INGREDIENT = 109; // Stopped without exploding: draw up to 5, may place 1
    public static final int POT_IS_FULL = 110;       // Bonus die rollers roll twice
    public static final int WELL_STIRRED = 111;      // May put the first white chip drawn back into the bag

    public static final int WIDTH = 110;
    public static final int HEIGHT = 165;

    public Card(String name, String description, boolean immediate, int effectType) {
        this.name = name;
        this.description = description;
        this.immediate = immediate;
        this.effectType = effectType;
        this.image = lookupImage(name);
    }

    /**
     * Preloads all 24 FC-*.png assets from /image/ and matches them by card title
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
    public String getDescription() { return description; }
    public int getEffectType() { return effectType; }

    // ---- Ongoing effect queries ----
    public int getWhiteThreshold() { return effectType == LIVING_IN_LUXURY ? 9 : 7; }
    public int getOrangeMoveBonus() { return effectType == PUMPKIN_PARTY ? 1 : 0; }
    public boolean refillsFlasks() { return effectType == MAGIC_POTION; }
    public boolean doublesRatTails() { return effectType == RAT_INFESTATION; }
    public boolean exactSevenDroplet() { return effectType == SEASONED; }
    public boolean rollsTwice() { return effectType == POT_IS_FULL; }
    public int getRubySpaceExtraRubies() { return effectType == SHINING_BRIGHT ? 1 : 0; }
    public int getRubySpaceExtraPoints() { return effectType == LUCKY_DEVIL ? 2 : 0; }
    public boolean isSchadenfreude() { return effectType == SCHADENFREUDE; }
    public boolean isStrongIngredient() { return effectType == STRONG_INGREDIENT; }
    public boolean isSecondChance() { return effectType == SECOND_CHANCE; }
    public boolean isWellStirred() { return effectType == WELL_STIRRED; }

    /**
     * Carries out a purple (immediate) card. Anything a player must decide is queued
     * on the Round as a Choice, one per player in order starting from the start player.
     */
    public void apply(Board b, Round r) {
        if (!immediate) return;
        ArrayList<Player> players = b.getPlayers();

        switch (effectType) {
            case GOOD_START:
                for (Player p : b.playersFromStart()) {
                    int tails = Math.min(3, b.getRatTailSteps(p));
                    if (tails == 0) continue;
                    String[] opts = new String[tails + 1];
                    opts[0] = "Use rat stone normally";
                    for (int n = 1; n <= tails; n++) {
                        opts[n] = "Pass up " + n + " rat tail" + (n > 1 ? "s" : "") + " for " + n + " " + (n > 1 ? "rubies" : "ruby");
                    }
                    r.addChoice(new Choice(p, "A Good Start", opts, idx -> {
                        if (idx > 0) {
                            r.passRatTails(p, idx);
                            p.addRubies(idx);
                        }
                    }));
                }
                break;

            case OPPORTUNIST:
                for (Player p : b.playersFromStart()) {
                    ArrayList<Token> drawn = drawUpTo(p, 4);
                    ArrayList<Token> tradeable = new ArrayList<>();
                    ArrayList<String> opts = new ArrayList<>();
                    for (Token t : drawn) {
                        int next = nextValue(t);
                        if (next > 0 && b.canTake(t.getColor(), next)) {
                            tradeable.add(t);
                            opts.add("Trade " + t.getColor() + " " + t.getValue() + " for " + t.getColor() + " " + next);
                        }
                    }
                    if (tradeable.isEmpty()) {
                        p.getBag().addAll(drawn);
                        b.giveChip(p, "Green", 1);
                        continue;
                    }
                    opts.add("No trade");
                    r.addChoice(new Choice(p, "An Opportunist Moment - you drew " + listTokens(drawn),
                            opts.toArray(new String[0]), idx -> {
                        if (idx < tradeable.size()) {
                            Token old = tradeable.get(idx);
                            drawn.remove(old);
                            b.returnToStock(old);
                            b.giveChip(p, old.getColor(), nextValue(old));
                        }
                        p.getBag().addAll(drawn);
                    }));
                }
                break;

            case BEGINNERS_BONUS: {
                int minPts = Integer.MAX_VALUE;
                for (Player p : players) minPts = Math.min(minPts, p.getVictoryPoints());
                for (Player p : players) {
                    if (p.getVictoryPoints() == minPts) b.giveChip(p, "Green", 1);
                }
                break;
            }

            case CHARITY: {
                int minRubies = Integer.MAX_VALUE;
                for (Player p : players) minRubies = Math.min(minRubies, p.getRubies());
                for (Player p : players) {
                    if (p.getRubies() == minRubies) p.addRubies(1);
                }
                break;
            }

            case CHOOSE_WISELY:
                for (Player p : b.playersFromStart()) {
                    if (!b.canTake("Purple", 1)) {
                        p.getCauldron().moveDroplet(2); // the purple book isn't out yet, so only one option
                        continue;
                    }
                    r.addChoice(new Choice(p, "Choose Wisely",
                            new String[]{"Move droplet 2 spaces", "Take 1 purple chip"}, idx -> {
                        if (idx == 0) p.getCauldron().moveDroplet(2);
                        else b.giveChip(p, "Purple", 1);
                    }));
                }
                break;

            case JUST_IN_TIME:
                for (Player p : b.playersFromStart()) {
                    if (!p.getBag().containsWhite(1)) {
                        p.addVictoryPoints(4);
                        continue;
                    }
                    r.addChoice(new Choice(p, "Just In Time",
                            new String[]{"Take 4 victory points", "Remove 1 white 1-chip from your bag"}, idx -> {
                        if (idx == 0) p.addVictoryPoints(4);
                        else p.getBag().removeWhite(1);
                    }));
                }
                break;

            case LESS_IS_MORE: {
                int lowest = Integer.MAX_VALUE;
                int[] sums = new int[players.size()];
                for (int i = 0; i < players.size(); i++) {
                    Player p = players.get(i);
                    ArrayList<Token> drawn = drawUpTo(p, 5);
                    for (Token t : drawn) sums[i] += t.getValue();
                    p.getBag().addAll(drawn);
                    lowest = Math.min(lowest, sums[i]);
                }
                for (int i = 0; i < players.size(); i++) {
                    if (sums[i] == lowest) b.giveChip(players.get(i), "Blue", 2);
                    else players.get(i).addRubies(1);
                }
                break;
            }

            case RAT_INFESTATION:
                // Handled by Round when it places the rat stones (doublesRatTails()).
                break;

            case RATS_FRIENDS:
                for (Player p : b.playersFromStart()) {
                    int tails = b.getRatTailSteps(p);
                    ArrayList<String> opts = new ArrayList<>();
                    ArrayList<String> colors = new ArrayList<>();
                    for (String col : new String[]{"Blue", "Red", "Green", "Yellow"}) {
                        if (b.canTake(col, 4)) {
                            colors.add(col);
                            opts.add("Take a " + col + " 4-chip");
                        }
                    }
                    opts.add("Take " + tails + " VP (1 per rat tail)");
                    r.addChoice(new Choice(p, "Rats Are Your Friends", opts.toArray(new String[0]), idx -> {
                        if (idx < colors.size()) b.giveChip(p, colors.get(idx), 4);
                        else p.addVictoryPoints(tails);
                    }));
                }
                break;

            case ROLL_THE_DIE:
                for (Player p : players) {
                    applyBonusDieFace(p, (int) (Math.random() * 6));
                }
                break;

            case POT_FILLING_UP:
                for (Player p : players) p.getCauldron().moveDroplet(1);
                break;

            case WHEEL_AND_DEAL:
                for (Player p : b.playersFromStart()) {
                    if (p.getRubies() < 1) continue;
                    ArrayList<String> opts = new ArrayList<>();
                    ArrayList<String> colors = new ArrayList<>();
                    opts.add("Keep your rubies");
                    for (String col : new String[]{"Orange", "Blue", "Red", "Green", "Yellow"}) {
                        if (b.canTake(col, 1)) {
                            colors.add(col);
                            opts.add("1 ruby for a " + col + " 1-chip");
                        }
                    }
                    r.addChoice(new Choice(p, "Wheel And Deal", opts.toArray(new String[0]), idx -> {
                        if (idx > 0 && p.spendRubies(1)) b.giveChip(p, colors.get(idx - 1), 1);
                    }));
                }
                break;

            case CHOOSE_ONE:
                for (Player p : b.playersFromStart()) {
                    ArrayList<String> opts = new ArrayList<>();
                    ArrayList<String[]> chips = new ArrayList<>();
                    if (b.canTake("Black", 1)) { opts.add("Take 1 black chip"); chips.add(new String[]{"Black", "1"}); }
                    for (String col : new String[]{"Blue", "Red", "Green", "Yellow"}) {
                        if (b.canTake(col, 2)) { opts.add("Take a " + col + " 2-chip"); chips.add(new String[]{col, "2"}); }
                    }
                    opts.add("Take 3 rubies");
                    r.addChoice(new Choice(p, "You Only Get To Choose One", opts.toArray(new String[0]), idx -> {
                        if (idx < chips.size()) b.giveChip(p, chips.get(idx)[0], Integer.parseInt(chips.get(idx)[1]));
                        else p.addRubies(3);
                    }));
                }
                break;
        }
    }

    /** Next higher chip value of the same color (1 -> 2 -> 4), or 0 if none exists. */
    private static int nextValue(Token t) {
        String c = t.getColor();
        boolean hasLarger = c.equals("Blue") || c.equals("Red") || c.equals("Green") || c.equals("Yellow");
        if (!hasLarger) return 0;
        if (t.getValue() == 1) return 2;
        if (t.getValue() == 2) return 4;
        return 0;
    }

    private static ArrayList<Token> drawUpTo(Player p, int n) {
        ArrayList<Token> drawn = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            Token t = p.drawToken();
            if (t != null) drawn.add(t);
        }
        return drawn;
    }

    private static String listTokens(ArrayList<Token> tokens) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tokens.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(tokens.get(i).toString());
        }
        return sb.toString();
    }

    /** Bonus die faces: 0 = orange chip, 1/2 = 1 VP, 3 = 2 VP, 4 = droplet +1, 5 = 1 ruby. */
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

    public static final String[] DIE_FACE_NAMES = {"Orange 1-chip", "+1 VP", "+1 VP", "+2 VP", "Droplet +1", "+1 Ruby"};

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
