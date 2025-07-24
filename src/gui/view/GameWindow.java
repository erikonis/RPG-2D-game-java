package gui.view;

import java.awt.Dimension;
import gui.view.GamePanel;
import javax.swing.JFrame;

public class GameWindow extends JFrame{
	
	//WINDOW CONSTANTS
	private final String windowName;
	
	public String getWindowName() {
		return windowName;
	}

	public GameWindow(String windowName) {
		this.windowName = windowName;
		
		//INITIAL WINDOW SETS
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setTitle(getWindowName());
		setResizable(false);
		
		GamePanel gamePanel = new GamePanel();
		add(gamePanel);
		gamePanel.startGameThread();
		
		pack();	//Resizes to fit the components (game panel)
		setLocationRelativeTo(null);
		setVisible(true);
	}

}
