import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

public class Board {
    private int day;
    public static final int MAX_DAYS = 9;
    private ArrayList<Player> players;
    private int startPlayer;
    private ArrayList<Card> fortuneDeck;
    private ArrayList<Card> discardDeck;
    private ArrayList<PotSpace> potSpaces;
    private HashSet<Integer> ratTailSpaces;
    private HashMap<String, int[]> shopPrices;
    private HashMap<String, Integer> chipStock;
    private HashSet<String> unlockedColors;

    public Board(ArrayList<Player> players) {
        this.players = players;
        this.day = 1;
        this.startPlayer = (int) (Math.random() * players.size());
        this.fortuneDeck = new ArrayList<>();
        this.discardDeck = new ArrayList<>();
        this.potSpaces = new ArrayList<>();
        this.ratTailSpaces = new HashSet<>();
        this.shopPrices = new HashMap<>();
        this.chipStock = new HashMap<>();
        this.unlockedColors = new HashSet<>();

        buildPot();
        buildRatTails();
        buildShop();
        buildFortuneDeck();
    }

    private void buildPot() {
        // 54 spaces (0 to 53). Spiral coordinates relative to a 360x360 cauldron panel.
        int[] coinsTable = {
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 15, 16, 16, 17,
            17, 18, 18, 19, 19, 20, 20, 21, 21, 22, 22, 23, 23, 24, 24, 25, 25, 26,
            26, 27, 27, 28, 28, 29, 29, 30, 30, 31, 31, 32, 32, 33, 33, 35
        };
        int[] vpTable = {
            0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4,
            4, 4, 5, 5, 5, 5, 6, 6, 6, 7, 7, 7, 8, 8, 8, 9, 9, 9,
            10, 10, 10, 11, 11, 11, 12, 12, 12, 13, 13, 13, 14, 14, 14, 15
        };
        HashSet<Integer> rubySpaces = new HashSet<>(Arrays.asList(
            5, 9, 13, 16, 20, 24, 28, 30, 34, 36, 40, 42, 46, 50, 52
        ));

        // Space positions follow the spiral printed on the pot art, measured relative to the pot's centre:
        // space 0 in the middle, winding outward 4 times, the spaces spread evenly along the curve.
        double rMax = 160.0, turns = 4.0, ySquash = 0.6;
        int samples = 20000;
        double thetaMax = turns * 2 * Math.PI;
        double[] px = new double[samples + 1], py = new double[samples + 1], len = new double[samples + 1];
        for (int k = 0; k <= samples; k++) {
            double th = thetaMax * k / samples;
            double r = rMax * th / thetaMax;
            px[k] = r * Math.cos(th);
            py[k] = r * Math.sin(th) * ySquash;
            if (k > 0) len[k] = len[k - 1] + Math.hypot(px[k] - px[k - 1], py[k] - py[k - 1]);
        }
        int j = 0;
        for (int i = 0; i <= Cauldron.LAST_SPACE; i++) {
            double target = len[samples] * i / Cauldron.LAST_SPACE;
            while (len[j] < target) j++;
            int sx = (int) Math.round(px[j]) - PotSpace.WIDTH / 2;
            int sy = (int) Math.round(py[j]) - PotSpace.HEIGHT / 2;
            potSpaces.add(new PotSpace(coinsTable[i], vpTable[i], rubySpaces.contains(i), sx, sy));
        }
    }

    private void buildRatTails() {
        // Rat tails printed on the scoring track, stored as the space just past each tail
        // (tails sit between 1|2, 4|5, 7|8, 10|11, then between every other space from 12|13 to 48|49)
        int[] tails = {2, 5, 8, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31, 33, 35, 37, 39, 41, 43, 45, 47, 49};
        for (int t : tails) ratTailSpaces.add(t);
    }

    private void buildShop() {
        shopPrices.put("Orange", new int[]{3});
        shopPrices.put("Blue",   new int[]{4, 8, 14});
        shopPrices.put("Red",    new int[]{5, 9, 15});
        shopPrices.put("Yellow", new int[]{8, 12, 18});
        shopPrices.put("Green",  new int[]{6, 11, 21});
        shopPrices.put("Purple", new int[]{10});
        shopPrices.put("Black",  new int[]{10});

        chipStock.put("Orange1", 20);
        chipStock.put("Blue1", 15); chipStock.put("Blue2", 10); chipStock.put("Blue4", 10);
        chipStock.put("Red1", 15);  chipStock.put("Red2", 10);  chipStock.put("Red4", 10);
        chipStock.put("Yellow1", 15); chipStock.put("Yellow2", 10); chipStock.put("Yellow4", 10);
        chipStock.put("Green1", 15); chipStock.put("Green2", 10); chipStock.put("Green4", 10);
        chipStock.put("Purple1", 15);
        chipStock.put("Black1", 18);

        unlockedColors.addAll(Arrays.asList("Orange", "Blue", "Red", "Green", "Black"));
    }

