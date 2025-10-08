package gfx.widgets.standard;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import org.json.simple.JSONObject;

import gfx.widgets.Widget;
import math.primitives.Vector2i;
import utils.Utils;
import window.Window;

public class Scroller extends Widget {
	private static final Color BACKGROUND_COLOR = new Color(173,173,173);
	
	private Button scroll_button;
	private boolean sliding;
	private boolean vertical;
	private Window window;
	
	public Scroller(int x, int y, int w, int h, String name, Window window, boolean vertical) {
		super(x, y, w, h, name);
		this.window = window;
		this.vertical = vertical;
		
		int button_width = (vertical)?w:85;
		int button_height = (vertical)?85:h;
		scroll_button = new Button(x, y, button_width, button_height, name, "scroller button vertical", window);
		sliding = false;
	}
	
	public Scroller(int x, int y, int w, int h, String name, Window window) {
		super(x, y, w, h, name);
		this.window = window;
		vertical = true;
		
		int button_width = (vertical)?w:85;
		int button_height = (vertical)?85:h;
		scroll_button = new Button(x, y, button_width, button_height, name, "scroller button vertical", window);
		sliding = false;
	}

	public Scroller(Window window) { 
		super(); 
		this.window = window;
		scroll_button = new Button(window);
	}
	
	@Override
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		g.setColor(BACKGROUND_COLOR);
		g.fillRect(pos.x, pos.y, size.x, size.y);
		scroll_button.render(g);
		g.setColor(prev_color);
	}
	
	@Override
	public void onMousePressed(MouseEvent e) {
		super.onMousePressed(e);
		scroll_button.onMousePressed(e);
		sliding = onWidget(e.getX(), e.getY());
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		super.onMouseReleased(e);
		scroll_button.onMouseReleased(e);
		sliding = false;
	}
	
	@Override
	public void onMouseMoved(MouseEvent e) {
		super.onMouseMoved(e);
		scroll_button.onMouseMoved(e);
	}
	
	@Override
	public void onMouseDragged(MouseEvent e) {
		super.onMouseDragged(e);
		scroll_button.onMouseDragged(e);
		
		if (sliding)
			updateScrollAmount((vertical)?e.getY():e.getX());
			
	}
	
	private void updateScrollAmount(int mouse_coord) {
		if (vertical) {
			int scroller_y = (int) Utils.clamp(mouse_coord - scroll_button.getHeight()/2, pos.y, pos.y+size.y-scroll_button.getHeight());
			scroll_button.setY(scroller_y);
		}
		else {
			int scroller_x = (int) Utils.clamp(mouse_coord - scroll_button.getWidth()/2, pos.x, pos.x+size.x-scroll_button.getWidth());
			scroll_button.setX(scroller_x);
		}
	}
	
	// ritorna la percentuale, rispetto al massimo di cui lo scroller può potenzialmente essere portato il basso (o a destra)
	// di quanto è attualmente spostato
	public double getSlidePercentage() {
		double max_pos = (vertical)?pos.y+size.y-scroll_button.getHeight():pos.x+size.x-scroll_button.getWidth();
		double min_pos = (vertical)?pos.y:pos.x;
		double pos = (vertical)?scroll_button.getY():scroll_button.getX();
		
		return (pos - min_pos)/(max_pos - min_pos);
	}
	
	@Override
	protected void onMouseEnter() {}

	@Override
	protected void onMouseExit() {}

	@Override
	protected void onClick(int x, int y) {
		updateScrollAmount((vertical)?y:x);
	}

	@Override
	protected void onExternalClick() {
		
	}
	
	// ritorna se attualmente sta venendo modificata la posizione dello slider
	public boolean isSliding() { return sliding; }
	
	@Override
	public void setPos(Vector2i pos) {
		Vector2i prev_dist = Vector2i.sub(scroll_button.getPos(), this.pos);
		super.setPos(pos);
		scroll_button.setPos(Vector2i.add(pos, prev_dist)); // mantieni la stessa posizione relativa
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("scroll-button", scroll_button.getJSONInfo());
		info.put("is-vertical", vertical);
		return info;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		vertical = (info.containsKey("is-vertical"))?(boolean) (info.get("is-vertical")):true; 
		if (info.containsKey("scroll-button")) 
			scroll_button.loadJSONInfo((JSONObject) info.get("scroll-button"));	
		else {
			int button_width = (vertical)?size.x:85;
			int button_height = (vertical)?85:size.y;
			scroll_button = new Button(pos.x, pos.y, button_width, button_height, name, "scroller button vertical", window);
			sliding = false;
		}
	}
	
}
