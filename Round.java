import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * The Potions Phase of one day.
 *
 * Days 1-8: everyone draws at the same time, as fast or slow as they like (no turns).
 * Day 9:    the start player calls "Stir!" and everyone reveals together. Each player
 *           locks in Stir! (draw) or Stop! (reveal nothing, ending their round); once
 *           every brewing player has locked in, all the draws are revealed at once.
 *
 * Fortune Teller decisions are queued as Choices and answered one at a time, in order
 * from the start player. Nobody can draw while a choice is waiting.
 */
public class Round {
    private Board board;
    private Card fortune;
    private HashSet<Player> finished;
    private HashSet<Player> exploded;
    private ArrayDeque<Choice> choices;

    // Rats are placed once the Fortune card (and any choices it asks for) is done
    private boolean ratsPlaced;
    private HashMap<Player, Integer> passedRatTails;

    // Once-per-round card effects
    private HashSet<Player> usedSecondChance;
    private HashSet<Player> usedWellStirred;
    private boolean endOfPotionEffectsDone;

    // Day 9 lockstep reveal: true = Stir!, false = Stop!
    private HashMap<Player, Boolean> lockedIn;

    public Round(Board board) {
        this.board = board;
        this.finished = new HashSet<>();
        this.exploded = new HashSet<>();
        this.choices = new ArrayDeque<>();
        this.passedRatTails = new HashMap<>();
        this.usedSecondChance = new HashSet<>();
        this.usedWellStirred = new HashSet<>();
        this.lockedIn = new HashMap<>();
    }

    public void startRound() {
        finished.clear();
        exploded.clear();
        choices.clear();
        passedRatTails.clear();
        usedSecondChance.clear();
        usedWellStirred.clear();
        lockedIn.clear();
        ratsPlaced = false;
        endOfPotionEffectsDone = false;

        // 1. Fortune Teller card
        fortune = board.drawFortune();
        for (Player p : board.getPlayers()) {
            p.getCauldron().setCardThreshold(fortune.isImmediate() ? 7 : fortune.getWhiteThreshold());
            p.getCauldron().setRatSteps(0);
        }
        if (fortune.isImmediate()) {
            fortune.apply(board, this);
        }
        // 2. Rats (from day 2), once the card's choices are all made
        placeRatsIfReady();
    }

    /** Rat stone goes as many spaces past the droplet as there are rat tails between you and the leader. */
    private void placeRatsIfReady() {
        if (ratsPlaced || !choices.isEmpty()) return;
        ratsPlaced = true;
        for (Player p : board.getPlayers()) {
            int tails = board.getRatTailSteps(p);
            if (fortune.isImmediate() && fortune.doublesRatTails()) tails *= 2;
            tails = Math.max(0, tails - passedRatTails.getOrDefault(p, 0));
            p.getCauldron().setRatSteps(tails);
        }
    }

    /** "A Good Start": a player gives up some rat tails for rubies. */
    public void passRatTails(Player p, int n) {
        passedRatTails.put(p, n);
    }

    // ------------------------------------------------------------------ drawing

    /** Player clicked Stir!. Draws now, or on day 9 locks in a draw for the shared reveal. */
    public void stir(Player p) {
        if (!canAct(p)) return;
        if (isLockstep()) {
            lockedIn.put(p, true);
            revealIfAllLockedIn();
        } else {
            drawChip(p);
        }
    }

    /** Player clicked Stop!. On day 9 this is "revealing nothing", which still waits for the shared reveal. */
    public void stop(Player p) {
        if (!canAct(p)) return;
        if (isLockstep()) {
            lockedIn.put(p, false);
            revealIfAllLockedIn();
        } else {
            finished.add(p);
        }
    }

    public void useFlask(Player p) {
        if (finished.contains(p) || !choices.isEmpty()) return;
        if (isLockstep() && lockedIn.containsKey(p)) return; // already committed this reveal
        Token returned = p.getCauldron().useFlask(); // only a white chip, only if full, never after an explosion
        if (returned != null) {
            p.getBag().add(returned);
        }
    }

    private boolean canAct(Player p) {
        if (finished.contains(p) || !choices.isEmpty()) return false;
        return !(isLockstep() && lockedIn.containsKey(p));
    }

    private void revealIfAllLockedIn() {
        for (Player p : board.getPlayers()) {
            if (!finished.contains(p) && !lockedIn.containsKey(p)) return;
        }
        for (Player p : board.playersFromStart()) {
            Boolean draw = lockedIn.get(p);
            if (draw == null) continue;
            if (draw) drawChip(p);
            else finished.add(p);
        }
        lockedIn.clear();
    }