    /**
     * The 24 Fortune Teller cards, worded and behaving as printed on the card art (image/FC-*.png).
     * Purple cards (immediate = true) happen at the start of the round; blue cards last the whole round.
     */
    private void buildFortuneDeck() {
        fortuneDeck.add(new Card("A Good Start", "Choose: use your rat stone normally OR pass up 1-3 rat tails and take that many rubies instead.", true, Card.GOOD_START));
        fortuneDeck.add(new Card("A Second Chance", "After you have placed the first 5 chips in your pot, choose to continue OR begin the round all over again. You get this choice only once.", false, Card.SECOND_CHANCE));
        fortuneDeck.add(new Card("An Opportunist Moment", "Draw 4 chips from your bag. You may trade 1 of them for a chip of the same color with the next higher value. If you can't make a trade, take 1 green 1-chip. Put all the chips back into the bag.", true, Card.OPPORTUNIST));
        fortuneDeck.add(new Card("Beginner's Bonus", "The player(s) with the fewest victory points receive(s) 1 green 1-chip.", true, Card.BEGINNERS_BONUS));
        fortuneDeck.add(new Card("Charity", "The player(s) with the fewest rubies receive(s) 1 ruby.", true, Card.CHARITY));
        fortuneDeck.add(new Card("Choose Wisely", "Choose: move your droplet 2 spaces forward OR take 1 purple chip.", true, Card.CHOOSE_WISELY));
        fortuneDeck.add(new Card("It's Shining Extra Bright", "If you reach a scoring space with a ruby this round, you get an extra ruby.", false, Card.SHINING_BRIGHT));
        fortuneDeck.add(new Card("Just In Time", "Choose: take 4 victory points OR remove 1 white 1-chip from your bag.", true, Card.JUST_IN_TIME));
        fortuneDeck.add(new Card("Less Is More", "All players draw 5 chips. The player(s) with the lowest sum take(s) 1 blue 2-chip. All other players receive 1 ruby. Put all the chips back into the bag.", true, Card.LESS_IS_MORE));
        fortuneDeck.add(new Card("Living In Luxury", "The threshold for white chips is raised in this round from 7 to 9.", false, Card.LIVING_IN_LUXURY));
        fortuneDeck.add(new Card("Lucky Devil", "If you reach a scoring space with a ruby this round, you get an extra 2 victory points, even if your pot has exploded.", false, Card.LUCKY_DEVIL));
        fortuneDeck.add(new Card("Magic Potion", "At the end of the round, all flasks get a free refill.", false, Card.MAGIC_POTION));
        fortuneDeck.add(new Card("Pumpkin Patch Party", "In this round, every orange chip is moved 1 extra space forward.", false, Card.PUMPKIN_PARTY));
        fortuneDeck.add(new Card("Rat Infestation", "Double the number of rat tails in this round.", true, Card.RAT_INFESTATION));
        fortuneDeck.add(new Card("Rats Are Your Friends", "Choose: take any one 4-chip OR 1 victory point for each rat tail you get this turn.", true, Card.RATS_FRIENDS));
        fortuneDeck.add(new Card("Roll The Die", "Everyone rolls the die once and gets the bonus shown.", true, Card.ROLL_THE_DIE));
        fortuneDeck.add(new Card("Schadenfreude", "If your pot explodes this round, the player to your left gets any one 2-chip.", false, Card.SCHADENFREUDE));
        fortuneDeck.add(new Card("Seasoned Perfectly", "If your white chips total exactly 7 at the end of the round, you get to move your droplet 1 space forward.", false, Card.SEASONED));
        fortuneDeck.add(new Card("Strong Ingredient", "Beginning with the start player, if you stopped without an explosion, draw up to 5 chips from your bag. You may place 1 of them in your pot.", false, Card.STRONG_INGREDIENT));
        fortuneDeck.add(new Card("The Pot Is Filling Up", "Move your droplet 1 space forward.", true, Card.POT_FILLING_UP));
        fortuneDeck.add(new Card("The Pot Is Full", "Any player who gets to roll the die this round rolls twice.", false, Card.POT_IS_FULL));
        fortuneDeck.add(new Card("Well Stirred", "In this round, you may put the first white chip you draw back into the bag.", false, Card.WELL_STIRRED));
        fortuneDeck.add(new Card("Wheel And Deal", "You can trade 1 ruby for any one 1-chip (not purple or black).", true, Card.WHEEL_AND_DEAL));
        fortuneDeck.add(new Card("You Only Get To Choose One", "Choose: take 1 black chip OR any one 2-chip OR 3 rubies.", true, Card.CHOOSE_ONE));
    }

