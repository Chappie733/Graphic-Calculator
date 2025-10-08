package main.states;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;

import org.json.simple.JSONObject;

import gfx.guis.SettingsMenuPanel;
import main.State;
import main.StateManager;
import main.StateType;
import math.CartesianPlane;
import utils.JSONUtils;
import utils.RenderUtils;
import window.Window;

/* Quando si entra nello stato:
 * 		--> blurrare gradualmente l'immagine dello schermo
 * 		--> nel mentre far salire la GUI 
 * */
public class SettingsState extends State {
	private static final float BLUR_TIME = 1F; // tempo impiegato perché lo sfondo si sfochi del tutto
	private static final float MAX_BLUR_AMT = 50F; // ammontare massimo di sfocatura
	
	private SettingsMenuPanel panel;
	
	// il background prima della sfocatura gaussiana
	private BufferedImage standard_background;
	// il background dopo la sfocatura gaussiana
	private BufferedImage blurred_background;
	
	// immagine dello sfondo interpolato tra la sfocatura gaussiana e quella normale
	private BufferedImage curr_background;
	
	private long enter_time; // momento in cui l'utente è entrato nello stato
	private long exit_time; // momento in cui l'utente ha cliccato il tasto per uscire
	
	public SettingsState(StateManager manager, Window window) {
		super(manager, StateType.SETTINGS, window);
	}

	@Override
	public void init() {
		panel = new SettingsMenuPanel(window, this);
		exit_time = -1;
	}

	@Override
	public void render(Graphics2D g) {
		// BLUR GRADUALE QUANDO SI ENTRA
		// secondi passati da quando l'utente è entrato nello stato
		double state_last_secs = (System.nanoTime() - enter_time)*Math.pow(10, -9) - panel.getSlideTime();
		if (state_last_secs > 0 && exit_time == -1) {
			double blur_perc = Math.min(1, state_last_secs/BLUR_TIME);
			curr_background = RenderUtils.InterpolateImages(standard_background, blurred_background, blur_perc);
		}
		
		
		// UNBLUR GRADUALE QUANDO SI ESCE
		// se il pulsante per uscire dal menù stato è stato premuto
		if (exit_time != -1) {
			double state_exit_time = (System.nanoTime()-exit_time)*Math.pow(10, -9); // tempo passato dal click del pulsante in secondi
			// l'unblur graduale dello schermo inizia solo dopo che il pannello è uscito dallo schermo
			if (state_exit_time > panel.getSlideTime()) {
				double blur_perc = Math.min(1, state_exit_time/BLUR_TIME);
				curr_background = RenderUtils.InterpolateImages(blurred_background, standard_background, blur_perc);
				
				if (blur_perc == 1) {
					manager.setState(StateType.GRAPH_VIEW);
					onStateExit();
				}
			}
		}
		
		g.drawImage(curr_background, 0, 0, window.getWidth(), window.getHeight(), null);
		panel.render(g);
	}
	
	// si assicura che i settaggi siano impostati al grafico
	private void onStateExit() {
		GraphViewState state = manager.getState(StateType.GRAPH_VIEW);
		CartesianPlane plane = state.getPlane();
		JSONObject settings_info = getSettingsInfo();
		plane.loadSettings(settings_info);
	}
	
	// chiamato quando l'utente preme sulla X per chiudere il menù
	public void onMenuClosure() {
		exit_time = System.nanoTime();
	}

	@Override
	public void onMousePressed(MouseEvent e) {
		panel.onMousePressed(e);
	}

	@Override
	public void onMouseReleased(MouseEvent e) {
		panel.onMouseReleased(e);		
	}

	@Override
	public void onMouseMoved(MouseEvent e) {
		panel.onMouseMoved(e);
	}

	@Override
	public void onMouseDragged(MouseEvent e) {
		panel.onMouseDragged(e);
	}

	@Override
	public void onMouseWheelMoved(MouseWheelEvent e) {}

	@Override
	public void onKeyPressed(KeyEvent e) {
		panel.onKeyPressed(e);
	}

	@Override
	public void onKeyReleased(KeyEvent e) {
		panel.onKeyReleased(e);
	}

	@Override
	public void onKeyTyped(KeyEvent e) {
		panel.onKeyTyped(e);
	}
	
	@Override
	public void onStateEnter(StateType previous_state) {
		super.onStateEnter(previous_state);
		
		State state = manager.getState(previous_state);
		
		standard_background = new BufferedImage(window.getWidth(), window.getHeight(), BufferedImage.TYPE_INT_ARGB);

		Graphics2D bg = (Graphics2D) standard_background.getGraphics(); // background graphics
		state.render(bg);
		blurred_background = RenderUtils.GaussianBlur(standard_background, 7, MAX_BLUR_AMT);
		
		curr_background = RenderUtils.getCopy(standard_background);
		
		panel.onStateEnter();
		enter_time = System.nanoTime();
		exit_time = -1;
	}
	
	public JSONObject getSettingsInfo() {
		JSONObject obj = panel.getSelectedValuesJSON();
		obj = JSONUtils.sortInGroups(obj, "axes-", "main-grid-", "second-grid-");
		return obj;
	}
	
}
