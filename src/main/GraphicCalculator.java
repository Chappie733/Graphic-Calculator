package main;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import engine.Input;
import main.states.GraphViewState;
import utils.Assets;
import utils.FileUtils;
import window.Window;

public class GraphicCalculator implements Runnable, KeyListener, MouseListener, MouseMotionListener, MouseWheelListener, WindowListener	  {

	private Window window;
	private Thread main_thread;
	
	private StateManager manager;
	
	public GraphicCalculator() {}
	
	public void start() {
		Assets.loadAssets();
		FileUtils.init();
		Input.init();
		
		window = new Window(1920, 1080, "LIME", false);
		window.create();
		
		init();
		
		window.addKeyListener(this);
		window.addMouseListener(this);
		window.addMouseMotionListener(this);
		window.addMouseWheelListener(this);
		window.addWindowListener(this);

		main_thread = new Thread(this);
		main_thread.start();
	}
	
	private void init() {
		manager = new StateManager(window);
	}
	
	@Override
	public void run() {
		while (true) {
			window.prepare();
			render();
			window.update();
		}
	}
	
	private void render() {
		Graphics2D g =  window.getDrawGraphics();
		manager.render(g);
	}
	
	public static void main(String[] args) {
		GraphicCalculator calc = new GraphicCalculator();
		calc.start();
	}

	@Override
	public void mouseClicked(MouseEvent e) {}

	@Override
	public void mousePressed(MouseEvent e) {
		Input.mousePressed(e);
		manager.onMousePressed(e);
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		Input.mouseReleased(e);
		manager.onMouseReleased(e);
	}
	
	@Override
	public void mouseDragged(MouseEvent e) {
		manager.onMouseDragged(e);
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		manager.onMouseMoved(e);
	}

	@Override
	public void keyPressed(KeyEvent e) {
		Input.keyPressed(e);
		manager.onKeyPressed(e);
		
		if (e.getKeyChar() == KeyEvent.VK_ESCAPE)
			System.exit(0);
	}

	@Override
	public void keyReleased(KeyEvent e) {
		Input.keyReleased(e);
		manager.onKeyReleased(e);
	}
	
	@Override
	public void keyTyped(KeyEvent e) {
		manager.onKeyTyped(e);
	}
	
	@Override
	public void mouseEntered(MouseEvent e) {}
	@Override
	public void mouseExited(MouseEvent e) {}

	@Override
	public void mouseWheelMoved(MouseWheelEvent e) {
		manager.onMouseWheelMoved(e);
	}

	
	@Override
	public void windowOpened(WindowEvent e) {
		
	}

	@Override
	public void windowClosing(WindowEvent e) {
		String choice = Input.getPopupBoxResult(new String[] {"Save", "Cancel", "Close"});
		if (choice.equals("Save")) {
			GraphViewState graph_view_state = manager.getState(StateType.GRAPH_VIEW);
			graph_view_state.openGraphSavePrompt();
		} else if (choice.equals("Close"))
			System.exit(0);	
	}

	@Override
	public void windowClosed(WindowEvent e) {
		
	}

	@Override
	public void windowIconified(WindowEvent e) {
		
	}

	@Override
	public void windowDeiconified(WindowEvent e) {

	}

	@Override
	public void windowActivated(WindowEvent e) {
		
	}

	@Override
	public void windowDeactivated(WindowEvent e) {
		
	}


}