    public Card drawFortune() {
        if (fortuneDeck.isEmpty()) {
            fortuneDeck.addAll(discardDeck);
            discardDeck.clear();
        }
        int idx = (int) (Math.random() * fortuneDeck.size());
        return fortuneDeck.remove(idx);
    }

    public void discard(Card c) {
        if (c != null) discardDeck.add(c);
    }

    public void nextDay() {
        day++;
        startPlayer = (startPlayer + 1) % players.size();
        if (day == 2) unlockedColors.add("Yellow");
        if (day == 3) unlockedColors.add("Purple");
        if (day == 6) {
            for (Player p : players) {
                p.getBag().add(new WhiteToken(1));
            }
        }
    }

    public boolean isGameOver() { return day > MAX_DAYS; }

    public int getLeaderPoints() {
        int max = 0;
        for (Player p : players) {
            if (p.getVictoryPoints() > max) max = p.getVictoryPoints();
        }
        return max;
    }

    public int getRatTailSteps(Player p) {
        if (day == 1) return 0;
        int leaderPts = getLeaderPoints();
        int myPts = p.getVictoryPoints();
        if (myPts >= leaderPts) return 0;

        int tails = 0;
        for (int pos = myPts + 1; pos <= leaderPts; pos++) {
            if (ratTailSpaces.contains(pos % 50)) {
                tails++;
            }
        }
        return tails;
    }

    public PotSpace getSpace(int index) {
        if (index < 0 || index >= potSpaces.size()) return null;
        return potSpaces.get(index);
    }

    public int getPrice(String color, int value) {
        int[] prices = shopPrices.get(color);
        if (prices == null) return 999;
        if (value == 1) return prices[0];
        if (value == 2 && prices.length > 1) return prices[1];
        if (value == 4 && prices.length > 2) return prices[2];
        return 999;
    }

    public boolean inStock(String color, int value) {
        if (!unlockedColors.contains(color)) return false;
        String key = color + value;
        return chipStock.getOrDefault(key, 0) > 0;
    }

    public Token buyTokenFromStock(String color, int value) {
        String key = color + value;
        int left = chipStock.getOrDefault(key, 0);
        if (left <= 0) return null;
        chipStock.put(key, left - 1);

        switch (color) {
            case "Orange": return new OrangeToken();
            case "Blue":   return new BlueToken(value);
            case "Red":    return new RedToken(value);
            case "Yellow": return new YellowToken(value);
            case "Green":  return new GreenToken(value);
            case "Purple": return new PurpleToken();
            case "Black":  return new BlackToken();
            default:       return null;
        }
    }

    /** True if a chip of this color/value is for sale (its book is out) and still in the supply. */
    public boolean canTake(String color, int value) {
        return inStock(color, value);
    }

    /** Gives a player a free chip from the supply (Fortune Teller rewards). Returns false if none is available. */
    public boolean giveChip(Player p, String color, int value) {
        if (!canTake(color, value)) return false;
        Token t = buyTokenFromStock(color, value);
        if (t == null) return false;
        p.getBag().add(t);
        return true;
    }

    /** Puts a traded-in chip back into the supply. */
    public void returnToStock(Token t) {
        String key = t.getColor() + t.getValue();
        if (chipStock.containsKey(key)) chipStock.put(key, chipStock.get(key) + 1);
    }

    /** Players in turn order beginning with this round's start player. */
    public ArrayList<Player> playersFromStart() {
        ArrayList<Player> order = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            order.add(players.get((startPlayer + i) % players.size()));
        }
        return order;
    }

    public boolean isLastDay() { return day == MAX_DAYS; }

    public Player getLeftNeighbor(Player p) {
        int idx = players.indexOf(p);
        return players.get((idx - 1 + players.size()) % players.size());
    }

    public Player getRightNeighbor(Player p) {
        int idx = players.indexOf(p);
        return players.get((idx + 1) % players.size());
    }

    public ArrayList<Player> getPlayers() { return players; }
    public ArrayList<PotSpace> getPotSpaces() { return potSpaces; }
    public HashSet<String> getUnlockedColors() { return unlockedColors; }
    public int getDay() { return day; }
    public int getStartPlayer() { return startPlayer; }
}
