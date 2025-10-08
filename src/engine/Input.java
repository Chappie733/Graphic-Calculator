package engine;

import java.awt.MouseInfo;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import javax.swing.JOptionPane;

import math.primitives.Vector2i;
import window.Window;

public class Input {
	public static final int LEFT_MOUSE_BUTTON = MouseEvent.BUTTON1;
	public static final int MIDDLE_MOUSE_BUTTON = MouseEvent.BUTTON2;
	public static final int RIGHT_MOUSE_BUTTON = MouseEvent.BUTTON3;
	
	private static boolean keys[];
	private static boolean mouse_pressed[];
	
	public static void init() {
		keys = new boolean[256];
		mouse_pressed = new boolean[3];
	}
	
	public static void mouseClicked(MouseEvent e) {
		
	}

	public static void mousePressed(MouseEvent e) {
		if (e.getButton() >= 0 && e.getButton() < mouse_pressed.length)
			mouse_pressed[e.getButton()-1] = true;
	}

	public static void mouseReleased(MouseEvent e) {
		if (e.getButton() >= 0 && e.getButton() < mouse_pressed.length)
			mouse_pressed[e.getButton()-1] = false;
	}

	public static void mouseEntered(MouseEvent e) {
		
	}

	public static void mouseExited(MouseEvent e) {
		
	}

	public static void keyTyped(KeyEvent e) {
		
	}

	public static void keyPressed(KeyEvent e) {
		if (e.getKeyCode() >= 0 && e.getKeyCode() < keys.length)
			keys[e.getKeyCode()] = true;
	}

	public static void keyReleased(KeyEvent e) {
		if (e.getKeyCode() >= 0 && e.getKeyCode() < keys.length)
			keys[e.getKeyCode()] = false;
	}
	
	
	public static boolean isKeyPressed(int keyCode) { return keys[keyCode]; }
	public static boolean areKeysPressed(int...keyCodes) { 
		for (int keyCode : keyCodes)
			if (!keys[keyCode])
				return false;
		return true;
	}
	
	/**
	 * @return Se anche solo uno dei pulsanti del mouse è premuto
	 */
	public static boolean isMousePressed() { return mouse_pressed[0] || mouse_pressed[1] || mouse_pressed[2]; }
	public static boolean isMousePressed(int button) { return mouse_pressed[button-1]; }

	public static Vector2i getMousePosition(Window window) {
		 int x = MouseInfo.getPointerInfo().getLocation().x - window.getFrame().getLocationOnScreen().x;
		 int y = MouseInfo.getPointerInfo().getLocation().y - window.getFrame().getLocationOnScreen().y;
		 return new Vector2i(x, y);
	}
	
	public static int getMouseX(Window window) {
		 return MouseInfo.getPointerInfo().getLocation().x - window.getFrame().getLocationOnScreen().x;		
	}
	
	public static int getMouseY(Window window) {
		 return MouseInfo.getPointerInfo().getLocation().y - window.getFrame().getLocationOnScreen().y;		
	}

	public static String getPopupBoxResult(String[] choices) {
		 Object[] options = (Object[]) choices;
		 int res_idx = JOptionPane.showOptionDialog(null, "You are closing the window without saving first!", "Warning",
		             JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
		             null, options, options[0]);
		 return choices[res_idx];
	}
	
}
