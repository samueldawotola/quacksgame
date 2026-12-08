import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import javax.imageio.ImageIO;
//import javax.smartcardio.Card; <-- why???
import javax.swing.JPanel;
/**
* Main game panel and state controller for The Quacks of Quedlinburg.
* Handles screen transitions, rendering all graphics/images, enlarging clickable items,
* and routing mouse clicks to Round and EndOfRound.
*/
public class Game extends JPanel implements MouseListener {
   // Core game logic controllers
   private Board board;
   private Round round;
   private EndOfRound endOfRound;
   // Screen state constants used to decide what to draw and how clicks behave
   private String menuState;
   private int state;
   public static final int STATE_MENU = 0;
   public static final int STATE_DRAW = 1;          // Potions / Brewing Phase
   public static final int STATE_END_OF_ROUND = 2;  // Scoring, Shop, & Ruby actions
   public static final int STATE_GAME_OVER = 3;     // Final standings after Day 9
   public static final int STATE_RULES = 4;         // Multi-page rulebook viewer <-- Not needed?
   public static final int STATE_DICE_ROLL = 5;     // Bonus die roll for non-exploded leaders
   // Every screen except the menu is laid out on a fixed 1280x720 canvas and scaled to fit the window,
   // so the hitboxes below always line up with the artwork no matter how big the window is.
   private static final int VW = 1280;
   private static final int VH = 720;
   // Stores (x, y) pixel coordinates for spaces 0..50 on the central scoring track
   // Center of scoring-track spaces 0..50 on DiceRoll.png, in its 1280x720 layout (0 = start, just left of space 1)
   private static final int[][] TRACK = {
       {279, 665}, {301, 673}, {305, 628}, {335, 595}, {318, 556}, {341, 524}, {321, 493}, {352, 458}, {329, 435}, {352, 401},
       {334, 374}, {358, 343}, {343, 315}, {388, 315}, {429, 316}, {471, 315}, {513, 316}, {553, 316}, {594, 316}, {634, 316},
       {676, 315}, {718, 316}, {757, 316}, {798, 316}, {841, 316}, {884, 315}, {926, 315}, {910, 348}, {934, 376}, {910, 403},
       {938, 432}, {916, 467}, {951, 491}, {928, 526}, {954, 559}, {934, 594}, {965, 628}, {966, 673}, {919, 673}, {871, 673},
       {823, 673}, {776, 673}, {729, 673}, {682, 673}, {633, 673}, {583, 673}, {537, 673}, {491, 673}, {444, 673}, {394, 673},
       {348, 673}
   };
   // The scoring board's area on DiceRoll.png (x, y, w, h), and where that crop is drawn on the brewing screen
   private static final int[] BOARD_SRC = {265, 288, 743, 420};
   private static final int[] BOARD_DST = {400, 318, 480, 271};
   // Center of every pot space (0..53) for each player's cauldron, in 1280x720 layout coordinates.
   // Blue was measured by clicking the artwork; the other three are the same spiral fitted to their pots.
   private static final int[][][] POT_COORDS = {
       { // Green
           {199, 120}, {231, 129}, {257, 111}, {239, 90}, {208, 86}, {173, 95}, {153, 115}, {160, 139}, {185, 154},
           {220, 157}, {256, 150}, {284, 136}, {298, 112}, {292, 87}, {271, 67}, {238, 59}, {205, 58}, {171, 62},
           {142, 76}, {122, 99}, {115, 122}, {121, 146}, {139, 165}, {171, 181}, {205, 186}, {245, 183}, {279, 174},
           {307, 160}, {326, 135}, {337, 109}, {331, 83}, {317, 62}, {291, 44}, {258, 33}, {228, 30}, {189, 32},
           {159, 38}, {131, 52}, {99, 66}, {85, 88}, {75, 112}, {74, 140}, {86, 163}, {104, 187}, {133, 199},
           {166, 210}, {203, 217}, {241, 215}, {277, 209}, {310, 193}, {340, 171}, {358, 150}, {366, 122}, {360, 81}
       },
       { // Blue
           {1079, 115}, {1112, 124}, {1138, 106}, {1120, 85}, {1088, 81}, {1052, 90}, {1032, 110}, {1040, 134}, {1064, 149},
           {1101, 152}, {1137, 145}, {1165, 131}, {1180, 107}, {1174, 82}, {1152, 62}, {1118, 54}, {1085, 53}, {1051, 57},
           {1021, 71}, {1001, 94}, {994, 117}, {999, 141}, {1018, 160}, {1051, 176}, {1085, 181}, {1126, 178}, {1160, 169},
           {1189, 155}, {1209, 130}, {1220, 104}, {1214, 78}, {1200, 57}, {1173, 39}, {1139, 28}, {1109, 25}, {1069, 27},
           {1038, 33}, {1010, 47}, {977, 61}, {963, 83}, {952, 107}, {952, 135}, {964, 158}, {982, 182}, {1011, 194},
           {1045, 205}, {1083, 212}, {1122, 210}, {1159, 204}, {1192, 188}, {1222, 166}, {1241, 145}, {1249, 117}, {1243, 76}
       },
       { // Yellow
           {203, 512}, {236, 522}, {262, 502}, {244, 479}, {212, 475}, {176, 485}, {156, 506}, {164, 532}, {188, 549},
           {225, 552}, {261, 544}, {289, 530}, {304, 504}, {298, 477}, {276, 455}, {242, 446}, {209, 445}, {175, 450},
           {145, 465}, {125, 489}, {118, 514}, {123, 541}, {142, 561}, {175, 578}, {209, 583}, {250, 580}, {284, 571},
           {313, 556}, {333, 528}, {344, 500}, {338, 472}, {324, 450}, {297, 430}, {263, 418}, {233, 414}, {193, 417},
           {162, 424}, {134, 438}, {101, 454}, {87, 478}, {76, 504}, {76, 534}, {88, 558}, {106, 584}, {135, 598},
           {169, 610}, {207, 617}, {246, 615}, {283, 608}, {316, 591}, {346, 567}, {365, 544}, {373, 515}, {367, 470}
       },
       { // Red
           {1056, 512}, {1091, 522}, {1118, 502}, {1099, 479}, {1065, 474}, {1028, 485}, {1007, 506}, {1015, 533}, {1041, 550},
           {1079, 552}, {1117, 545}, {1147, 530}, {1162, 503}, {1156, 476}, {1133, 454}, {1097, 444}, {1063, 444}, {1026, 449},
           {995, 464}, {974, 489}, {966, 514}, {972, 541}, {992, 562}, {1026, 579}, {1062, 585}, {1105, 581}, {1141, 572},
           {1172, 557}, {1192, 528}, {1204, 500}, {1197, 471}, {1183, 449}, {1155, 429}, {1119, 416}, {1087, 413}, {1045, 415},
           {1013, 422}, {983, 437}, {949, 453}, {934, 477}, {923, 503}, {922, 534}, {935, 559}, {954, 586}, {985, 599},
           {1020, 611}, {1060, 619}, {1101, 616}, {1140, 610}, {1174, 592}, {1207, 569}, {1226, 545}, {1235, 515}, {1229, 469}
       }
   };
   // Fixed UI click rectangles (stored as constants so drawing and click detection never drift)
   private static final Rectangle PLAY_RECT = new Rectangle(320, 440, 140, 120);
   private static final Rectangle RULES_RECT = new Rectangle(75, 105, 225, 80);
   private static final Rectangle RULES_HOME_RECT = new Rectangle(95, 115, 70, 70);
   private static final Rectangle RULES_NEXT_RECT = new Rectangle(1110, 625, 70, 70);
   private static final Rectangle NEXT_DAY_RECT = new Rectangle(1060, 650, 180, 45);
   private static final Rectangle PLAY_AGAIN_RECT = new Rectangle(540, 620, 200, 50);
   BufferedImage menu, rules12, rules34, rules56, rules78, rules910, rules1112;
   // Hitboxes matching the printed "Stir!" labels on DrawingPotsDefault.png
   // Index order: 0 = Green (top-left), 1 = Blue (top-right), 2 = Yellow (bottom-left), 3 = Red (bottom-right)
   private static final Rectangle[] STIR_RECTS = {
       new Rectangle(430, 10, 145, 50),
       new Rectangle(720, 10, 145, 50),
       new Rectangle(445, 610, 145, 48),
       new Rectangle(675, 610, 145, 48)
   };
   // Hitboxes matching the printed "Stop!" labels on DrawingPotsDefault.png
   private static final Rectangle[] STOP_RECTS = {
       new Rectangle(430, 60, 145, 50),
       new Rectangle(720, 60, 145, 50),
       new Rectangle(445, 658, 145, 48),
       new Rectangle(675, 658, 145, 48)
   };
   // Areas covered by the "Exploded!" banner when a player exceeds their white token limit
   private static final Rectangle[] EXPLODED_RECTS = {
       new Rectangle(430, 10, 145, 100),
       new Rectangle(720, 10, 145, 100),
       new Rectangle(445, 610, 145, 96),
       new Rectangle(675, 610, 145, 96)
   };
   // Pedestal locations at the bottom-right of each cauldron where clickable flask images sit
   private static final Rectangle[] FLASK_RECTS = {
       new Rectangle(349, 214, 46, 68),
       new Rectangle(1207, 212, 46, 68),
       new Rectangle(329, 628, 46, 68),
       new Rectangle(1215, 626, 46, 68)
   };
   // Centre of each cauldron's spiral on DrawingPotsDefault.png (pot spaces are measured from here)
   // Colored corner tap zones on DiceRoll.png for players tied for the highest scoring space
   private static final Rectangle[] DICE_CORNER_RECTS = {
       new Rectangle(45, 25, 290, 260),
       new Rectangle(945, 25, 290, 260),
       new Rectangle(45, 435, 290, 260),
       new Rectangle(945, 435, 290, 260)
   };
   // Small wooden bowl beside each cauldron where the rat stone rests when it isn't in use
   private static final Rectangle[] RAT_BOWL_RECTS = {
       new Rectangle(278, 265, 30, 30),
       new Rectangle(1142, 262, 30, 30),
       new Rectangle(265, 672, 30, 30),
       new Rectangle(1148, 672, 30, 30)
   };
   // Generic zoom/enlarge tracking: maps on-screen hitboxes to any Enlargeable object (Token, Card, PotSpace, Booklet)
   private static final double ENLARGE_SCALE = 3.2;
   private HashMap<Rectangle, Enlargeable> zones;
   private Enlargeable enlargedItem; // Currently zoomed item (null when nothing is enlarged)
   private int enlargedX;
   private int enlargedY;
   // Preloaded PNG assets
   private BufferedImage menuImg;
   private BufferedImage potsDefaultImg;
   private BufferedImage diceRollImg;
   private BufferedImage boardCenterImg;
   private BufferedImage allCardsBigImg;
   private BufferedImage enlargingBackImg;
   private BufferedImage[] flaskImgs;
   private BufferedImage flaskEmptyImg;
   private BufferedImage[] dropletImgs;
   private BufferedImage[] ratImgs;
   private BufferedImage[] rulesImgs;
   private ArrayList<IngredientBook> ingredientBooks;
   private int rulePageIndex = 0;
   // State variables for the post-brewing Dice Roll and End-of-Round phases
   private HashSet<Player> pendingDiceRollers = new HashSet<>();
   private String lastDiceMessage = "";
   private int eorPlayerIdx = 0;
   private boolean awaitingExplodeChoice = false;
   private String selectedShopColor = null;
   /**
    * Lightweight wrapper so the 7 ingredient recipe books in the center of the table
    * can implement Enlargeable and be zoomed in on just like Tokens and Fortune Cards.
    */
   private static class IngredientBook implements Enlargeable {
       private BufferedImage crop;
       private String title;
       private String rulesText;
       private Color theme;
       private int w;
       private int h;
       public IngredientBook(BufferedImage crop, String title, String rulesText, Color theme, int w, int h) {
           this.crop = crop;
           this.title = title;
           this.rulesText = rulesText;
           this.theme = theme;
           this.w = w;
           this.h = h;
       }
       @Override
       public void draw(Graphics g, int x, int y) {
           if (crop != null) {
               g.drawImage(crop, x, y, w, h, null);
           } else {
               // Vector fallback if AllCardsBig.png isn't found
               g.setColor(new Color(235, 215, 175));
               g.fillRoundRect(x, y, w, h, 6, 6);
               g.setColor(theme);
               g.drawRoundRect(x, y, w, h, 6, 6);
               g.setFont(new Font("Serif", Font.BOLD, 9));
               g.drawString(title, x + 4, y + 12);
               g.setFont(new Font("SansSerif", Font.PLAIN, 7));
               g.drawString(rulesText, x + 4, y + 24);
           }
       }
       @Override public int getWidth() { return w; }
       @Override public int getHeight() { return h; }
   }
   /**
    * Enlargeable view of everything currently in a player's bag (click the player's status bar).
    */
   private static class BagView implements Enlargeable {
       private static final int W = 120;
       private static final int H = 80;
       private Player player;
       private Color theme;
       public BagView(Player player, Color theme) {
           this.player = player;
           this.theme = theme;
       }
       @Override
       public void draw(Graphics g, int x, int y) {
           ArrayList<Token> chips = player.getBag().getTokens();
           // Sort so the contents read clearly: by color, then value
           chips.sort((a, b) -> a.getColor().equals(b.getColor())
                   ? Integer.compare(a.getValue(), b.getValue()) : a.getColor().compareTo(b.getColor()));
           g.setColor(new Color(40, 30, 25));
           g.fillRoundRect(x, y, W, H, 8, 8);
           g.setColor(theme);
           g.drawRoundRect(x, y, W, H, 8, 8);
           g.setFont(new Font("SansSerif", Font.BOLD, 7));
           g.drawString(player.getName() + "'s bag (" + chips.size() + " chips)", x + 5, y + 10);
           int size = 11;
           for (int i = 0; i < chips.size(); i++) {
               Token t = chips.get(i);
               int cx = x + 5 + (i % 9) * (size + 1);
               int cy = y + 15 + (i / 9) * (size + 1);
               g.setColor(t.getAwtColor());
               g.fillOval(cx, cy, size, size);
               g.setColor(Color.BLACK);
               g.drawOval(cx, cy, size, size);
               g.setColor(t.isWhite() || t.getColor().equals("Yellow") || t.getColor().equals("Orange") ? Color.BLACK : Color.WHITE);
               g.setFont(new Font("SansSerif", Font.BOLD, 6));
               g.drawString(String.valueOf(t.getValue()), cx + 4, cy + 8);
           }
       }
       @Override public int getWidth() { return W; }
       @Override public int getHeight() { return H; }
   }
   /**
    * Sets up the 1280x720 window, attaches mouse input, loads PNGs, and maps scoring track coordinates.
    */
   public Game() {
       menuState = "menu";
       state = 0;
       try {
           menu = ImageIO.read(Game.class.getResource("/image/Menu.png"));
           rules12 = ImageIO.read(Game.class.getResource("/image/Rules1-2.png"));
           rules34 = ImageIO.read(Game.class.getResource("/image/Rules3-4.png"));
           rules56 = ImageIO.read(Game.class.getResource("/image/Rules5-6.png"));
           rules78 = ImageIO.read(Game.class.getResource("/image/Rules7-8.png"));
           rules910 = ImageIO.read(Game.class.getResource("/image/Rules9-10.png"));
           rules1112 = ImageIO.read(Game.class.getResource("/image/Rules11-12.png"));
       }
       catch(Exception e) {
           System.out.println("Could not load menu/rules images: " + e);
       }
       setPreferredSize(new Dimension(1600, 900)); // 16:9; everything is scaled from a 1280x720 layout
       addMouseListener(this);
       zones = new HashMap<>();
       state = STATE_MENU;
       loadAssets();
   }
   /**
    * Safely reads an image from the project root folder, returning null instead of crashing if missing.
    */
   private BufferedImage loadImg(String name) {
	    try {
	        java.net.URL url = Game.class.getResource("/image/" + name);
	        if (url != null) {
	            return ImageIO.read(url);
	        } else {
	            System.out.println("Missing image: /image/" + name);
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	    return null;
	}


   /**
    * Loads all background screens, flask sprites, rulebook pages, and crops sub-images for the board and booklets.
    */
   private void loadAssets() {
	   Card.preloadImages(); 
       menuImg = loadImg("Menu.png");
       potsDefaultImg = loadImg("DrawingPotsDefault.png");
       diceRollImg = loadImg("DiceRoll.png");
       allCardsBigImg = loadImg("AllCardsBig.png");
       enlargingBackImg = loadImg("EnlargingBack.png");
       // Extract the central scoring track board graphic from DiceRoll.png
       if (diceRollImg != null) {
           double fx = diceRollImg.getWidth() / (double) VW, fy = diceRollImg.getHeight() / (double) VH;
           int bx = (int) (BOARD_SRC[0] * fx);
           int by = (int) (BOARD_SRC[1] * fy);
           int bw = Math.min((int) (BOARD_SRC[2] * fx), diceRollImg.getWidth() - bx);
           int bh = Math.min((int) (BOARD_SRC[3] * fy), diceRollImg.getHeight() - by);
           boardCenterImg = diceRollImg.getSubimage(bx, by, bw, bh);
       }
       // Load player flask sprites in player order: 0=Green, 1=Blue, 2=Yellow, 3=Red
       flaskImgs = new BufferedImage[] {
           loadImg("flaskGREEN.png"),
           loadImg("flaskBLUE.png"),
           loadImg("flaskYELLOW.png"),
           loadImg("flaskRED.png")
       };
       flaskEmptyImg = loadImg("flaskEMPTY.png");
       dropletImgs = new BufferedImage[] {
           loadImg("dropletGREEN.png"), loadImg("dropletBLUE.png"), loadImg("dropletYELLOW.png"), loadImg("dropletRED.png")
       };
       ratImgs = new BufferedImage[] {
           loadImg("ratTailGREEN.png"), loadImg("ratTailBLUE.png"), loadImg("ratTailYELLOW.png"), loadImg("ratTailRED.png")
       };
       // Load all 6 two-page spreads of the rulebook
       rulesImgs = new BufferedImage[] {
           loadImg("Rules1-2.png"),
           loadImg("Rules3-4.png"),
           loadImg("Rules5-6.png"),
           loadImg("Rules7-8.png"),
           loadImg("Rules9-10.png"),
           loadImg("Rules11-12.png")
       };
       buildIngredientBooks();
   }
   /**
    * Crops the 7 open ingredient recipe books out of AllCardsBig.png so each can be displayed and clicked individually.
    */
   private void buildIngredientBooks() {
       ingredientBooks = new ArrayList<>();
       String[] titles = {"Pumpkin (3)", "Hawkmoth (10)", "Toadstool (5/9/15)", "Spider (6/11/21)", "Crow Skull (4/8/14)", "Mandrake (8/12/18)", "Ghost (10)"};
       String[] rules = {"No bonus", "More than neighbors", "+prev white", "White=7: +green", "Ruby space: +1R", "Limit 8 / 9", "VP by space"};
       Color[] cols = {Color.ORANGE, Color.DARK_GRAY, Color.RED, new Color(40, 140, 60), Color.BLUE, new Color(180, 140, 20), new Color(130, 50, 160)};
       BufferedImage[] crops = new BufferedImage[7];
       if (allCardsBigImg != null) {
           int W = allCardsBigImg.getWidth();
           int H = allCardsBigImg.getHeight();
           // Top row (Orange, Black), Middle row (Red, Green, Blue), Bottom row (Yellow, Purple)
           crops[0] = allCardsBigImg.getSubimage((int)(W * 0.14), (int)(H * 0.02), (int)(W * 0.30), (int)(H * 0.30));
           crops[1] = allCardsBigImg.getSubimage((int)(W * 0.49), (int)(H * 0.02), (int)(W * 0.30), (int)(H * 0.30));
           crops[2] = allCardsBigImg.getSubimage((int)(W * 0.02), (int)(H * 0.35), (int)(W * 0.30), (int)(H * 0.30));
           crops[3] = allCardsBigImg.getSubimage((int)(W * 0.35), (int)(H * 0.35), (int)(W * 0.30), (int)(H * 0.30));
           crops[4] = allCardsBigImg.getSubimage((int)(W * 0.68), (int)(H * 0.35), (int)(W * 0.30), (int)(H * 0.30));
           crops[5] = allCardsBigImg.getSubimage((int)(W * 0.16), (int)(H * 0.68), (int)(W * 0.30), (int)(H * 0.30));
           crops[6] = allCardsBigImg.getSubimage((int)(W * 0.51), (int)(H * 0.68), (int)(W * 0.30), (int)(H * 0.30));
       }
       for (int i = 0; i < 7; i++) {
           ingredientBooks.add(new IngredientBook(crops[i], titles[i], rules[i], cols[i], 68, 46));
       }
   }
   /**
    * Precomputes the (x, y) pixel positions for spaces 0..50 around the border of the central scoring board image.
    */
   /**
    * Initializes 4 players, creates a fresh Board/Round/EndOfRound, and starts Day 1.
    */
   private void startNewGame() {
       ArrayList<Player> players = new ArrayList<>();
       players.add(new Player("Green Apothecary"));
       players.add(new Player("Blue Apothecary"));
       players.add(new Player("Yellow Apothecary"));
       players.add(new Player("Red Apothecary"));
       for (int i = 0; i < players.size(); i++) {
           players.get(i).getCauldron().setPieceImages(dropletImgs[i], ratImgs[i]);
       }
       board = new Board(players);
       round = new Round(board);
       endOfRound = new EndOfRound(board);
       state = STATE_DRAW;
       round.startRound();
   }
   /**
    * Main Swing render loop. Clears clickable zoom zones each frame, draws the active screen,
    * and draws any enlarged item on top of everything else.
    */
   @Override
   protected void paintComponent(Graphics g) {
       super.paintComponent(g);
       zones.clear();
       if (state == STATE_MENU) {
           drawMenu(g);
           return;
       }
       Graphics2D g2 = (Graphics2D) g.create();
       g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
       g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
       g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
       g2.scale(getWidth() / (double) VW, getHeight() / (double) VH);
       switch (state) {
           case STATE_DRAW:         drawPlayScreen(g2); break;
           case STATE_DICE_ROLL:    drawDiceRollScreen(g2); break;
           case STATE_END_OF_ROUND: drawEndOfRound(g2); break;
           case STATE_GAME_OVER:    drawGameOver(g2); break;
       }
       // Always render the enlarged item last so it sits above all UI elements
       if (enlargedItem != null) {
           enlarge(g2, enlargedItem, enlargedX, enlargedY, ENLARGE_SCALE);
       }
       g2.dispose();
   }
   /**
    * Draws the title screen (Menu.png) or fallback buttons if the image is missing.
    */
   private void drawMenu(Graphics g) {
      
       if(state != 0) //js checking that on menu screen
           return;
       if(menuState.equals("menu"))
           g.drawImage(menu, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules1-2"))
           g.drawImage(rules12, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules3-4"))
           g.drawImage(rules34, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules5-6"))
           g.drawImage(rules56, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules7-8"))
           g.drawImage(rules78, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules9-10"))
           g.drawImage(rules910, 0, 0, getWidth(), getHeight(), null);
       if(menuState.equals("rules11-12"))
           g.drawImage(rules1112, 0, 0, getWidth(), getHeight(), null);
   }

   /**
    * Draws the main Potions/Brewing screen: background cauldrons, central scoring board,
    * 7 recipe booklets, player tokens/flasks, current Fortune Teller card, and any active choice popup.
    */
   private void drawPlayScreen(Graphics g) {
       if (potsDefaultImg != null) {
           g.drawImage(potsDefaultImg, 0, 0, VW, VH, null);
       } else {
           g.setColor(new Color(110, 72, 48));
           g.fillRect(0, 0, VW, VH);
       }
       drawBoard(g);
       drawBooklets(g);
       drawPlayers(g);
       drawFortune(g);
       // If a Fortune Teller card needs a player's decision, draw the choice overlay
       if (round.getChoice() != null) {
           drawChoice(g, round.getChoice());
       }
   }
   /**
    * Draws the central scoring track image and places each player's colored scoring marker
    * (plus the 50-point seal if unlocked) directly onto the track spaces.
    */
   private void drawBoard(Graphics g) {
       if (boardCenterImg != null) {
           g.drawImage(boardCenterImg, BOARD_DST[0], BOARD_DST[1], BOARD_DST[2], BOARD_DST[3], null);
       }
       ArrayList<Player> players = board.getPlayers();
       Color[] pColors = {
           new Color(65, 175, 75),
           new Color(55, 130, 225),
           new Color(235, 195, 40),
           new Color(215, 55, 55)
       };
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           int pos = p.getTrackPosition();
           // Slight offset per player so markers sharing the same score don't completely cover each other
           int[] tp = toBrewingScreen(TRACK[pos][0], TRACK[pos][1]);
           int mx = tp[0] + (i % 2) * 8 - 11;
           int my = tp[1] + (i / 2) * 8 - 11;
           g.setColor(pColors[i]);
           g.fillOval(mx, my, 14, 14);
           g.setColor(Color.BLACK);
           g.drawOval(mx, my, 14, 14);
           // Show the "50" badge next to the marker once the player wraps past 50 VP
           if (p.hasFiftySeal()) {
               g.setColor(new Color(245, 200, 60));
               g.fillOval(mx + 11, my - 4, 13, 13);
               g.setColor(Color.BLACK);
               g.setFont(new Font("SansSerif", Font.BOLD, 8));
               g.drawString("50", mx + 12, my + 5);
           }
       }
   }
   /**
    * Draws the 7 ingredient recipe booklets in the top-center of the table and registers each as enlargeable.
    */
   private void drawBooklets(Graphics g) {
       int[][] positions = {
           {515, 130}, {595, 130},
           {475, 185}, {555, 185}, {635, 185},
           {515, 240}, {595, 240}
       };
       String[] bookColors = {"Orange", "Black", "Red", "Green", "Blue", "Yellow", "Purple"};
       for (int i = 0; i < ingredientBooks.size(); i++) {
           if (!board.getUnlockedColors().contains(bookColors[i])) continue; // not laid out yet
           IngredientBook book = ingredientBooks.get(i);
           int bx = positions[i][0];
           int by = positions[i][1];
           book.draw(g, bx, by);
           registerZone(new Rectangle(bx, by, book.getWidth(), book.getHeight()), book);
       }
   }
   /**
    * Draws all 4 player quadrants: status HUDs, "Exploded!" banners, upright/flipped flask sprites,
    * placed tokens inside each cauldron, and registers all tokens/pot spaces as enlargeable zones.
    */
   private void drawPlayers(Graphics g) {
       // Status bars sit in the strip of table between the top and bottom pots
       int[][] quadOffsets = {
           {20, 353},   // Top-left: Green
           {920, 353},  // Top-right: Blue
           {20, 397},   // Bottom-left: Yellow
           {920, 397}   // Bottom-right: Red
       };
       Color[] pColors = {
           new Color(65, 165, 75),
           new Color(55, 130, 215),
           new Color(225, 185, 40),
           new Color(210, 55, 55)
       };
       ArrayList<Player> players = board.getPlayers();
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           int ox = quadOffsets[i][0];
           int oy = quadOffsets[i][1];
           // Player stats bar (highlights in yellow while this player is still brewing).
           // Clicking it shows what is in the player's bag.
           Rectangle statusRect = new Rectangle(ox, oy - 35, 340, 28);
           g.setColor(new Color(30, 25, 20, 210));
           g.fillRoundRect(statusRect.x, statusRect.y, statusRect.width, statusRect.height, 8, 8);
           if (!round.isFinished(p) && state == STATE_DRAW) {
               g.setColor(Color.YELLOW);
               g.drawRoundRect(ox - 2, oy - 37, 344, 32, 8, 8);
           }
           g.setColor(pColors[i]);
           g.setFont(new Font("SansSerif", Font.BOLD, 12));
           String status = p.getName() + " | VP:" + p.getVictoryPoints()
                   + " Rubies:" + p.getRubies()
                   + " White:" + p.getCauldron().getWhiteTotal() + "/" + p.getCauldron().getExplodeLimit()
                   + " Bag:" + p.getBag().size();
           g.drawString(status, ox + 8, oy - 16);
           registerZone(statusRect, new BagView(p, pColors[i]));
           // Rat stone rests in its bowl until rat tails move it into the pot
           if (p.getCauldron().getRatSteps() == 0) {
               Rectangle bowl = RAT_BOWL_RECTS[i];
               if (ratImgs[i] != null) {
                   g.drawImage(ratImgs[i], bowl.x, bowl.y, bowl.width, bowl.height, null);
               } else {
                   g.setColor(new Color(140, 115, 95));
                   g.fillRoundRect(bowl.x, bowl.y + 6, bowl.width, bowl.height - 10, 8, 8);
               }
           }
           // Day 9: show who has locked in their Stir!/Stop! for the shared reveal
           if (round.isLockstep() && round.isLockedIn(p)) {
               Rectangle box = STIR_RECTS[i];
               g.setColor(new Color(30, 25, 20, 220));
               g.fillRoundRect(box.x, box.y + 30, box.width, 40, 10, 10);
               g.setColor(Color.YELLOW);
               g.setFont(new Font("Serif", Font.BOLD, 20));
               g.drawString("Ready!", box.x + 42, box.y + 57);
           }
           // Cover the player's Stir!/Stop! box with an "Exploded!" banner if they busted
           if (round.wasExploded(p)) {
               Rectangle exBox = EXPLODED_RECTS[i];
               g.setColor(new Color(245, 210, 95));
               g.fillRoundRect(exBox.x, exBox.y + 20, exBox.width, 52, 12, 12);
               g.setColor(new Color(90, 45, 15));
               g.drawRoundRect(exBox.x, exBox.y + 20, exBox.width, 52, 12, 12);
               g.setFont(new Font("Serif", Font.BOLD, 24));
               g.drawString("Exploded!", exBox.x + 18, exBox.y + 54);
           }
           // Draw the player's flask on its pedestal: their colored flask when full, the empty flask once used
           Rectangle fRect = FLASK_RECTS[i];
           boolean full = p.getCauldron().isFlaskFull();
           BufferedImage fImg = full ? flaskImgs[i] : flaskEmptyImg;
           if (fImg != null) {
               drawImageFit(g, fImg, fRect);
           } else {
               drawFlask(g, fRect, full, pColors[i]);
           }
           // Register every pot space so clicking an empty space enlarges its coin/VP info
           int[][] coords = POT_COORDS[i];
           int half = PotSpace.WIDTH / 2;
           for (int sp = 0; sp < coords.length; sp++) {
               PotSpace ps = board.getSpace(sp);
               if (ps == null) continue;
               int sx = coords[sp][0] - half;
               int sy = coords[sp][1] - half;
               if (potsDefaultImg == null) {
                   ps.draw(g, sx, sy);
               }
               registerZone(new Rectangle(sx, sy, ps.getWidth(), ps.getHeight()), ps);
           }
           // Draw droplet, rat stone, and placed ingredient chips, then register each chip as enlargeable
           p.getCauldron().draw(g, POT_COORDS[i]);
           for (Token t : p.getCauldron().getPot()) {
               int sp = Math.min(t.getSpace(), coords.length - 1);
               registerZone(new Rectangle(coords[sp][0] - Token.SIZE / 2, coords[sp][1] - Token.SIZE / 2,
                       t.getWidth(), t.getHeight()), t);
           }
       }
   }
   // Lantern centers for rounds 1..9 on the scoring board, in DiceRoll.png's 1280x720 coordinates
   private static final int[][] LANTERNS = {
       {469, 384}, {513, 468}, {563, 384}, {607, 456}, {656, 382},
       {704, 454}, {747, 382}, {794, 454}, {841, 384}
   };
   /** Maps a point on DiceRoll.png's layout to where it appears in the scoring board on the brewing screen. */
   private int[] toBrewingScreen(int x, int y) {
       return new int[] {
           (int) Math.round(BOARD_DST[0] + (x - BOARD_SRC[0]) * BOARD_DST[2] / (double) BOARD_SRC[2]),
           (int) Math.round(BOARD_DST[1] + (y - BOARD_SRC[1]) * BOARD_DST[3] / (double) BOARD_SRC[3])
       };
   }
   /** Draws the flame marker on the lantern for the current round, on the brewing screen or the full dice screen. */
   private void drawFlameMarker(Graphics g, boolean brewingScreen) {
       int day = Math.max(1, Math.min(Board.MAX_DAYS, board.getDay()));
       int[] p = LANTERNS[day - 1];
       if (brewingScreen) {
           p = toBrewingScreen(p[0], p[1]);
           drawFlame(g, p[0], p[1], (int) Math.round(34.0 * BOARD_DST[3] / BOARD_SRC[3]));
       } else {
           drawFlame(g, p[0], p[1], 34);
       }
   }
   private void drawFlame(Graphics g, int cx, int cy, int h) {
       Graphics2D g2 = (Graphics2D) g.create();
       g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
       java.awt.geom.Path2D.Double outer = flameShape(cx, cy, h);
       g2.setColor(new Color(230, 70, 20));
       g2.fill(outer);
       g2.setColor(new Color(255, 200, 40));
       g2.fill(flameShape(cx, cy + h * 0.12, h * 0.6));
       g2.setColor(new Color(110, 30, 10));
       g2.setStroke(new BasicStroke(1.5f));
       g2.draw(outer);
       g2.dispose();
   }
   private java.awt.geom.Path2D.Double flameShape(double cx, double cy, double h) {
       double w = h * 0.62, top = cy - h * 0.6, bot = cy + h * 0.4;
       java.awt.geom.Path2D.Double p = new java.awt.geom.Path2D.Double();
       p.moveTo(cx, top);
       p.curveTo(cx + w * 0.25, top + h * 0.3, cx + w * 0.6, top + h * 0.45, cx + w * 0.5, bot - h * 0.2);
       p.curveTo(cx + w * 0.45, bot, cx - w * 0.45, bot, cx - w * 0.5, bot - h * 0.2);
       p.curveTo(cx - w * 0.6, top + h * 0.45, cx - w * 0.1, top + h * 0.35, cx, top);
       p.closePath();
       return p;
   }
   /** Draws an image as large as fits inside r without stretching it, centered and resting on r's bottom edge. */
   private void drawImageFit(Graphics g, BufferedImage img, Rectangle r) {
       double k = Math.min(r.width / (double) img.getWidth(), r.height / (double) img.getHeight());
       int w = (int) Math.round(img.getWidth() * k), h = (int) Math.round(img.getHeight() * k);
       g.drawImage(img, r.x + (r.width - w) / 2, r.y + r.height - h, w, h, null);
   }
   /** Draws a potion flask: filled with the player's color when full, empty glass when used. */
   private void drawFlask(Graphics g, Rectangle r, boolean full, Color color) {
       Graphics2D g2 = (Graphics2D) g.create();
       g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
       int neckW = r.width / 3, neckH = r.height / 4;
       int bodyD = Math.min(r.width, r.height - neckH);
       int bx = r.x + (r.width - bodyD) / 2, by = r.y + r.height - bodyD;
       int nx = r.x + (r.width - neckW) / 2;
       java.awt.geom.Area glass = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Double(bx, by, bodyD, bodyD));
       glass.add(new java.awt.geom.Area(new Rectangle(nx, r.y + 4, neckW, neckH + 4)));
       g2.setColor(new Color(225, 240, 245, 150));
       g2.fill(glass);
       if (full) {
           g2.setClip(glass);
           g2.setColor(color);
           g2.fillRect(r.x, by + bodyD / 5, r.width, r.height);
           g2.setClip(null);
       }
       g2.setColor(new Color(60, 45, 35));
       g2.setStroke(new BasicStroke(2f));
       g2.draw(glass);
       g2.setColor(new Color(150, 100, 55));
       g2.fillRoundRect(nx - 2, r.y, neckW + 4, 7, 3, 3);
       g2.setColor(Color.WHITE);
       g2.setFont(new Font("SansSerif", Font.BOLD, 10));
       String label = full ? "FULL" : "EMPTY";
       int lw = g2.getFontMetrics().stringWidth(label);
       g2.drawString(label, r.x + (r.width - lw) / 2, by + bodyD / 2 + 8);
       g2.dispose();
   }
   /**
    * Draws the active Fortune Teller card and the current Day counter (1 to 9).
    */
   private void drawFortune(Graphics g) {
       Card c = round.getFortune();
       if (c != null) {
           int cx = 735;
           int cy = 150;
           c.draw(g, cx, cy);
           registerZone(new Rectangle(cx, cy, c.getWidth(), c.getHeight()), c);
       }
       g.setColor(new Color(30, 25, 20, 220));
       g.fillRoundRect(575, 88, 130, 30, 8, 8);
       g.setColor(Color.WHITE);
       g.setFont(new Font("Serif", Font.BOLD, 15));
       g.drawString("Day " + board.getDay() + " / " + Board.MAX_DAYS, 598, 108);
       drawFlameMarker(g, true);
       if (round.isLockstep() && state == STATE_DRAW) {
           g.setColor(new Color(30, 25, 20, 220));
           g.fillRoundRect(455, 50, 370, 30, 8, 8);
           g.setColor(Color.YELLOW);
           g.setFont(new Font("SansSerif", Font.BOLD, 12));
           g.drawString("Last day: everyone picks Stir! or Stop!, then all reveal together", 465, 70);
       }
   }
   /**
    * Draws the Bonus Die phase screen (DiceRoll.png) after everyone finishes brewing.
    * Prompts the player(s) with the furthest non-exploded pot to tap their colored corner to roll.
    */
   private void drawDiceRollScreen(Graphics g) {
       if (diceRollImg != null) {
           g.drawImage(diceRollImg, 0, 0, VW, VH, null);
       } else {
           g.setColor(new Color(110, 72, 48));
           g.fillRect(0, 0, VW, VH);
       }
       drawFlameMarker(g, false);
       // Show updated player markers on the scoring track
       ArrayList<Player> players = board.getPlayers();
       Color[] pColors = {Color.GREEN, Color.BLUE, Color.YELLOW, Color.RED};
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           int pos = p.getTrackPosition();
           int mx = TRACK[pos][0] + (i % 2) * 10 - 14;
           int my = TRACK[pos][1] + (i / 2) * 10 - 14;
           g.setColor(pColors[i]);
           g.fillOval(mx, my, 14, 14);
           g.setColor(Color.BLACK);
           g.drawOval(mx, my, 14, 14);
       }
       // Outline the corner boxes of eligible players who haven't rolled yet
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           if (pendingDiceRollers.contains(p)) {
               Rectangle r = DICE_CORNER_RECTS[i];
               g.setColor(Color.WHITE);
               g.drawRoundRect(r.x, r.y, r.width, r.height, 20, 20);
               g.setFont(new Font("Serif", Font.BOLD, 24));
               g.drawString("TAP TO ROLL!", r.x + 55, r.y + 135);
           }
       }
       // Status banner showing instructions or what face was just rolled
       if (!lastDiceMessage.isEmpty()) {
           g.setColor(new Color(30, 25, 20, 220));
           g.fillRoundRect(430, 625, 420, 38, 10, 10);
           g.setColor(Color.YELLOW);
           g.setFont(new Font("SansSerif", Font.BOLD, 15));
           g.drawString(lastDiceMessage, 455, 650);
       }
       // Once all eligible players have rolled, show the button to proceed to shopping
       if (pendingDiceRollers.isEmpty()) {
           drawButton(g, NEXT_DAY_RECT, "Continue to Shop");
       }
   }
   /**
    * Draws a modal popup for the player who has to make the current Fortune Teller decision.
    */
   private void drawChoice(Graphics g, Choice choice) {
       String[] options = choice.getOptions();
       g.setColor(new Color(0, 0, 0, 175));
       g.fillRect(0, 0, VW, VH);
       g.setColor(Color.WHITE);
       g.setFont(new Font("Serif", Font.BOLD, 24));
       String title = choice.getPlayer().getName() + " - make a choice";
       g.drawString(title, (VW - g.getFontMetrics().stringWidth(title)) / 2, 200);
       g.setFont(new Font("SansSerif", Font.PLAIN, 15));
       String prompt = choice.getPrompt();
       g.drawString(prompt, (VW - g.getFontMetrics().stringWidth(prompt)) / 2, 235);
       for (int i = 0; i < options.length; i++) {
           drawButton(g, choiceRect(i, options.length), options[i]);
       }
   }
   /** Button position for option i of n in the choice popup (shared by drawing and clicking). */
   private Rectangle choiceRect(int i, int n) {
       int gap = Math.min(60, 420 / Math.max(1, n));
       return new Rectangle(440, 260 + i * gap, 400, Math.min(46, gap - 8));
   }
   /**
    * Draws the End-of-Round panel where each player resolves an exploded pot choice (if needed),
    * buys up to 2 different colored chips from the Set 3 shop, and spends rubies.
    */
   private void drawEndOfRound(Graphics g) {
       if (potsDefaultImg != null) {
           g.drawImage(potsDefaultImg, 0, 0, VW, VH, null);
       }
       drawBoard(g);
       ArrayList<Player> players = board.getPlayers();
       Player active = players.get(eorPlayerIdx);
       g.setColor(new Color(35, 25, 20, 235));
       g.fillRoundRect(390, 180, 500, 430, 14, 14);
       g.setColor(new Color(220, 185, 110));
       g.drawRoundRect(390, 180, 500, 430, 14, 14);
       g.setFont(new Font("Serif", Font.BOLD, 20));
       g.drawString("End of Day " + board.getDay() + " - " + active.getName(), 415, 215);
       g.setFont(new Font("SansSerif", Font.PLAIN, 14));
       g.setColor(Color.WHITE);
       g.drawString("VP: " + active.getVictoryPoints() + " | Coins: " + active.getCoins() + " | Rubies: " + active.getRubies(), 415, 240);
       // If this player's pot exploded, force them to pick either VP or Coins before shopping
       if (awaitingExplodeChoice) {
           g.setColor(Color.ORANGE);
           g.drawString("Your pot exploded! Choose Points OR Coins:", 415, 285);
           drawButton(g, new Rectangle(415, 315, 200, 45), "Take Victory Points");
           drawButton(g, new Rectangle(645, 315, 200, 45), "Take Coins");
           return;
       }
       // Last day: no shopping - coins and rubies are turned into victory points instead
       if (board.isLastDay()) {
           g.setColor(Color.LIGHT_GRAY);
           g.drawString("Final day: no more shopping.", 415, 285);
           g.drawString("When you finish, every 5 coins and every 2 rubies", 415, 310);
           g.drawString("become 1 victory point: +" + (active.getCoins() / 5 + active.getRubies() / 2) + " VP.", 415, 330);
           drawButton(g, NEXT_DAY_RECT, "Finish Turn");
           return;
       }
       // Display purchase buttons for all unlocked ingredient colors
       g.setColor(Color.LIGHT_GRAY);
       g.drawString(selectedShopColor == null ? "Buy up to 2 chips of different colors"
               : "DONE".equals(selectedShopColor) ? "You have bought 2 chips"
               : "Bought " + selectedShopColor + " - you may buy 1 more of another color", 415, 258);
       String[] colors = {"Orange", "Blue", "Red", "Yellow", "Green", "Purple", "Black"};
       int row = 0;
       for (String col : colors) {
           if (!board.getUnlockedColors().contains(col)) continue;
           int y = 268 + row * 38;
           g.setColor(Color.LIGHT_GRAY);
           g.drawString(col + ":", 415, y + 20);
           int[] vals = (col.equals("Orange") || col.equals("Purple") || col.equals("Black"))
                   ? new int[]{1} : new int[]{1, 2, 4};
           for (int vIdx = 0; vIdx < vals.length; vIdx++) {
               int val = vals[vIdx];
               int price = board.getPrice(col, val);
               Rectangle btn = new Rectangle(490 + vIdx * 115, y, 105, 28);
               drawButton(g, btn, val + "-chip (" + price + "c)");
           }
           row++;
       }
       // Ruby spending buttons and end-of-turn confirmation
       drawButton(g, new Rectangle(415, 550, 215, 36), "2 Rubies: Droplet +1");
       drawButton(g, new Rectangle(645, 550, 215, 36), "2 Rubies: Refill Flask");
       drawButton(g, NEXT_DAY_RECT, "Finish Turn");
   }
   /**
    * Draws the final leaderboard after Day 9, sorted by VP and last-turn space tiebreaker.
    */
   private void drawGameOver(Graphics g) {
       g.setColor(new Color(45, 28, 22));
       g.fillRect(0, 0, VW, VH);
       ArrayList<Player> sorted = new ArrayList<>(board.getPlayers());
       Collections.sort(sorted);
       g.setColor(new Color(245, 210, 115));
       g.setFont(new Font("Serif", Font.BOLD, 42));
       g.drawString("Final Standings - After Day 9", 370, 110);
       // Build winner banner (supports ties if compareTo returns 0)
       Player top = sorted.get(0);
       StringBuilder winners = new StringBuilder("Winner: " + top.getName());
       for (int i = 1; i < sorted.size(); i++) {
           if (sorted.get(i).compareTo(top) == 0) {
               winners.append(" & ").append(sorted.get(i).getName());
           }
       }
       g.setFont(new Font("Serif", Font.BOLD, 26));
       g.drawString(winners.toString(), 420, 165);
       for (int i = 0; i < sorted.size(); i++) {
           Player p = sorted.get(i);
           int y = 240 + i * 80;
           g.setColor(new Color(75, 50, 40));
           g.fillRoundRect(340, y, 600, 60, 12, 12);
           g.setColor(Color.WHITE);
           g.setFont(new Font("SansSerif", Font.BOLD, 20));
           String line = (i + 1) + ". " + p.getName() + " — " + p.getVictoryPoints()
                   + " VP (Track: " + p.getTrackPosition() + (p.hasFiftySeal() ? " + 50 Seal" : "") + ")";
           g.drawString(line, 365, y + 38);
       }
       drawButton(g, PLAY_AGAIN_RECT, "Play Again");
   }
   /**
    * Reusable helper to draw a styled parchment button with centered text.
    */
   private void drawButton(Graphics g, Rectangle r, String label) {
       g.setColor(new Color(235, 218, 180));
       g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
       g.setColor(new Color(75, 45, 20));
       g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
       g.setFont(new Font("SansSerif", Font.BOLD, 13));
       int strW = g.getFontMetrics().stringWidth(label);
       g.drawString(label, r.x + (r.width - strW) / 2, r.y + (r.height / 2) + 5);
   }
   /**
    * Registers a clickable on-screen rectangle for an Enlargeable item during the current frame.
    */
   private void registerZone(Rectangle r, Enlargeable item) {
       zones.put(r, item);
   }
   /**
    * Polymorphically enlarges any Enlargeable object (Token, Card, PotSpace, IngredientBook)
    * by scaling a cloned Graphics2D context and clamping the position inside the window edges.
    */
   private void enlarge(Graphics g, Enlargeable item, int x, int y, double scale) {
       Graphics2D g2 = (Graphics2D) g.create();
       // Cards and recipe books get an extra zoom boost (3.6x) so small text is easy to read
       double effectiveScale = (item instanceof Card || item instanceof IngredientBook) ? Math.max(scale, 3.6) : scale;
       int w = (int) (item.getWidth() * effectiveScale);
       int h = (int) (item.getHeight() * effectiveScale);
       // Clamp the enlarged center so it never clips off the edges of the 1280x720 panel
       int cx = Math.max(w / 2 + 20, Math.min(VW - w / 2 - 20, x + item.getWidth() / 2));
       int cy = Math.max(h / 2 + 20, Math.min(VH - h / 2 - 20, y + item.getHeight() / 2));
       if (enlargingBackImg != null) {
           g2.drawImage(enlargingBackImg, cx - w / 2 - 16, cy - h / 2 - 16, w + 32, h + 32, null);
       }
       g2.translate(cx - w / 2.0, cy - h / 2.0);
       g2.scale(effectiveScale, effectiveScale);
       item.draw(g2, 0, 0);
       g2.dispose();
   }
   /**
    * Dismisses the currently enlarged item.
    */
   private void shrink() {
       enlargedItem = null;
   }
  
   //Some awesome saucer scalers
   private int scaleX(double x)
   {
       return (int)((x / 29.5) * getWidth());
   }
   private int scaleY(double y)
   {
       return (int)((y / 16.5) * getHeight());
   }
   /**
    * Master click handler: dismisses enlarged items first, then routes clicks based on the active screen state.
    */
   @Override
   public void mouseClicked(MouseEvent e) {
       int mx = (int) (e.getX() * VW / (double) getWidth());
       int my = (int) (e.getY() * VH / (double) getHeight());
       int x = e.getX();
       int y = e.getY();
       int width = getWidth();
       int height = getHeight();
       // Any click while an item is zoomed in closes the zoom without consuming a turn
       if (enlargedItem != null) {
           shrink();
           repaint();
           return;
       }
       //-----------------------MENU BUTTONS-----------------------
       if(state == 0)
       {
           Rectangle rulesBtn = new Rectangle(scaleX(0.4), scaleY(0.7), scaleX(5.5), scaleY(1.6));
           Rectangle homeBtn = new Rectangle(scaleX(.5), scaleY(.5), scaleX(2.2), scaleY(2));
           Rectangle backBtn = new Rectangle(scaleX(1.0), scaleY(14.4), scaleX(1.4), scaleY(1.4));
           Rectangle forwardBtn = new Rectangle(scaleX(27.5), scaleY(14.3), scaleX(1.4), scaleY(1.4));
           Rectangle startBtn = new Rectangle(scaleX(7.0), scaleY(10.5), scaleX(4.0), scaleY(3.5));
           if(rulesBtn.contains(x, y) && menuState.equals("menu"))
           {
               menuState = "rules1-2";
               repaint();
           }
           else if(homeBtn.contains(x, y) && menuState != "menu")
           {
               menuState = "menu";
               repaint();
           }
           else if(backBtn.contains(x, y) && menuState != "menu" && menuState != "rules1-2")
           {
               if(menuState.equals("rules3-4"))
                   menuState = "rules1-2";
               else if(menuState.equals("rules5-6"))
                   menuState = "rules3-4";
               else if(menuState.equals("rules7-8"))
                   menuState = "rules5-6";
               else if(menuState.equals("rules9-10"))
                   menuState = "rules7-8";
               else if(menuState.equals("rules11-12"))
                   menuState = "rules9-10";
               repaint();
           }
           else if(forwardBtn.contains(x, y) && menuState != "menu" && menuState != "rules11-12")
           {
               if(menuState.equals("rules1-2"))
                   menuState = "rules3-4";
               else if(menuState.equals("rules3-4"))
                   menuState = "rules5-6";
               else if(menuState.equals("rules5-6"))
                   menuState = "rules7-8";
               else if(menuState.equals("rules7-8"))
                   menuState = "rules9-10";
               else if(menuState.equals("rules9-10"))
                   menuState = "rules11-12";
               repaint();
           }
           else if(startBtn.contains(x, y))
           {
                startNewGame();
                repaint();
                return;
           }
       }
       /*// 1. Main Menu clicks
       if (state == STATE_MENU) {
           if (PLAY_RECT.contains(mx, my)) {
               startNewGame();
           } else if (RULES_RECT.contains(mx, my)) {
               rulePageIndex = 0;
               state = STATE_RULES;
           }
           repaint();
           return;
       }
       // 2. Rulebook navigation clicks
       if (state == STATE_RULES) {
           if (RULES_HOME_RECT.contains(mx, my)) {
               state = STATE_MENU;
           } else if (RULES_NEXT_RECT.contains(mx, my)) {
               rulePageIndex = (rulePageIndex + 1) % rulesImgs.length;
           }
           repaint();
           return;
       }*/
       // 3. Brewing / Potions Phase clicks
       if (state == STATE_DRAW) {
           ArrayList<Player> players = board.getPlayers();
           // Handle Fortune Teller choice popups first if active
           Choice choice = round.getChoice();
           if (choice != null) {
               String[] opts = choice.getOptions();
               for (int i = 0; i < opts.length; i++) {
                   if (choiceRect(i, opts.length).contains(mx, my)) {
                       round.resolveChoice(i);
                       updateState();
                       repaint();
                       return;
                   }
               }
               return;
           }
           // No turn order: any player still brewing can Stir!, Stop!, or use their Flask at any time.
           // Round ignores clicks from players who have already stopped or exploded.
           boolean handled = false;
           for (int i = 0; i < players.size() && !handled; i++) {
               Player p = players.get(i);
               if (STIR_RECTS[i].contains(mx, my)) {
                   round.stir(p);
                   updateState();
                   handled = true;
               } else if (STOP_RECTS[i].contains(mx, my)) {
                   round.stop(p);
                   updateState();
                   handled = true;
               } else if (FLASK_RECTS[i].contains(mx, my)) {
                   round.useFlask(p);
                   handled = true;
               }
           }
           if (!handled) {
               for (Map.Entry<Rectangle, Enlargeable> entry : zones.entrySet()) {
                   if (entry.getKey().contains(mx, my)) {
                       enlargedItem = entry.getValue();
                       enlargedX = entry.getKey().x;
                       enlargedY = entry.getKey().y;
                       break;
                   }
               }
           }
           repaint();
           return;
       }
       // 4. Bonus Die Roll clicks
       if (state == STATE_DICE_ROLL) {
           ArrayList<Player> players = board.getPlayers();
           for (int i = 0; i < players.size(); i++) {
               Player p = players.get(i);
               if (pendingDiceRollers.contains(p) && DICE_CORNER_RECTS[i].contains(mx, my)) {
                   int[] faces = endOfRound.rollBonusDieForPlayer(p, round);
                   pendingDiceRollers.remove(p);
                   StringBuilder rolled = new StringBuilder();
                   for (int f : faces) {
                       if (rolled.length() > 0) rolled.append(" and ");
                       rolled.append(Card.DIE_FACE_NAMES[f]);
                   }
                   lastDiceMessage = p.getName() + " rolled: " + rolled + "!";
                   repaint();
                   return;
               }
           }
           // Move on to scoring and shopping once everyone eligible has rolled
           if (pendingDiceRollers.isEmpty() && NEXT_DAY_RECT.contains(mx, my)) {
               state = STATE_END_OF_ROUND;
               endOfRound.runEndOfRound(round);
               eorPlayerIdx = 0;
               awaitingExplodeChoice = round.wasExploded(board.getPlayers().get(0));
               selectedShopColor = null;
               repaint();
           }
           return;
       }
       // 5. End-of-Round shopping & cleanup clicks
       if (state == STATE_END_OF_ROUND) {
           handleEndOfRoundClick(mx, my);
           repaint();
           return;
       }
       // 6. Game Over "Play Again" click
       if (state == STATE_GAME_OVER) {
           if (PLAY_AGAIN_RECT.contains(mx, my)) {
               state = STATE_MENU;
               repaint();
           }
       }
   }
   /**
    * Processes clicks during the End-of-Round phase for the active player (exploded choice,
    * buying up to 2 distinct ingredient colors, spending rubies, and advancing to the next player/day).
    */
   private void handleEndOfRoundClick(int mx, int my) {
       ArrayList<Player> players = board.getPlayers();
       Player active = players.get(eorPlayerIdx);
       // Resolve exploded pot reward choice first
       if (awaitingExplodeChoice) {
           Rectangle ptsBtn = new Rectangle(415, 315, 200, 45);
           Rectangle coinBtn = new Rectangle(645, 315, 200, 45);
           if (ptsBtn.contains(mx, my)) {
               endOfRound.scorePot(active, true);
               awaitingExplodeChoice = false;
           } else if (coinBtn.contains(mx, my)) {
               endOfRound.scorePot(active, false);
               awaitingExplodeChoice = false;
           }
           return;
       }
       // Final day: only the Finish Turn button (points conversion happens in endOfTurn)
       if (board.isLastDay() && !NEXT_DAY_RECT.contains(mx, my)) return;
       // Check shop purchase buttons (max 2 chips per round, must be different colors)
       String[] colors = {"Orange", "Blue", "Red", "Yellow", "Green", "Purple", "Black"};
       int row = 0;
       for (String col : colors) {
           if (!board.getUnlockedColors().contains(col)) continue;
           int y = 268 + row * 38;
           int[] vals = (col.equals("Orange") || col.equals("Purple") || col.equals("Black"))
                   ? new int[]{1} : new int[]{1, 2, 4};
           for (int vIdx = 0; vIdx < vals.length; vIdx++) {
               Rectangle btn = new Rectangle(490 + vIdx * 115, y, 105, 28);
               if (btn.contains(mx, my)) {
                   // A purchase only counts if it actually goes through (enough coins, in stock)
                   if (selectedShopColor == null) {
                       if (endOfRound.buy(active, col, vals[vIdx])) selectedShopColor = col;
                   } else if (!selectedShopColor.equals(col) && !"DONE".equals(selectedShopColor)) {
                       if (endOfRound.buy(active, col, vals[vIdx])) selectedShopColor = "DONE";
                   }
                   return;
               }
           }
           row++;
       }
       // Spend 2 rubies to advance droplet or refill flask
       if (new Rectangle(415, 550, 215, 36).contains(mx, my)) {
           if (active.spendRubies(2)) active.getCauldron().moveDroplet(1);
           return;
       }
       if (new Rectangle(645, 550, 215, 36).contains(mx, my)) {
           if (!active.getCauldron().isFlaskFull() && active.spendRubies(2)) active.getCauldron().fillFlask();
           return;
       }
       // Finish this player's shopping turn; once all 4 finish, advance to the next day or Game Over
       if (NEXT_DAY_RECT.contains(mx, my)) {
           endOfRound.endOfTurn(active, round.getFortune());
           selectedShopColor = null;
           eorPlayerIdx++;
           if (eorPlayerIdx < players.size()) {
               awaitingExplodeChoice = round.wasExploded(players.get(eorPlayerIdx));
           } else {
               endOfRound.deliverPurchasedTokens();
               board.discard(round.getFortune());
               board.nextDay();
               if (board.isGameOver()) {
                   state = STATE_GAME_OVER;
               } else {
                   round.startRound();
                   state = STATE_DRAW;
               }
           }
       }
   }
   /**
    * Checks if all 4 players have stopped or exploded; if so, transitions into the Bonus Die Roll phase.
    */
   private void updateState() {
       if (round.allFinished()) {
           round.startEndOfPotionEffects(); // Strong Ingredient / Schadenfreude choices, if this round has them
       }
       if (round.isRoundOver()) {
           pendingDiceRollers.clear();
           pendingDiceRollers.addAll(endOfRound.getDiceRollWinners(round));
           lastDiceMessage = pendingDiceRollers.isEmpty()
                   ? "Everyone exploded! No bonus die roll."
                   : "Highest non-exploded pot(s): Tap your colored corner to roll!";
           state = STATE_DICE_ROLL;
       }
   }
   // Unused MouseListener methods required by the interface
   @Override public void mousePressed(MouseEvent e) {}
   @Override public void mouseReleased(MouseEvent e) {}
   @Override public void mouseEntered(MouseEvent e) {}
   @Override public void mouseExited(MouseEvent e) {}
}

