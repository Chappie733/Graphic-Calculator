package gfx.widgets.standard.dropdownlist;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import org.json.simple.JSONObject;

import gfx.Renderable;
import gfx.widgets.ValueWidget;
import gfx.widgets.Widget;
import gfx.widgets.composites.ColorButton;
import gfx.widgets.standard.Button;
import math.primitives.Vector2i;
import utils.Assets;
import window.Window;

public abstract class DropDownList extends ValueWidget {
	// ATTENZIONE: tutti i valori mostrati sono puramente in percentuale
	protected static final double STATE_BUTTON_SIZE = 0.6d; // grandezza del pulsante che mostra se la DropDownList è aperta
	protected static final double MARGIN_Y = (1-STATE_BUTTON_SIZE)/2d; // margine tra la posizione del widget e quella degli state markers
	protected static final double MARGIN_X = 0.1d; // margine tra la posizione del widget e l'inizio del testo
	
	protected ColorButton main_button;
	protected ArrayList<Renderable> elements_icons; // testi preinizializzati delle possibili scelte della dropdownlist
	protected int chosen_element;
	
	protected ArrayList<DropDownListButton> entry_buttons;
	
	private BufferedImage[] state_markers;
	private boolean opened;
	
	protected Window window;
	
	// cambiato in modo che non ci sia bisogno di ricalcolare questi valori ad ogni frame
	protected int state_marker_w, state_marker_h;
	protected int rel_state_marker_x, rel_state_marker_y;
	
	private boolean state_selection_trigger;
	
