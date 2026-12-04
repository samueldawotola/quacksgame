import java.awt.*;
import javax.swing.*;

public class Main extends JFrame
{
	private static final int WIDTH = 1600;
	private static final int HEIGHT = 960;
	
	public Main(String filename)
	{
		super(filename);
		setSize(WIDTH, HEIGHT);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		add(new Game());
		setVisible(true);
	}
}
