import java.util.ArrayList;

public class EndOfRound {
    private Board board;
    private ArrayList<Player> pendingShopPlayers;
    private ArrayList<Token> pendingBoughtTokens;

    public EndOfRound(Board board) {
        this.board = board;
        this.pendingShopPlayers = new ArrayList<>();
        this.pendingBoughtTokens = new ArrayList<>();
    }

    public void runEndOfRound(Round r) {
        ArrayList<Player> players = board.getPlayers();
        int start = board.getStartPlayer();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get((start + i) % players.size());
            chipActions(p);
            rubyMethod(p, r.getFortune());
            if (!r.wasExploded(p)) {
                scorePot(p, true);
            }
        }
    }

    public ArrayList<Player> getDiceRollWinners(Round r) {
        ArrayList<Player> winners = new ArrayList<>();
        int maxSpace = -1;
        for (Player p : board.getPlayers()) {
            if (!r.wasExploded(p)) {
                int sp = p.getCauldron().getScoringSpace();
                if (sp > maxSpace) maxSpace = sp;
            }
        }
        if (maxSpace < 0) return winners;

        for (Player p : board.getPlayers()) {
            if (!r.wasExploded(p) && p.getCauldron().getScoringSpace() == maxSpace) {
                winners.add(p);
            }
        }
        return winners;
    }

    /** Rolls the bonus die (twice under "The Pot Is Full") and returns every face rolled. */
    public int[] rollBonusDieForPlayer(Player p, Round r) {
        int rolls = (!r.getFortune().isImmediate() && r.getFortune().rollsTwice()) ? 2 : 1;
        int[] faces = new int[rolls];
        for (int k = 0; k < rolls; k++) {
            faces[k] = (int) (Math.random() * 6);
            Card.applyBonusDieFace(p, faces[k]);
        }
        return faces;
    }

    public void chipActions(Player p) {
        Cauldron c = p.getCauldron();
        for (String color : c.getUniqueColors()) {
            ArrayList<Token> tokens = c.tokensOf(color);
            if (!tokens.isEmpty()) {
                tokens.get(0).endAction(p, board);
            }
        }
    }

    /** Everyone whose scoring space shows a ruby gets 1, exploded or not (plus blue-card bonuses). */
    public void rubyMethod(Player p, Card fortune) {
        int spIdx = p.getCauldron().getScoringSpace();
        PotSpace ps = board.getSpace(spIdx);
        if (ps != null && ps.hasRuby()) {
            p.addRubies(1);
            if (!fortune.isImmediate()) {
                p.addRubies(fortune.getRubySpaceExtraRubies());      // It's Shining Extra Bright
                p.addVictoryPoints(fortune.getRubySpaceExtraPoints()); // Lucky Devil (even if exploded)
            }
        }
    }

    public void scorePot(Player p, boolean choosePoints) {
        int spIdx = p.getCauldron().getScoringSpace();
        p.setLastTurnSpace(spIdx);
        PotSpace ps = board.getSpace(spIdx);
        if (ps == null) return;

        if (spIdx == Cauldron.LAST_SPACE) {
            p.addVictoryPoints(15);
            p.addCoins(35);
            return;
        }

        Cauldron c = p.getCauldron();
        if (!c.isExploded()) {
            p.addVictoryPoints(ps.getVictoryPoints());
            p.addCoins(ps.getCoins());
        } else {
            if (choosePoints) p.addVictoryPoints(ps.getVictoryPoints());
            else p.addCoins(ps.getCoins());
        }
    }

    /**
     * Buys one chip for a player if its book is out, it's in stock, and they can afford it.
     * The chip goes into the bag once everyone has finished shopping.
     */
    public boolean buy(Player p, String color, int value) {
        if (!board.inStock(color, value)) return false;
        if (!p.spendCoins(board.getPrice(color, value))) return false;
        Token bought = board.buyTokenFromStock(color, value);
        pendingShopPlayers.add(p);
        pendingBoughtTokens.add(bought);
        return true;
    }

    public void deliverPurchasedTokens() {
        for (int i = 0; i < pendingShopPlayers.size(); i++) {
            pendingShopPlayers.get(i).getBag().add(pendingBoughtTokens.get(i));
        }
        pendingShopPlayers.clear();
        pendingBoughtTokens.clear();
    }

    public void endOfTurn(Player p, Card fortune) {
        Cauldron c = p.getCauldron();
        if (!fortune.isImmediate() && fortune.refillsFlasks()) {
            c.fillFlask();
        }
        if (!fortune.isImmediate() && fortune.exactSevenDroplet() && c.getWhiteTotal() == 7) {
            c.moveDroplet(1);
        }
        c.setRatSteps(0);
        c.emptyInto(p.getBag());
        // After the last day, every 5 coins and every 2 rubies become 1 victory point
        if (board.isLastDay()) p.buyFinalPoints();
        p.loseUnspentCoins();
    }
}