	public DropDownList(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name, priority);
		this.window = window;
		main_button = new ColorButton(x,y,w,h,name,window, priority);
		state_markers = Assets.getTextures("dropdownlist state markers");
		entry_buttons = new ArrayList<DropDownListButton>();
		elements_icons = new ArrayList<Renderable>();
		opened = false;
		state_selection_trigger = false;
		chosen_element = 0;
		calculateProportions();
	}
	
	public DropDownList(Window window) { 
		super(); 
		this.window = window;
		main_button = new ColorButton(window);
		entry_buttons = new ArrayList<DropDownListButton>();
		elements_icons = new ArrayList<Renderable>();
		state_markers = Assets.getTextures("dropdownlist state markers");
		opened = false;
		state_selection_trigger = false;
		chosen_element = 0;
	}
	
	protected void calculateProportions() {
		// la grandezza dello state marker è prima calcolata accuratamente in double, poi riportata in int
		double d_state_marker_h = STATE_BUTTON_SIZE*size.y;
		double d_state_marker_w = d_state_marker_h*37d/40;
		
		rel_state_marker_x = (int) Math.round(size.x*(1-MARGIN_X)-d_state_marker_w/2);
		rel_state_marker_y = (int) Math.round(size.y*MARGIN_Y);		
		state_marker_w = (int) Math.round(d_state_marker_w);
		state_marker_h = (int) Math.round(d_state_marker_h);
	}
	
	public abstract void setEntries(String[] entries, String[] entry_names);
	
	@Override
	public void render(Graphics2D g) {
		for (Button _button : entry_buttons) {
			if (_button.isEnabled())
				_button.render(g);	
		}
		
		main_button.render(g);

		// le entries potrebbero non essere ancora state inizializzate
		if (elements_icons.size() != 0)
			elements_icons.get(chosen_element).render(g);
		
		BufferedImage state_marker_img = state_markers[(opened)?1:0];
		g.drawImage(state_marker_img, pos.x+rel_state_marker_x, 
									  pos.y+rel_state_marker_y, 
									  (int) state_marker_w, 
									  (int) state_marker_h, null);
	}
	
	@Override
	public void onMousePressed(MouseEvent e) {
		super.onMousePressed(e);
		main_button.onMousePressed(e);
		
		for (DropDownListButton _button : entry_buttons)
			if (_button.isEnabled())
				_button.onMousePressed(e);
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		super.onMouseReleased(e);
		main_button.onMouseReleased(e);
		
		boolean choice_selected = false;
		for (int idx = 0; idx < entry_buttons.size(); idx++) {
			DropDownListButton _button = entry_buttons.get(idx);
			if (!_button.isEnabled())
				continue;
			
			_button.onMouseReleased(e);
			
			if (_button.isClicked() && !_button.isSliding()) {
				chosen_element = idx;
				onMainButtonClick(); // non importa dove avviene il click, mi basta aprire o chiudere la lista
				choice_selected = true;
				state_selection_trigger = true;
			}
		}
		
		boolean main_button_clicked = main_button.isClicked();
		// se la lista è aperta e non è stata scelta una delle opzioni nè è stato cliccato il messaggio principale chiudila
		if (!choice_selected && !main_button_clicked && opened)
			onClick(pos.x, pos.y);
		else if (main_button_clicked)
			onMainButtonClick();
	}
	
	@Override
	public void onMouseMoved(MouseEvent e) {
		super.onMouseMoved(e);
		main_button.onMouseMoved(e);
		
		for (DropDownListButton _button : entry_buttons)
			if (_button.isEnabled())
				_button.onMouseMoved(e);
	}
	
	@Override
	public void onMouseDragged(MouseEvent e) {
		super.onMouseDragged(e);
		main_button.onMouseDragged(e);
	
		for (DropDownListButton _button : entry_buttons)
			if (_button.isEnabled())
				_button.onMouseDragged(e);
	}

	@Override
	protected void onMouseEnter() {
		main_button.onMouseEnter();
	}

	@Override
	protected void onMouseExit() {
		main_button.onMouseExit();
	}
	
	public boolean hasStateChanged() {
		boolean prev_state_changed = state_selection_trigger;
		state_selection_trigger = false;
		return prev_state_changed;
	}

	public void setOpened(boolean opened) {
		if (opened == this.opened)
			return;
		
		int slide_multiplier = (this.opened)?-1:1;
		for (int idx = 0; idx < entry_buttons.size(); idx++) {
			int dy = (int) Math.round((idx+1)*size.y*3/4d*slide_multiplier);
			DropDownListButton _button = entry_buttons.get(idx);
			_button.slideInstantaneously(dy);
		}
		this.opened = opened;
	}

	// quando viene premuto il pulsante principale, apre/chiude il menù della lista
	private void onMainButtonClick() {
		int slide_multiplier = (opened)?-1:1;
		for (int idx = 0; idx < entry_buttons.size(); idx++) {
			int dy = (int) Math.round((idx+1)*size.y*3/4d*slide_multiplier);
			DropDownListButton _button = entry_buttons.get(idx);
			if (_button.isSliding())
				return;
			_button.slide(dy);
		}
		opened = !opened;
	}
	
	@Override
	public boolean onWidget(int x, int y) {
		int multiplier = (opened)?1:0;
		DropDownListButton first_button = entry_buttons.get(0);
		int complexive_buttons_height = multiplier*first_button.getHeight()*entry_buttons.size();
		
		boolean x_on_widget = x > pos.x && x < pos.x + size.x;
		boolean y_on_widget = y > pos.y && y < pos.y + size.y + complexive_buttons_height;
		
		return x_on_widget && y_on_widget;
	}
	
	@Override
	protected void onClick(int x, int y) {}

	@Override
	protected void onExternalClick() {}

	public void setSelectedElement(String entry_name) {
		int idx;
		for (idx = 0; idx < entry_buttons.size(); idx++) {
			DropDownListButton _button = entry_buttons.get(idx);
			if (_button.getEntryName().equals(entry_name))
				break;
		}
		if (idx != entry_buttons.size())
			chosen_element = idx;
		else
			System.err.printf("Cannot set the element of the list %s", entry_name);
	}
	
	public String getSelectedEntryName() {
		return entry_buttons.get(chosen_element).getEntryName();
	}
	
	@Override
	public Object getValue() {
		DropDownListButton chosen_entry_button = entry_buttons.get(chosen_element);
		return chosen_entry_button.getEntryName();
	}
	
	@Override
	public void setPos(Vector2i pos) {
		for (Renderable icon_interface : elements_icons) {
			Widget icon = (Widget) icon_interface;
			int rel_text_y = icon.getY()-this.pos.y;
			int rel_text_x = icon.getX()-this.pos.x;
			icon.setY(pos.y+rel_text_y);
			icon.setX(pos.getX()+rel_text_x);
		}
		for (DropDownListButton _button : entry_buttons) {
			int rel_button_y = _button.getY()-this.pos.y;
			_button.setY(pos.y+rel_button_y);
			_button.setX(pos.getX());
		}
		
		main_button.setPos(pos);
		super.setPos(pos);
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		calculateProportions();
		chosen_element = (info.containsKey("chosen-element-index"))?((Long) info.get("chosen-element-index")).intValue():0;
		main_button = new ColorButton(pos.x, pos.y, size.x, size.y, name, window, priority);
	}
	
}