    private void drawChip(Player p) {
        Token t = p.drawToken();
        if (t == null) {
            finished.add(p);
            return;
        }
        placeDrawn(p, t);

        // Blue card: Well Stirred - the first white chip may go back into the bag
        if (!fortune.isImmediate() && fortune.isWellStirred() && t.isWhite() && !usedWellStirred.contains(p)) {
            usedWellStirred.add(p);
            addChoice(new Choice(p, "Well Stirred - you drew a white " + t.getValue() + "-chip",
                    new String[]{"Put it back into your bag", "Leave it in your pot"}, idx -> {
                if (idx == 0) {
                    p.getCauldron().removeToken(t);
                    p.getBag().add(t);
                    if (!p.getCauldron().isExploded()) {
                        exploded.remove(p);
                        finished.remove(p);
                    }
                }
            }));
        }

        // Blue card: A Second Chance - after the first 5 chips, keep going or start over (once)
        if (!fortune.isImmediate() && fortune.isSecondChance()
                && p.getCauldron().getPot().size() == 5 && !usedSecondChance.contains(p)) {
            usedSecondChance.add(p);
            addChoice(new Choice(p, "A Second Chance - you have placed 5 chips",
                    new String[]{"Continue with this pot", "Begin the round all over again"}, idx -> {
                if (idx == 1) {
                    p.getCauldron().emptyInto(p.getBag());
                    exploded.remove(p);
                    finished.remove(p);
                }
            }));
        }
    }

    /** Places a drawn chip according to its value (plus any bonuses) and resolves explosion. */
    private void placeDrawn(Player p, Token t) {
        Cauldron c = p.getCauldron();
        c.placeToken(t);

        if (!fortune.isImmediate() && t.getColor().equalsIgnoreCase("Orange")) {
            c.moveLastToken(fortune.getOrangeMoveBonus());
        }

        t.onPlaced(p, board);

        if (c.isExploded()) {
            exploded.add(p);
            finished.add(p);
        } else if (p.getBag().isEmpty()) {
            finished.add(p);
        }
    }

    // ------------------------------------------------------------------ choices

    public void addChoice(Choice c) {
        choices.add(c);
    }

    public Choice getChoice() {
        return choices.peek();
    }

    public void resolveChoice(int index) {
        Choice c = choices.poll();
        if (c == null) return;
        c.pick(index);
        placeRatsIfReady();
    }

    // ------------------------------------------------------------------ end of the potions phase

    /**
     * Called once everyone has stopped or exploded. Queues the blue cards that act
     * after drawing ends (Strong Ingredient, Schadenfreude).
     */
    public void startEndOfPotionEffects() {
        if (endOfPotionEffectsDone) return;
        endOfPotionEffectsDone = true;
        if (fortune.isImmediate()) return;

        if (fortune.isStrongIngredient()) {
            for (Player p : board.playersFromStart()) {
                if (exploded.contains(p)) continue;
                ArrayList<Token> drawn = new ArrayList<>();
                for (int k = 0; k < 5; k++) {
                    Token t = p.drawToken();
                    if (t != null) drawn.add(t);
                }
                if (drawn.isEmpty()) continue;
                String[] opts = new String[drawn.size() + 1];
                for (int i = 0; i < drawn.size(); i++) opts[i] = "Place " + drawn.get(i);
                opts[drawn.size()] = "Place none";
                addChoice(new Choice(p, "Strong Ingredient - choose 1 chip to place", opts, idx -> {
                    if (idx < drawn.size()) {
                        Token chosen = drawn.remove(idx);
                        placeDrawn(p, chosen);
                        finished.add(p);
                    }
                    p.getBag().addAll(drawn);
                }));
            }
        }

        if (fortune.isSchadenfreude()) {
            for (Player p : board.playersFromStart()) {
                if (!exploded.contains(p)) continue;
                Player left = board.getLeftNeighbor(p);
                ArrayList<String> colors = new ArrayList<>();
                ArrayList<String> opts = new ArrayList<>();
                for (String col : new String[]{"Blue", "Red", "Green", "Yellow"}) {
                    if (board.canTake(col, 2)) {
                        colors.add(col);
                        opts.add("Take a " + col + " 2-chip");
                    }
                }
                if (colors.isEmpty()) continue;
                addChoice(new Choice(left, "Schadenfreude - " + p.getName() + " exploded",
                        opts.toArray(new String[0]), idx -> board.giveChip(left, colors.get(idx), 2)));
            }
        }
    }

    public boolean allFinished() { return finished.size() == board.getPlayers().size(); }

    /** The potions phase is over once everyone has finished and every end-of-phase choice is answered. */
    public boolean isRoundOver() { return allFinished() && endOfPotionEffectsDone && choices.isEmpty(); }

    public boolean isLockstep() { return board.isLastDay(); }
    public boolean isLockedIn(Player p) { return lockedIn.containsKey(p); }
    public boolean isFinished(Player p) { return finished.contains(p); }
    public boolean wasExploded(Player p) { return exploded.contains(p); }
    public Card getFortune() { return fortune; }
}
