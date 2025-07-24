package gui.control;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{

	public boolean someButtonPressed;
	public boolean upPressed, downPressed, leftPressed, rightPressed;
	
	@Override
	public void keyTyped(KeyEvent e) {
		//For now unusable
	}

	@Override
	public void keyPressed(KeyEvent e) {
		
		int code = e.getKeyCode();
		
		if (code == KeyEvent.VK_W) {	//UP
			upPressed = true;
		}
		else if (code == KeyEvent.VK_S) { //DOWN
			downPressed = true;
		}
		else if (code == KeyEvent.VK_A) { //LEFT
			leftPressed = true;
		}
		else if (code == KeyEvent.VK_D) { //RIGHT
			rightPressed = true;
		}
		
		someButtonPressed = upPressed || downPressed || leftPressed || rightPressed;
	}
	

	
	@Override
	public void keyReleased(KeyEvent e) {
		
		int code = e.getKeyCode();
		
		if (code == KeyEvent.VK_W) {	//UP
			upPressed = false;
		}
		else if (code == KeyEvent.VK_S) { //DOWN
			downPressed = false;
		}
		else if (code == KeyEvent.VK_A) { //LEFT
			leftPressed = false;
		}
		else if (code == KeyEvent.VK_D) { //RIGHT
			rightPressed = false;
		}
		
		someButtonPressed = upPressed || downPressed || leftPressed || rightPressed;
	}
	

}
