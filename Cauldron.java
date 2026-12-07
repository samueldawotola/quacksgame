import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;

public class Cauldron {
    private ArrayList<Token> pot;
    private int dropletStart;
    private int ratSteps;
    private boolean flaskFull;
    private int cardThreshold; // white threshold set by this round's Fortune card (7 normally)
    public static final int LAST_SPACE = 53;
    private BufferedImage dropletImg;
    private BufferedImage ratImg;

    public void setPieceImages(BufferedImage droplet, BufferedImage rat) {
        this.dropletImg = droplet;
        this.ratImg = rat;
    }

    public Cauldron() {
        pot = new ArrayList<>();
        dropletStart = 0;
        ratSteps = 0;
        flaskFull = true;
        cardThreshold = 7;
    }

    public void placeToken(Token t) {
        int distance = t.getValue() + t.getMoveBonus(this);
        int target = Math.min(LAST_SPACE, lastSpace() + distance);
        t.setSpace(target);
        pot.add(t);
    }

    private int lastSpace() {
        if (pot.isEmpty()) {
            return dropletStart + ratSteps;
        }
        return pot.get(pot.size() - 1).getSpace();
    }

    public int getScoringSpace() {
        int last = lastSpace();
        if (last >= LAST_SPACE) return LAST_SPACE;
        return last + 1;
    }

    public int getExplodeLimit() {
        int maxTokenBonus = 0;
        Iterator<Token> it = pot.iterator();
        while (it.hasNext()) {
            int bonus = it.next().getLimitBonus(this);
            if (bonus > maxTokenBonus) {
                maxTokenBonus = bonus;
            }
        }
        return Math.max(cardThreshold, 7 + maxTokenBonus);
    }

    public int getWhiteTotal() {
        int total = 0;
        Iterator<Token> it = pot.iterator();
        while (it.hasNext()) {
            Token t = it.next();
            if (t.isWhite()) {
                total += t.getValue();
            }
        }
        return total;
    }

    public boolean isExploded() {
        return getWhiteTotal() > getExplodeLimit();
    }

    public Token useFlask() {
        if (flaskFull && !isExploded() && !pot.isEmpty()) {
            Token last = pot.get(pot.size() - 1);
            if (last.isWhite()) {
                pot.remove(pot.size() - 1);
                flaskFull = false;
                return last;
            }
        }
        return null;
    }

    public void moveLastToken(int steps) {
        if (!pot.isEmpty() && steps > 0) {
            Token last = pot.get(pot.size() - 1);
            last.setSpace(Math.min(LAST_SPACE, last.getSpace() + steps));
        }
    }

    public void setRatSteps(int n) { this.ratSteps = n; }
    public void setCardThreshold(int n) { this.cardThreshold = n; }
    public int getRatSteps() { return ratSteps; }
    public void fillFlask() { this.flaskFull = true; }
    public boolean isFlaskFull() { return flaskFull; }

    public void moveDroplet(int n) {
        this.dropletStart = Math.min(LAST_SPACE - 1, this.dropletStart + n);
    }

    public int countColor(String color) {
        int count = 0;
        for (Token t : pot) {
            if (t.getColor().equalsIgnoreCase(color)) count++;
        }
        return count;
    }

    public ArrayList<Token> tokensOf(String color) {
        ArrayList<Token> result = new ArrayList<>();
        for (Token t : pot) {
            if (t.getColor().equalsIgnoreCase(color)) result.add(t);
        }
        return result;
    }

    public HashSet<String> getUniqueColors() {
        HashSet<String> colors = new HashSet<>();
        for (Token t : pot) {
            colors.add(t.getColor());
        }
        return colors;
    }

    public void emptyInto(Bag b) {
        Iterator<Token> it = pot.iterator();
        while (it.hasNext()) {
            Token t = it.next();
            b.add(t);
            it.remove();
        }
    }

    /** Takes a specific chip back out of the pot (Well Stirred). */
    public void removeToken(Token t) { pot.remove(t); }

    public Token getLastToken() {
        return pot.isEmpty() ? null : pot.get(pot.size() - 1);
    }

    public ArrayList<Token> getPot() { return pot; }
    public int getDropletStart() { return dropletStart; }

    /**
     * Draws the droplet, rat stone, and placed chips. coords holds the center of every pot space
     * (0..53) for this player's cauldron, in screen layout coordinates.
     */
    public void draw(Graphics g, int[][] coords) {
        int last = coords.length - 1;
        int[] d = coords[Math.min(dropletStart, last)];
        if (dropletImg != null) {
            g.drawImage(dropletImg, d[0] - 14, d[1] - 14, 28, 28, null);
        } else {
            g.setColor(new Color(70, 175, 240));
            g.fillOval(d[0] - 11, d[1] - 11, 22, 22);
            g.setColor(Color.WHITE);
            g.drawOval(d[0] - 11, d[1] - 11, 22, 22);
        }

        if (ratSteps > 0) {
            int[] r = coords[Math.min(last, dropletStart + ratSteps)];
            if (ratImg != null) {
                g.drawImage(ratImg, r[0] - 14, r[1] - 14, 28, 28, null);
            } else {
                g.setColor(new Color(140, 115, 95));
                g.fillRoundRect(r[0] - 11, r[1] - 9, 22, 18, 8, 8);
                g.setColor(Color.BLACK);
                g.drawRoundRect(r[0] - 11, r[1] - 9, 22, 18, 8, 8);
            }
        }

        for (Token t : pot) {
            int[] c = coords[Math.min(t.getSpace(), last)];
            t.draw(g, c[0] - Token.SIZE / 2, c[1] - Token.SIZE / 2);
        }
    }
}
