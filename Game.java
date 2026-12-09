import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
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
   // Stores (x, y) pixel coordinates for spaces 0..50 on the central scoring track
    private int[][] trackPoints;
    private int[][] blueCoordinates = {
        {1073, 117}, //Space: 0
        {1104, 127}, //Space: 1
        {1129, 107}, //Space: 2
        {1114, 87}, //Space: 3
        {1080, 84}, //Space: 4
        {1046, 91}, //Space: 5
        {1022, 109}, //Space: 6
        {1031, 136}, //Space: 7
        {1058, 154}, //Space: 8
        {1093, 157}, //Space: 9
        {1127, 153}, //Space: 10
        {1157, 135}, //Space: 11
        {1171, 111}, //Space: 12
        {1166, 87}, //Space: 13
        {1143, 66}, //Space: 14
        {1112, 57}, //Space: 15
        {1076, 57}, //Space: 16
        {1041, 63}, //Space: 17
        {1012, 73}, //Space: 18
        {990, 94}, //Space: 19
        {983, 122}, //Space: 20
        {992, 148}, //Space: 21
        {1012, 167}, //Space: 22
        {1041, 182}, //Space: 23
        {1078, 187}, //Space: 24
        {1116, 181}, //Space: 25
        {1154, 173}, //Space: 26
        {1182, 157}, //Space: 27
        {1202, 135}, //Space: 28
        {1211, 109}, //Space: 29
        {1208, 83}, //Space: 30
        {1193, 61}, //Space: 31
        {1166, 43}, //Space: 32
        {1134, 35}, //Space: 33
        {1099, 31}, //Space: 34
        {1064, 33}, //Space: 35
        {1028, 38}, //Space: 36
        {998, 49}, //Space: 37
        {973, 64}, //Space: 38
        {952, 89}, //Space: 39
        {944, 111}, //Space: 40
        {944, 137}, //Space: 41
        {953, 163}, //Space: 42
        {975, 184}, //Space: 43
        {1000, 202}, //Space: 44
        {1034, 212}, //Space: 45
        {1074, 221}, //Space: 46
        {1112, 216}, //Space: 47
        {1151, 207}, //Space: 48
        {1183, 192}, //Space: 49
        {1212, 172}, //Space: 50
        {1229, 149}, //Space: 51
        {1243, 119}, //Space: 52
        {1240, 84}, //Space: 53
    };
	private double[][] yellowCoordinates = {
		{201, 525}, //Space: 0
        {230, 535}, //Space: 1
        {258, 518}, //Space: 2
        {241, 494}, //Space: 3
        {210, 489}, //Space: 4
        {177, 496}, //Space: 5
        {155, 518}, //Space: 6
        {160, 547}, //Space: 7
        {184, 564}, //Space: 8
        {220, 568}, //Space: 9
        {256, 561}, //Space: 10
        {285, 545}, //Space: 11
        {300, 521}, //Space: 12
        {292, 492}, //Space: 13
        {271, 470}, //Space: 14
        {238, 459}, //Space: 15
        {206, 461}, //Space: 16
        {170, 468}, //Space: 17
        {143, 481}, //Space: 18
        {123, 499}, //Space: 19
        {114, 526}, //Space: 20
        {121, 557}, //Space: 21
        {142, 578}, //Space: 22
        {169, 593}, //Space: 23
        {204, 600}, //Space: 24
        {242, 598}, //Space: 25
        {277, 589}, //Space: 26
        {310, 572}, //Space: 27
        {329, 545}, //Space: 28
        {336, 516}, //Space: 29
        {331, 488}, //Space: 30
        {318, 465}, //Space: 31
        {294, 448}, //Space: 32
        {260, 435}, //Space: 33
        {228, 431}, //Space: 34
        {194, 432}, //Space: 35
        {162, 439}, //Space: 36
        {132, 453}, //Space: 37
        {104, 469}, //Space: 38
        {84, 494}, //Space: 39
        {78, 519}, //Space: 40
        {75, 548}, //Space: 41
        {84, 575}, //Space: 42
        {105, 598}, //Space: 43
        {132, 615}, //Space: 44
        {165, 628}, //Space: 45
        {200, 635}, //Space: 46
        {238, 631}, //Space: 47
        {275, 626}, //Space: 48
        {313, 606}, //Space: 49
        {339, 587}, //Space: 50
        {356, 561}, //Space: 51
        {366, 532}, //Space: 52
        {364, 489}, //Space: 53
	};
	private double[][] greenCoordinates = {
        {188, 120}, //Space: 0
        {221, 130}, //Space: 1
        {244, 109}, //Space: 2
        {224, 89}, //Space: 3
        {190, 85}, //Space: 4
        {156, 93}, //Space: 5
        {136, 114}, //Space: 6
        {147, 140}, //Space: 7
        {177, 155}, //Space: 8
        {212, 159}, //Space: 9
        {251, 154}, //Space: 10
        {278, 137}, //Space: 11
        {290, 111}, //Space: 12
        {276, 83}, //Space: 13
        {251, 67}, //Space: 14
        {217, 57}, //Space: 15
        {184, 58}, //Space: 16
        {152, 66}, //Space: 17
        {120, 79}, //Space: 18
        {100, 102}, //Space: 19
        {97, 127}, //Space: 20
        {110, 151}, //Space: 21
        {134, 171}, //Space: 22
        {164, 187}, //Space: 23
        {202, 189}, //Space: 24
        {242, 187}, //Space: 25
        {278, 178}, //Space: 26
        {306, 160}, //Space: 27
        {322, 136}, //Space: 28
        {329, 107}, //Space: 29
        {319, 83}, //Space: 30
        {299, 59}, //Space: 31
        {273, 43}, //Space: 32
        {235, 33}, //Space: 33
        {202, 30}, //Space: 34
        {168, 32}, //Space: 35
        {136, 37}, //Space: 36
        {103, 53}, //Space: 37
        {76, 69}, //Space: 38
        {61, 93}, //Space: 39
        {54, 117}, //Space: 40
        {60, 147}, //Space: 41
        {73, 170}, //Space: 42
        {96, 193}, //Space: 43
        {130, 207}, //Space: 44
        {165, 219}, //Space: 45
        {202, 223}, //Space: 46
        {242, 221}, //Space: 47
        {282, 212}, //Space: 48
        {316, 195}, //Space: 49
        {338, 176}, //Space: 50
        {354, 147}, //Space: 51
        {361, 121}, //Space: 52
        {354, 85}, //Space: 53
   };
   private double[][] redCoordinates = {
        {1056, 521}, //Space: 0
        {1090, 531}, //Space: 1
        {1115, 511}, //Space: 2
        {1092, 484}, //Space: 3
        {1058, 481}, //Space: 4
        {1024, 490}, //Space: 5
        {1007, 513}, //Space: 6
        {1017, 543}, //Space: 7
        {1047, 561}, //Space: 8
        {1083, 564}, //Space: 9
        {1117, 554}, //Space: 10
        {1148, 537}, //Space: 11
        {1156, 508}, //Space: 12
        {1145, 479}, //Space: 13
        {1119, 462}, //Space: 14
        {1084, 452}, //Space: 15
        {1050, 453}, //Space: 16
        {1018, 460}, //Space: 17
        {988, 474}, //Space: 18
        {972, 497}, //Space: 19
        {967, 525}, //Space: 20
        {976, 555}, //Space: 21
        {1001, 578}, //Space: 22
        {1032, 593}, //Space: 23
        {1071, 596}, //Space: 24
        {1111, 594}, //Space: 25
        {1146, 579}, //Space: 26
        {1171, 562}, //Space: 27
        {1188, 536}, //Space: 28
        {1194, 505}, //Space: 29
        {1184, 478}, //Space: 30
        {1166, 455}, //Space: 31
        {1137, 435}, //Space: 32
        {1102, 425}, //Space: 33
        {1066, 423}, //Space: 34
        {1031, 424}, //Space: 35
        {1000, 433}, //Space: 36
        {968, 446}, //Space: 37
        {946, 463}, //Space: 38
        {930, 487}, //Space: 39
        {925, 517}, //Space: 40
        {930, 548}, //Space: 41
        {945, 573}, //Space: 42
        {968, 599}, //Space: 43
        {998, 615}, //Space: 44
        {1033, 626}, //Space: 45
        {1073, 633}, //Space: 46
        {1113, 631}, //Space: 47
        {1153, 619}, //Space: 48
        {1184, 600}, //Space: 49
        {1210, 577}, //Space: 50
        {1222, 549}, //Space: 51
        {1227, 522}, //Space: 52
        {1218, 483}, //Space: 53
   };
	private int[][] yellowCoordinates = {
		{scaleX(4.4), scaleY(11.5)}, //0
		{scaleX(5), scaleY(11.9)}, //1
		{scaleX(5.6), scaleY(11.4)}, //2
		{scaleX(5.3), scaleY(10.9)}, //3
		{scaleX(4.5), scaleY(10.8)}, //4
		{scaleX(3.7), scaleY(11)}, //5
		{scaleX(3.3), scaleY(11.4)}, //6
		{scaleX(3.4), scaleY(12)}, //7
		{scaleX(4), scaleY(12.5)}, //8
		{scaleX(4.7), scaleY(12.5)}, //9
		{scaleX(5.5), scaleY(12.4)}, //10
		{scaleX(6.2), scaleY(12)}, //11
		{scaleX(6.5), scaleY(11.5)}, //12
		{scaleX(6.4), scale(10.8)}, //13
		{scaleX(5.9), scaleY(10.4)}, //14
		{scaleX(5.2), scaleY(10.1)}, //15
		{scaleX(4.4), scaleY(10.1)}, //16
		{scaleX(3.7), scaleY(10.2)}, //17
		{scaleX(3), scaleY(10.5)}, //18
		{scaleX(2.5), scaleY(11)}, //19
		{scaleX(2.3), scaleY(11.6)}, //20
		{scaleX(2.4), scaleY(12.3)}, //21
		{scaleX(3), scaleY(12.9)}, //22
		{scaleX(3.5), scaleY(13.1)}, //23
		{scaleX(4.5), scaleY(13.3)}, //24
		{scaleX(5.2), scaleY(13.3)}, //25
		{scaleX(6), scaleY(13)}, //26
		{scaleX(6.7), scaleY(12.5)}, //27
		{scaleX(7.1), scaleY(12)}, //28
		{scaleX(7.3), scaleY(11.5)}, //29
		{scaleX(7.3), scaleY(10.8)}, //30
		{scaleX(7), scaleY(10.2)}, //31
		{scaleX(6.4), scaleY(9.7)}, //32
		{scaleX(5.7), scaleY(9.5)}, //33
		{scaleX(5), scaleY(9.4)}, //34
		{scaleX(4.2), scaleY(9.4)}, //35
		{scaleX(3.5), scaleY(9.5)}, //36
		{scaleX(2.8), scaleY(9.7)}, //37
		{scaleX(3.2), scaleY(10)}, //38
		{scaleX(1.7), scaleY(10.8)}, //39
		{scaleX(1.5), scaleY(11.9)}, //40 CHECK THESSE BRO SUS
		{scaleX(1.5), scaleY(12)}, //41
		{scaleX(1.7), scaleY(12.6)}, //42
		{scaleX(2.1), scaleY(13.2)}, //43
		{scaleX(2.8), scaleY(13.6)}, //44
		{scaleX(3.5), scaleY(13.9)}, //45
		{scaleX(4.4), scaleY(14)}, //46
		{scaleX(5.3), scaleY(14)}, //47
		{scaleX(6), scaleY(13.8)}, //48
		{scaleX(6.8), scaleY(13.5)}, //49
		{scaleX(7.4), scaleY(12)}, //50
		{scaleX(7.8), scaleY(12.4)}, //51
		{scaleX(8}, scaleY(11.8)} //52
	};
	private int[][] greenCoordinates = {
	    {scaleX(4), scaleY(2.2)}, //0
	    {scaleX(4.5), scaleY(2.5)}, //1
	    {scaleX(5.3), scaleY(2.2)}, //2
	    {scaleX(4.5), scaleY(1.8)}, //3
	    {scaleX(4), scaleY(1.7)}, //4
	    {scaleX(3.3), scaleY(1.9)}, //5
	    {scaleX(2.7), scaleY(2.8)}, //6
	    {scaleX(3), scaleY(3.4)}, //7
	    {scaleX(2.7), scaleY(3.8)}, //8
	    {scaleX(4.5), scaleY(3.3)}, //9
	    {scaleX(5.5), scaleY(3.1)}, //10
	    {scaleX(6), scaleY(2.7)}, //11
	    {scaleX(6.2), scaleY(2.3)}, //12
	    {scaleX(6), scaleY(1.7)}, //13
	    {scaleX(5.4), scaleY(1.3)}, //14
	    {scaleX(4.7), scaleY(1)}, //15
	    {scaleX(4.9), scaleY(1)}, //16
	    {scaleX(3.1), scaleY(1.2)}, //17
	    {scaleX(2.5), scaleY(1.5)}, //18
	    {scaleX(2.1), scaleY(2)}, //19
	    {scaleX(1.9), scaleY(2.5)}, //20
	    {scaleX(2.3), scaleY(2.2)}, //21
	    {scaleX(2.8), scaleY(2.6)}, //22
	    {scaleX(3.5), scaleY(3.9)}, //23
	    {scaleX(4.4), scaleY(4)}, //24
	    {scaleX(5.3), scaleY(3.9)}, //25
	    {scaleX(6), scaleY(3.6)}, //26
	    {scaleX(6.7), scaleY(3.4)}, //27
	    {scaleX(7), scaleY(2.3)}, //28
	    {scaleX(7.2), scaleY(2.2)}, //29
	    {scaleX(7), scaleY(1.5)}, //30
	    {scaleX(6.5), scaleY(1)}, //31
	    {scaleX(5.9), scaleY(0.6)}, //32
	    {scaleX(5.1), scaleY(0.5)}, //33
	    {scaleX(4.4), scaleY(0.5)}, //34
	    {scaleX(3.5), scaleY(0.6)}, //35
	    {scaleX(3.3), scaleY(0.6)}, //36
	    {scaleX(2), scale(y)}, //37
	    {scaleX(1.5), scaleY(1.2)}, //38
	    {scaleX(1.2), scaleY(1.8)}, //39
	    {scaleX(1), scaleY(2.3)}, //40
	    {scaleX(1.1), scaleY(2.9)}, //41
	    {scaleX(1.4), scaleY(3.5)}, //42
	    {scaleX(2), scaleY(4)}, //43
	    {scaleX(2.7), scaleY(4.3)}, //44
	    {scaleX(3.5), scaleY(4.6)}, //45
	    {scaleX(4.4), scaleY(4.8)}, //46
	    {scaleX(5.3), scaleY(4.8)}, //47
	    {scaleX(6.2), scaleY(4.5)}, //48
	    {scaleX(6.9), scaleY(4.2)}, //49
	    {scaleX(7.5), scaleY(3.7)}, //50
	    {scaleX(7.7), scaleY(3.1)}, //51
	    {scaleX(8.9), scaleY(2.5)} //52
   };
   // Fixed UI click rectangles (stored as constants so drawing and click detection never drift)
   private static final Rectangle PLAY_RECT = new Rectangle(320, 440, 140, 120);
   private static final Rectangle RULES_RECT = new Rectangle(75, 105, 225, 80);
   private static final Rectangle RULES_HOME_RECT = new Rectangle(95, 115, 70, 70);
   private static final Rectangle RULES_NEXT_RECT = new Rectangle(1110, 625, 70, 70);
   private static final Rectangle NEXT_DAY_RECT = new Rectangle(1060, 650, 180, 45);
   private static final Rectangle PLAY_AGAIN_RECT = new Rectangle(540, 620, 200, 50);
   BufferedImage menu, rules12, rules34, rules56, rules78, rules910, rules1112;
   BufferedImage ssRED, ssBLUE, ssYELLOW, ssGREEN, flaskEmpty;
   BufferedImage dropletRED, dropletBLUE, dropletYELLOW, dropletGREEN;
   BufferedImage cardsBig, cardsSmall;
   private boolean booksToggled = false;
   private Rectangle booksAreaRect;
   // Hitboxes matching the printed "Stir!" labels on DrawingPotsDefault.png
   // Index order: 0 = Green (top-left), 1 = Blue (top-right), 2 = Yellow (bottom-left), 3 = Red (bottom-right)
   private static final Rectangle[] STIR_RECTS = {
       new Rectangle(430, 8, 116, 43), //green
       new Rectangle(762, 11, 116, 46), //blue
       new Rectangle(451, 629, 113, 40), //yellow
       new Rectangle(688, 626, 115, 41) //red
   };
   // Hitboxes matching the printed "Stop!" labels on DrawingPotsDefault.png
   private static final Rectangle[] STOP_RECTS = {
       new Rectangle(430, 57, 116, 42), //green
       new Rectangle(764, 63, 116, 41), //blue
       new Rectangle(450, 680, 115, 39), //yellow
       new Rectangle(687, 678, 115, 39) //red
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
       new Rectangle(343, 218, 60, 80), //green
       new Rectangle(1205, 212, 50, 80), //blue
       new Rectangle(327, 635, 50, 80), //yellow
       new Rectangle(1215, 632, 50, 80) //red
   };
   // pedestal locations at the bottom right of each cauldron where clickable empty flask images sit
   private static final Rectangle[] FLASK_EMPTY_RECTS = {
       new Rectangle(333, 195, 70, 110), //green
       new Rectangle(1190, 193, 70, 110), //blue
       new Rectangle(313, 615, 70, 110), //yellow
       new Rectangle(1202, 613, 70, 110) //red
   };
   // Colored corner tap zones on DiceRoll.png for players tied for the highest scoring space
   private static final Rectangle[] DICE_CORNER_RECTS = {
       new Rectangle(45, 25, 290, 260),
       new Rectangle(945, 25, 290, 260),
       new Rectangle(45, 435, 290, 260),
       new Rectangle(945, 435, 290, 260)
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
           /*ssRED = ImageIO.read(Game.class.getResource("/image/StirStopRED.png"));
           ssBLUE = ImageIO.read(Game.class.getResource("/image/StirStopBLUE.png"));
           ssYELLOW = ImageIO.read(Game.class.getResource("/image/StirStopYELLOW.png"));
           ssGREEN = ImageIO.read(Game.class.getResource("/image/StirStopGREEN.png"));*/
		   flaskEmpty = ImageIO.read(Game.class.getResource("/image/flaskEMPTY.png"));
           dropletRED = ImageIO.read(Game.class.getResource("/image/dropletRED.png"));
           dropletBLUE = ImageIO.read(Game.class.getResource("/image/dropletBLUE.png"));
           dropletYELLOW = ImageIO.read(Game.class.getResource("/image/dropletYELLOW.png"));
           dropletGREEN = ImageIO.read(Game.class.getResource("/image/dropletGREEN.png"));
           //more to come lol help me bro
       }
       catch(Exception e) {
           System.out.println("Exception Error -- Check Spelling");
       }
       setPreferredSize(new Dimension(1280, 720));
       addMouseListener(this);
       zones = new HashMap<>();
       state = STATE_MENU;
       loadAssets();
       initTrackPoints();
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
           int bx = (int) (diceRollImg.getWidth() * 0.258);
           int by = (int) (diceRollImg.getHeight() * 0.385);
           int bw = (int) (diceRollImg.getWidth() * 0.484);
           int bh = (int) (diceRollImg.getHeight() * 0.565);
           boardCenterImg = diceRollImg.getSubimage(bx, by, bw, bh);
       }
       // Load player flask sprites in player order: 0=Green, 1=Blue, 2=Yellow, 3=Red
       flaskImgs = new BufferedImage[] {
           loadImg("flaskGREEN.png"),
           loadImg("flaskBLUE.png"),
           loadImg("flaskYELLOW.png"),
           loadImg("flaskRED.png")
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
       cardsBig = loadImg("AllCardsBig.png");
       cardsSmall = loadImg("AllSmallCards.png");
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
   private void initTrackPoints() {
       trackPoints = new int[51][2];
       for (int i = 0; i <= 50; i++) {
           if (i <= 12) {
               // Left column going upward (spaces 0 to 12)
               trackPoints[i][0] = 436;
               trackPoints[i][1] = 582 - (int) (i * 21.5);
           } else if (i <= 26) {
               // Top row going left-to-right (spaces 13 to 26)
               trackPoints[i][0] = 436 + (int) ((i - 12) * 29.0);
               trackPoints[i][1] = 324;
           } else if (i <= 37) {
               // Right column going downward (spaces 27 to 37)
               trackPoints[i][0] = 842;
               trackPoints[i][1] = 324 + (int) ((i - 26) * 23.4);
           } else {
               // Bottom row going right-to-left (spaces 38 to 50)
               trackPoints[i][0] = 842 - (int) ((i - 37) * 29.0);
               trackPoints[i][1] = 582;
           }
       }
   }
   /**
    * Initializes 4 players, creates a fresh Board/Round/EndOfRound, and starts Day 1.
    */
   private void startNewGame() {
       ArrayList<Player> players = new ArrayList<>();
       players.add(new Player("Green Apothecary"));
       players.add(new Player("Blue Apothecary"));
       players.add(new Player("Yellow Apothecary"));
       players.add(new Player("Red Apothecary"));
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
      
       switch (state) {
           case STATE_MENU:         drawMenu(g); break;
           //case STATE_RULES:        drawRules(g); break; <--- taken out/in drawMenu
           case STATE_DRAW:         drawPlayScreen(g); break;
           case STATE_DICE_ROLL:    drawDiceRollScreen(g); break;
           case STATE_END_OF_ROUND: drawEndOfRound(g); break;
           case STATE_GAME_OVER:    drawGameOver(g); break;
       }
       // Always render the enlarged item last so it sits above all UI elements
       if (enlargedItem != null) {
           enlarge(g, enlargedItem, enlargedX, enlargedY, ENLARGE_SCALE);
       }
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
           g.drawImage(potsDefaultImg, 0, 0, getWidth(), getHeight(), null);
       } else {
           g.setColor(new Color(110, 72, 48));
           g.fillRect(0, 0, getWidth(), getHeight());
       }
       drawBoard(g);
       drawBooklets(g);
       drawPlayers(g);
       drawFortune(g);
       // If a purple Fortune Teller card requires a player decision, draw the choice overlay
       if (round.getChoiceOptions() != null) {
           drawChoice(g, round.getChoiceOptions());
       }
   }
   /**
    * Draws the central scoring track image and places each player's colored scoring marker
    * (plus the 50-point seal if unlocked) directly onto the track spaces.
    */
   private void drawBoard(Graphics g) {
        // Scale the central board image proportionally to the current panel size
        int bx = (int) Math.round((415 / 1280.0) * getWidth());
        int by = (int) Math.round((305 / 720.0) * getHeight());
        int bw = (int) Math.round((450 / 1280.0) * getWidth());
        int bh = (int) Math.round((295 / 720.0) * getHeight());

        if (boardCenterImg != null) {
            g.drawImage(boardCenterImg, bx, by, bw, bh, null);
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

            // Scale the base 1280x720 track coordinate to the live panel dimensions
            int baseX = (int) Math.round((trackPoints[pos][0] / 1280.0) * getWidth());
            int baseY = (int) Math.round((trackPoints[pos][1] / 720.0) * getHeight());

            int mx = baseX + (i % 2) * 8 - 8;
            int my = baseY + (i / 2) * 8 - 8;

            g.setColor(pColors[i]);
            g.fillOval(mx, my, 14, 14);
            g.setColor(Color.BLACK);
            g.drawOval(mx, my, 14, 14);

            if (p.hasFiftySeal()) {
                g.setColor(new Color(245, 200, 60));
                g.fillOval(mx + 11, my - 4, 13, 13);
                g.setColor(Color.BLACK);
                g.setFont(new Font("SansSerif", Font.BOLD, 8));
                g.drawString("50", mx + 12, my + 5);
            }
        }
    
    /*if (boardCenterImg != null) {
           g.drawImage(boardCenterImg, 415, 305, 450, 295, null);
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
           int mx = trackPoints[pos][0] + (i % 2) * 8 - 8;
           int my = trackPoints[pos][1] + (i / 2) * 8 - 8;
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
       }*/
   }
   /**
    * Draws the 7 ingredient recipe booklets in the top-center of the table and registers each as enlargeable.
    */
   private void drawBooklets(Graphics g) {
       /*int[][] positions = {
           {515, 130}, {595, 130},
           {475, 185}, {555, 185}, {635, 185},
           {515, 240}, {595, 240}
       };
       for (int i = 0; i < ingredientBooks.size(); i++) {
           IngredientBook book = ingredientBooks.get(i);
           int bx = positions[i][0];
           int by = positions[i][1];
           book.draw(g, bx, by);
           registerZone(new Rectangle(bx, by, book.getWidth(), book.getHeight()), book);
       }*/
        int rx = (int) Math.round((475 / 1281.0) * getWidth());
        int ry = (int) Math.round((130 / 730.0) * getHeight());
        int rw = (int) Math.round((230 / 1281.0) * getWidth());
        int rh = (int) Math.round((160 / 730.0) * getHeight());
        booksAreaRect = new Rectangle(rx, ry, rw, rh);

        BufferedImage img = booksToggled && cardsBig != null
                ? cardsBig
                : cardsSmall;

        if (img != null) {
            if(img.equals(cardsSmall))
                g.drawImage(img, booksAreaRect.x, booksAreaRect.y, booksAreaRect.width, booksAreaRect.height, null);
            else
                g.drawImage(img, 0, 0, booksAreaRect.width*4, booksAreaRect.height*4, null);
        }
    }
   /**
    * Draws all 4 player quadrants: status HUDs, "Exploded!" banners, upright/flipped flask sprites,
    * placed tokens inside each cauldron, and registers all tokens/pot spaces as enlargeable zones.
    */
   private void drawPlayers(Graphics g) {
       int[][] quadOffsets = {
           {75, 45},   // Top-left: Green
           {845, 45},  // Top-right: Blue
           {85, 395},  // Bottom-left: Yellow
           {845, 395}  // Bottom-right: Red
       };
       Color[] pColors = {
           new Color(65, 165, 75),
           new Color(55, 130, 215),
           new Color(225, 185, 40),
           new Color(210, 55, 55)
       };
       ArrayList<Player> players = board.getPlayers();
       Player current = round.getCurrentPlayer();
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           int ox = quadOffsets[i][0];
           int oy = quadOffsets[i][1];
           // Player stats bar (highlights in yellow when it is this player's turn)
           g.setColor(new Color(30, 25, 20, 210));
           g.fillRoundRect(ox, oy - 35, 340, 28, 8, 8);
           if (p == current && state == STATE_DRAW) {
               g.setColor(Color.YELLOW);
               g.drawRoundRect(ox - 2, oy - 37, 344, 32, 8, 8);
           }
           g.setColor(pColors[i]);
           g.setFont(new Font("SansSerif", Font.BOLD, 12));
           String status = p.getName() + " | VP:" + p.getVictoryPoints()
                   + " R:" + p.getRubies()
                   + " W:" + p.getCauldron().getWhiteTotal() + "/" + p.getCauldron().getExplodeLimit();
           g.drawString(status, ox + 8, oy - 16);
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
           // Draw the player's flask on its pedestal; passing negative height flips it upside down when empty
           /*Rectangle fRect = FLASK_RECTS[i];
           BufferedImage fImg = flaskImgs[i];
           boolean full = p.getCauldron().isFlaskFull();
           if (fImg != null) {
               if (full) {
                   g.drawImage(fImg, fRect.x, fRect.y, fRect.width, fRect.height, null);
               } else {
                   g.drawImage(flaskEmpty, fRect.x, fRect.y + fRect.height, fRect.width, fRect.height, null);
               }
           } else {
               g.setColor(full ? pColors[i] : Color.DARK_GRAY);
               g.fillOval(fRect.x, fRect.y, fRect.width, fRect.height);
               g.setColor(Color.WHITE);
               g.drawString(full ? "FULL" : "EMPTY", fRect.x + 4, fRect.y + 38);
           }*/
            Rectangle fRect = mtScaleRect(FLASK_RECTS[i]);
            Rectangle feRect = mtScaleRect(FLASK_EMPTY_RECTS[i]);
            BufferedImage fImg = flaskImgs[i];
            boolean full = p.getCauldron().isFlaskFull();
            if (fImg != null) {
                if (full) {
                    g.drawImage(fImg, fRect.x, fRect.y, fRect.width, fRect.height, null);
                } else if (flaskEmpty != null) {
                    g.drawImage(flaskEmpty, feRect.x, feRect.y, feRect.width, feRect.height, null);
                } else {
                    g.drawImage(fImg, fRect.x, fRect.y + fRect.height, fRect.width, -fRect.height, null);
                }
            } else {
                g.setColor(full ? pColors[i] : Color.DARK_GRAY);
                g.fillOval(fRect.x, fRect.y, fRect.width, fRect.height);
                g.setColor(Color.WHITE);
                g.drawString(full ? "FULL" : "EMPTY", fRect.x + mtScaleX(4), fRect.y + mtScaleY(38));
            }
           // (UPDATED) - Register every spiral PotSpace so clicking an empty space enlarges its coin/VP info
            ArrayList<PotSpace> spaces = board.getPotSpaces();
            for (int s = 0; s < spaces.size(); s++) {
                PotSpace ps = spaces.get(s);
                int cx, cy;
                if (i == 0) {        // Green
                    cx = mtScaleX(greenCoordinates[s][0]);
                    cy = mtScaleY(greenCoordinates[s][1]);
                } else if (i == 1) { // Blue
                    cx = mtScaleX(blueCoordinates[s][0]);
                    cy = mtScaleY(blueCoordinates[s][1]);
                } else if (i == 2) { // Yellow
                    cx = mtScaleX(yellowCoordinates[s][0]);
                    cy = mtScaleY(yellowCoordinates[s][1]);
                } else {             // Red
                    cx = mtScaleX(redCoordinates[s][0]);
                    cy = mtScaleY(redCoordinates[s][1]);
                }

                int sx = cx - ps.getWidth() / 2;
                int sy = cy - ps.getHeight() / 2;

                if (potsDefaultImg == null) {
                    ps.draw(g, sx, sy);
                }
                registerZone(new Rectangle(sx, sy, ps.getWidth(), ps.getHeight()), ps);
            }
            // Draw droplet, rat stone, and placed ingredient chips, then register each chip as enlargeable
           int dropSpace = p.getCauldron().getDropletStart(); // check Cauldron for your exact getter name
           BufferedImage dImg = null;
           int dx = 0, dy = 0;
           if (i == 0) { // Green Cauldron
               dImg = dropletGREEN;
               dx = mtScaleX(greenCoordinates[dropSpace][0]);
               dy = mtScaleY(greenCoordinates[dropSpace][1]);
           } else if (i == 1) { // Blue Cauldron
               dImg = dropletBLUE;
               dx = mtScaleX(blueCoordinates[dropSpace][0]);
               dy = mtScaleY(blueCoordinates[dropSpace][1]);
           } else if (i == 2) { // Yellow Cauldron
               dImg = dropletYELLOW;
               dx = mtScaleX(yellowCoordinates[dropSpace][0]);
               dy = mtScaleY(yellowCoordinates[dropSpace][1]);
           } else if (i == 3) { // Red Cauldron
               dImg = dropletRED;
               dx = mtScaleX(redCoordinates[dropSpace][0]);
               dy = mtScaleY(redCoordinates[dropSpace][1]);
           }
           int dw = mtScaleX(Token.SIZE);
           int dh = mtScaleY(Token.SIZE);
           if (dImg != null && dropSpace >= 0) {
               g.drawImage(dImg, dx - dw / 2, dy - dh / 2, dw, dh, null);
           }
           // Draw droplet, rat stone, and placed ingredient chips, then register each chip as enlargeable
        if (i == 0) { // Green Cauldron
            for (Token t : p.getCauldron().getPot()) {
                int space = t.getSpace();
                int x = mtScaleX(greenCoordinates[space][0]);
                int y = mtScaleY(greenCoordinates[space][1]);
                t.draw(g, x - Token.SIZE / 2, y - Token.SIZE / 2);
                registerZone(new Rectangle(x - Token.SIZE / 2, y - Token.SIZE / 2, t.getWidth(), t.getHeight()), t);
            }
        } else if (i == 1) { // Blue Cauldron
            for (Token t : p.getCauldron().getPot()) {
                int space = t.getSpace();
                int x = mtScaleX(blueCoordinates[space][0]);
                int y = mtScaleY(blueCoordinates[space][1]);
                t.draw(g, x-Token.SIZE/2, y-Token.SIZE/2);
                registerZone(new Rectangle(x - Token.SIZE/2, y - Token.SIZE/2, t.getWidth(), t.getHeight()), t);
            }
        } else if (i == 2) { // Yellow Cauldron
            for (Token t : p.getCauldron().getPot()) {
                int space = t.getSpace();
                int x = mtScaleX(yellowCoordinates[space][0]);
                int y = mtScaleY(yellowCoordinates[space][1]);
                t.draw(g, x - Token.SIZE / 2, y - Token.SIZE / 2);
                registerZone(new Rectangle(x - Token.SIZE / 2, y - Token.SIZE / 2, t.getWidth(), t.getHeight()), t);
            }
        } else if (i == 3) { // Red Cauldron
            for (Token t : p.getCauldron().getPot()) {
                int space = t.getSpace();
                int x = mtScaleX(redCoordinates[space][0]);
                int y = mtScaleY(redCoordinates[space][1]);
                t.draw(g, x - Token.SIZE / 2, y - Token.SIZE / 2);
                registerZone(new Rectangle(x - Token.SIZE / 2, y - Token.SIZE / 2, t.getWidth(), t.getHeight()), t);
            }
       }
    }
   }
   /**
    * Draws the active Fortune Teller card and the current Day counter (1 to 9).
    */
   private void drawFortune(Graphics g) {
       Card c = round.getFortune();
        if (c != null) {
            double scaleX = getWidth() / 1280.0;
            double scaleY = getHeight() / 720.0;

            int cx = (int) Math.round(735 * scaleX);
            int cy = (int) Math.round(150 * scaleY);
            int cw = (int) Math.round(c.getWidth() * scaleX);
            int ch = (int) Math.round(c.getHeight() * scaleY);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(cx, cy);
            g2.scale(scaleX, scaleY);
            c.draw(g2, 0, 0);
            g2.dispose();

            registerZone(new Rectangle(cx, cy, cw, ch), c);
        }

        int dayX = (int) Math.round((575 / 1280.0) * getWidth());
        int dayY = (int) Math.round((88 / 720.0) * getHeight());
        int dayW = (int) Math.round((130 / 1280.0) * getWidth());
        int dayH = (int) Math.round((30 / 720.0) * getHeight());

        g.setColor(new Color(30, 25, 20, 220));
        g.fillRoundRect(dayX, dayY, dayW, dayH, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Serif", Font.BOLD, 15));
        g.drawString("Day " + board.getDay() + " / " + Board.MAX_DAYS,
                    dayX + (int) Math.round((23 / 1280.0) * getWidth()),
                    dayY + (int) Math.round((20 / 720.0) * getHeight()));
   }
   /**
    * Draws the Bonus Die phase screen (DiceRoll.png) after everyone finishes brewing.
    * Prompts the player(s) with the furthest non-exploded pot to tap their colored corner to roll.
    */
   private void drawDiceRollScreen(Graphics g) {
       if (diceRollImg != null) {
           g.drawImage(diceRollImg, 0, 0, getWidth(), getHeight(), null);
       } else {
           g.setColor(new Color(110, 72, 48));
           g.fillRect(0, 0, getWidth(), getHeight());
       }
       // Show updated player markers on the scoring track
       ArrayList<Player> players = board.getPlayers();
       Color[] pColors = {Color.GREEN, Color.BLUE, Color.YELLOW, Color.RED};
       for (int i = 0; i < players.size(); i++) {
           Player p = players.get(i);
           int pos = p.getTrackPosition();
           int mx = trackPoints[pos][0] + (i % 2) * 8 - 8;
           int my = trackPoints[pos][1] + (i / 2) * 8 - 8;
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
    * Draws a modal choice overlay when a purple Fortune Teller card gives players options.
    */
   private void drawChoice(Graphics g, String[] options) {
       g.setColor(new Color(0, 0, 0, 175));
       g.fillRect(0, 0, getWidth(), getHeight());
       g.setColor(Color.WHITE);
       g.setFont(new Font("Serif", Font.BOLD, 24));
       g.drawString(round.getCurrentPlayer().getName() + " - Make a Choice:", 460, 270);
       for (int i = 0; i < options.length; i++) {
           Rectangle r = new Rectangle(480, 310 + i * 65, 320, 48);
           drawButton(g, r, options[i]);
       }
   }
   /**
    * Draws the End-of-Round panel where each player resolves an exploded pot choice (if needed),
    * buys up to 2 different colored chips from the Set 3 shop, and spends rubies.
    */
   private void drawEndOfRound(Graphics g) {
       if (potsDefaultImg != null) {
           g.drawImage(potsDefaultImg, 0, 0, getWidth(), getHeight(), null);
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
       // Display purchase buttons for all unlocked ingredient colors
       String[] colors = {"Orange", "Blue", "Red", "Yellow", "Green", "Purple", "Black"};
       int row = 0;
       for (String col : colors) {
           if (!board.getUnlockedColors().contains(col)) continue;
           int y = 265 + row * 38;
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
       g.fillRect(0, 0, getWidth(), getHeight());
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
       int cx = Math.max(w / 2 + 20, Math.min(getWidth() - w / 2 - 20, x + item.getWidth() / 2));
       int cy = Math.max(h / 2 + 20, Math.min(getHeight() - h / 2 - 20, y + item.getHeight() / 2));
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
   private int mtScaleX(double x)
   {
       return (int) Math.round((x / 1281) * getWidth());
   }
   private int mtScaleY(double y)
   {
       return (int) Math.round((y / 730) * getHeight());
   }
    private Rectangle mtScaleRect(Rectangle r) {
        int x = (int) Math.round((r.x / 1281.0) * getWidth());
        int y = (int) Math.round((r.y / 730.0) * getHeight());
        int w = (int) Math.round((r.width / 1281.0) * getWidth());
        int h = (int) Math.round((r.height / 730.0) * getHeight());
        return new Rectangle(x, y, w, h);
    }
   private int scalePotX(int x) {
    return (int) Math.round(x*(getWidth()/1588.0));
   }
   private int scalePotY(int y) {
    return (int) Math.round(y*(getHeight()/925.0));
   }
   /**
    * Master click handler: dismisses enlarged items first, then routes clicks based on the active screen state.
    */
   private boolean calibration = false; // on and off button for checking mouse click coordinations for placement
   private int spaceindex = 0; // index for each pot space
   @Override
   public void mouseClicked(MouseEvent e) {
       int mx = e.getX();
       int my = e.getY();
       int x = e.getX();
       int y = e.getY();
       int width = getWidth();
       int height = getHeight();
       if (calibration && state == STATE_DRAW) {
              //System.out.println("Width: " + getWidth() + ", Height: " + getHeight());
              System.out.println(
                "{" + x + ", " + y + "}," + " //Space: " + spaceindex
              );
              spaceindex++;
              return;
       } //once all token placements are fixed, you can set calibration to false or just delete what I added. This is temporary.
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
           Player current = round.getCurrentPlayer();
           int currentIdx = board.getPlayers().indexOf(current);
           // Handle Fortune Teller choice popups first if active
           String[] opts = round.getChoiceOptions();
           if (opts != null) {
               for (int i = 0; i < opts.length; i++) {
                   Rectangle r = new Rectangle(480, 310 + i * 65, 320, 48);
                   if (r.contains(mx, my)) {
                       round.resolveChoice(current, i);
                       repaint();
                       return;
                   }
               }
               return;
           }
           // UPDATED - Check the active player's Stir!, Stop!, and Flask hitboxes; otherwise check enlargeable zones
            if (mtScaleRect(STIR_RECTS[currentIdx]).contains(mx, my)) {
               round.drawChip(current);
               updateState();
           } else if (mtScaleRect(STOP_RECTS[currentIdx]).contains(mx, my)) {
               round.stop(current);
               updateState();
           } else if (mtScaleRect(FLASK_RECTS[currentIdx]).contains(mx, my)) {
               if (current.getCauldron().isFlaskFull()) {
                   round.useFlask(current);
               } else {
                   System.out.println(current.getName() + "'s flask is empty!");
               }
           } else if (booksAreaRect != null && booksAreaRect.contains(mx, my)) {
               booksToggled = !booksToggled;
           } else {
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
                   int face = endOfRound.rollBonusDieForPlayer(p, round);
                   pendingDiceRollers.remove(p);
                   String[] faceNames = {"Orange 1-Chip", "+1 VP", "+1 VP", "+2 VP", "Droplet +1", "+1 Ruby"};
                   lastDiceMessage = p.getName() + " rolled: " + faceNames[face] + "!";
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
       // Check shop purchase buttons (max 2 chips per round, must be different colors)
       String[] colors = {"Orange", "Blue", "Red", "Yellow", "Green", "Purple", "Black"};
       int row = 0;
       for (String col : colors) {
           if (!board.getUnlockedColors().contains(col)) continue;
           int y = 265 + row * 38;
           int[] vals = (col.equals("Orange") || col.equals("Purple") || col.equals("Black"))
                   ? new int[]{1} : new int[]{1, 2, 4};
           for (int vIdx = 0; vIdx < vals.length; vIdx++) {
               Rectangle btn = new Rectangle(490 + vIdx * 115, y, 105, 28);
               if (btn.contains(mx, my)) {
                   if (selectedShopColor == null) {
                       endOfRound.tokenMethod(active, col, vals[vIdx], null, 0);
                       selectedShopColor = col;
                   } else if (!selectedShopColor.equals(col)) {
                       endOfRound.tokenMethod(active, null, 0, col, vals[vIdx]);
                       selectedShopColor = "DONE";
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
           if (active.spendRubies(2)) active.getCauldron().fillFlask();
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
                   endOfRound.finalScoring();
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


