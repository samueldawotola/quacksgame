import java.awt.*;
import javax.swing.*;

public class Main extends JFrame
{
	public Main(String filename)
	{
		super(filename);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		add(new Game());
		pack(); // size the window around the game's 16:9 panel so the artwork isn't stretched
		setLocationRelativeTo(null);
		setVisible(true);
	}
}
