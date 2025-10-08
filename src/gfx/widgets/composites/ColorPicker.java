package gfx.widgets.composites;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import org.json.simple.JSONObject;

import engine.Input;
import gfx.widgets.ValueWidget;
import gfx.widgets.WidgetState;
import math.primitives.Vector2d;
import math.primitives.Vector2i;
import utils.Assets;
import utils.JSONUtils;
import utils.Utils;
import window.Window;

public class ColorPicker extends ValueWidget {
	private static final int SELECTION_CIRCLE_RADIUS = 15;

	private Color picked_color;
	// posizione assoluta dell'ultimo click, nel colore selezionato, dove è disegnato il marker di selezione
	private Vector2i picked_color_pos; 
	
	// "trigger" che serve per verificare se il colore è stato cambiato dall'ultima volta che hasColorChanged() è stato chiamato
	private boolean color_changed; 
	private boolean color_selected; // variabile che specifica se il colore è stato selezionato almeno una volta o meno
	private Window window;
	private BufferedImage _texture;
	
	private boolean dragging_selector; // se il selettore di colore sta venendo trascinato
	
	public ColorPicker(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name);
		this.window = window;
		this.priority = priority;
		_texture = Assets.getTexture("color palette");
		picked_color_pos = new Vector2i(x+_texture.getWidth()/2, y+_texture.getHeight()/2);
		picked_color = new Color(_texture.getRGB(_texture.getWidth()/2, _texture.getHeight()/2));
		color_changed = false;
		color_selected = false;
		dragging_selector = false;
	}
	
	public ColorPicker(int x, int y, int w, int h, Window window, String name) {
		super(x, y, w, h, name);
		this.window = window;
		_texture = Assets.getTexture("color palette");
		picked_color_pos = new Vector2i(x+_texture.getWidth()/2, y+_texture.getHeight()/2);
		picked_color = new Color(_texture.getRGB(_texture.getWidth()/2, _texture.getHeight()/2));
		color_changed = false;
		color_selected = false;
		dragging_selector = false;
	}
	
	public ColorPicker(Window window) {
		super();
		this.window = window;
		dragging_selector = false;
	}
	
	@Override
	public void render(Graphics2D g) {
		g.drawImage(_texture, pos.x, pos.y, size.x, size.y, null);
		
		Color prev_color = g.getColor();
		g.setColor(picked_color);
		int cx = picked_color_pos.x-SELECTION_CIRCLE_RADIUS+1;
		int cy = picked_color_pos.y-SELECTION_CIRCLE_RADIUS+1;
		int s = 2*SELECTION_CIRCLE_RADIUS-2;
		g.fillOval(cx, cy, s, s);
		g.setColor(Color.black);
		g.drawOval(cx, cy, s, s);
		g.setColor(prev_color);
	}
	
	@Override
	public void onMousePressed(MouseEvent event) {
		super.onMousePressed(event);
		if (state == WidgetState.CLICKED)
			dragging_selector = true;
	}
	
	@Override
	public void onClick(int x, int y) {
		double x_scale = (double) _texture.getWidth()/size.x;
		double y_scale = (double) _texture.getHeight()/size.y;
		
		int rel_x = (int) Math.round((x-pos.x)*x_scale);
		int rel_y = (int) Math.round((y-pos.y)*y_scale);
		
		rel_x = (int) Utils.clamp(rel_x, 3, size.x-4);
		rel_y = (int) Utils.clamp(rel_y, 3, size.y-4);
		
		picked_color_pos = new Vector2i(pos.x+rel_x, pos.y+rel_y);
		picked_color = new Color(_texture.getRGB(rel_x, rel_y));
		color_changed = true;
		color_selected = true;
	}
	
	public boolean hasColorChanged() {
		boolean prev_color_changed = color_changed;
		color_changed = false;
		return prev_color_changed;
	}
	
	public void resetColor() {
		picked_color_pos = new Vector2i(pos.x+size.x/2, pos.y+size.y/2);
		picked_color = new Color(_texture.getRGB(_texture.getWidth()/2, _texture.getHeight()/2));
		color_changed = false;
		color_selected = false;
	}
	
	@Override
	public void onMouseEnter() {
		window.setCursor("crosshair");
	}

	@Override
	public void onMouseExit() {
		if (!dragging_selector)
			window.setCursor("default");
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		super.onMouseReleased(e);
		dragging_selector = false;
	}
	
	@Override
	public void onExternalClick() {
		enabled = false;
		window.setCursor("default");
	}
	
	@Override
	public void onMouseDragged(MouseEvent e) {
		super.onMouseDragged(e);
		if (dragging_selector)
			onClick(e.getX(), e.getY());
	}
	
	// ritorna il colore selezionato se esso è stato selezionato, altrimenti ritorna Color.BLACK
	public Color getPickedColor() { 
		return (color_selected)?picked_color:Color.BLACK; 
	}
	
	public boolean isColorSelected() { return color_selected; }
	
	// se il colore non è tra queli disponibili lo converte automaticamente in quello più vicino
	public void setPickedColor(Color color) {
		Vector2i closest_color_coords = new Vector2i(3,3); // coordinate del pixel con il colore più vicino a color
		double closest_color_diff = Math.pow(10,9); // somma dei quadrati delle differenze tra il colore richiesto e quello più vicino
		for (int y = 3; y < _texture.getHeight()-3; y++) {
			for (int x = 3; x < _texture.getWidth()-3; x++) {
				Color pix_color = new Color(_texture.getRGB(x, y));
				double pr = pix_color.getRed();
				double pg = pix_color.getGreen();
				double pb = pix_color.getBlue();
				
				double diff = Math.sqrt(Math.pow(pr-color.getRed(), 2) + Math.pow(pg-color.getGreen(), 2) + Math.pow(pb-color.getBlue(), 2));
				if (diff < closest_color_diff) {
					closest_color_coords.set(x, y);
					closest_color_diff = diff;
				}
			}
		}
		
		Vector2d scale = new Vector2d(size.x/_texture.getWidth(), size.y/_texture.getHeight());
		picked_color_pos = Vector2i.add(pos, Vector2i.mul(closest_color_coords, scale));
		picked_color = new Color(_texture.getRGB(closest_color_coords.x, closest_color_coords.y));
		color_selected = true;
	}
	
	@Override
	public void setPos(Vector2i pos) {
		Vector2i rel_picked_color_pos = Vector2i.sub(picked_color_pos, this.pos);
		super.setPos(pos);
		picked_color_pos = Vector2i.add(pos, rel_picked_color_pos);
	}
	
	@Override
	public Object getValue() {  		
		return (color_selected)?picked_color:Color.BLACK; 
	}
	
	// aggiunge l'informazione sul proprio valore nell'oggetto json passato
	public void addValueInfo(JSONObject obj) {
		JSONUtils.saveRGBColor(obj, value_name, (Color) getValue());
	}
	
	@Override
	public void setEnabled(boolean enabled) {
		super.setEnabled(enabled);
		if (!enabled)
			window.setCursor("default");
		else if (onWidget(Input.getMouseX(window), Input.getMouseY(window)))
			window.setCursor("crosshair");
	}
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		if (color_selected) {
			info.put("picked-color-red", picked_color.getRed());
			info.put("picked-color-green", picked_color.getGreen());
			info.put("picked-color-blue", picked_color.getBlue());
			
			info.put("picked-color-pos-x", picked_color_pos.getX());
			info.put("picked-color-pos-y", picked_color_pos.getY());
		}
			
		info.put("color-selected", color_selected);
		return info;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void loadJSONInfo(JSONObject info) {
		if (!info.containsKey("size-y"))
			info.put("size-y", info.get("size-x"));
		
		super.loadJSONInfo(info);
		
		_texture = Assets.getTexture("color palette");
		color_selected = (info.containsKey("color-selected"))?(boolean) info.get("color-selected"):false;
		picked_color_pos = new Vector2i(pos.x+_texture.getWidth()/2, pos.y+_texture.getHeight()/2);
		if (!color_selected)
			picked_color = Color.WHITE;
		else {
			if (info.containsKey("picked-color-red")) {
				int r = ((Long) info.get("picked-color-red")).intValue();
				int g = ((Long) info.get("picked-color-green")).intValue();
				int b = ((Long) info.get("picked-color-blue")).intValue();	
				picked_color = new Color(r, g, b);			
				color_selected = true;
			}
			else if (info.containsKey("picked-color-pos-x")) {
				int pcpx = ((Long) info.get("picked-color-pos-x")).intValue();
				int pcpy = ((Long) info.get("picked-color-pos-y")).intValue();
				picked_color_pos = new Vector2i(pcpx, pcpy);
				picked_color = new Color(_texture.getRGB(picked_color_pos.x, picked_color_pos.y));
			}
			else {				
				picked_color = new Color(_texture.getRGB(picked_color_pos.x, picked_color_pos.y));
				String error_msg = "ColorPicker with name %s was loaded with an already picked color, but no information "
						+ "about such color was specified!";
				System.err.println(String.format(error_msg, name));
			}
			
		}
		
	}
	
}
