import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;

public class Cauldron {
    private ArrayList<Token> pot;
    private int dropletStart;
    private int ratSteps;
    private boolean flaskFull;
    private int cardLimitBonus;
    public static final int LAST_SPACE = 53;

    public Cauldron() {
        pot = new ArrayList<>();
        dropletStart = 0;
        ratSteps = 0;
        flaskFull = true;
        cardLimitBonus = 0;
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
        return 7 + cardLimitBonus + maxTokenBonus;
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
    public void setCardLimitBonus(int n) { this.cardLimitBonus = n; }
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

    public Token getLastToken() {
        return pot.isEmpty() ? null : pot.get(pot.size() - 1);
    }

    public ArrayList<Token> getPot() { return pot; }
    public int getDropletStart() { return dropletStart; }

    public void draw(Graphics g, Board b, int offsetX, int offsetY, double scale) {
        // Draw droplet
        PotSpace dropSpace = b.getSpace(dropletStart);
        if (dropSpace != null) {
            int dx = offsetX + (int) (dropSpace.getX() * scale);
            int dy = offsetY + (int) (dropSpace.getY() * scale);
            g.setColor(new Color(70, 175, 240));
            g.fillOval(dx + 4, dy + 4, 22, 22);
            g.setColor(Color.WHITE);
            g.drawOval(dx + 4, dy + 4, 22, 22);
        }

        // Draw rat stone if active
        if (ratSteps > 0) {
            int rIdx = Math.min(LAST_SPACE, dropletStart + ratSteps);
            PotSpace ratSpace = b.getSpace(rIdx);
            if (ratSpace != null) {
                int rx = offsetX + (int) (ratSpace.getX() * scale);
                int ry = offsetY + (int) (ratSpace.getY() * scale);
                g.setColor(new Color(140, 115, 95));
                g.fillRoundRect(rx + 4, ry + 6, 22, 18, 8, 8);
                g.setColor(Color.BLACK);
                g.drawRoundRect(rx + 4, ry + 6, 22, 18, 8, 8);
            }
        }

        // Draw placed tokens
        for (Token t : pot) {
            PotSpace ps = b.getSpace(t.getSpace());
            if (ps != null) {
                int tx = offsetX + (int) (ps.getX() * scale);
                int ty = offsetY + (int) (ps.getY() * scale);
                t.draw(g, tx, ty);
            }
        }
    }
}
