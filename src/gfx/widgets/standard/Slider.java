package gfx.widgets.standard;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import org.json.simple.JSONObject;

import gfx.widgets.ValueWidget;
import utils.Assets;
import utils.Utils;
import window.Window;

public class Slider extends ValueWidget {
	private static final Color SLIDER_COLOR = new Color(151, 151, 151);
	
	protected double val;
	private Window window;
	private BufferedImage[] button_textures;
	protected BufferedImage handle_texture;
	protected boolean dragging_handle;
	
	// se lo slidere può assumere solo valori discreti (interi)
	protected boolean discrete;
	protected boolean selection_trigger; // trigger per quando il valore viene selezionato
	
	protected double min_val, max_val;

	public Slider(Window window) {
		super();
		this.window = window;
		button_textures = Assets.getTextures("slider extremes");
		handle_texture = Assets.getTexture("slider handle");
		val = 0.5;
		min_val = 0;
		max_val = 1;
		dragging_handle = false;
		discrete = false;
		selection_trigger = false;
	}
	
	@Override
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		double sy = size.y/42f; 
		int scaled_w = (int) Math.round(23*sy); // altezza del "pulsante" di margine
		int scaled_h = (int) Math.round(41*sy); // lunghezza del "pulsante" di margine
		g.setColor(SLIDER_COLOR);
		
		// BARRA SU CUI SCORRE LO SLIDER
		int y_slider_start = (int) (pos.y+Math.round(17*sy)); 
		g.fillRect(pos.x+scaled_w, y_slider_start, size.x-2*scaled_w, (int) Math.round(7*sy));
		
		// MARKER DEL VALORE IMPOSTATO SULLO SLIDER
		int slide_area_x = pos.x + scaled_w;
		int slide_area_length = (size.x-2*scaled_w);
		int marker_x = slide_area_x + (int) Math.round(slide_area_length*val); // x della monopola dello slider
		if (discrete) {
			double unit_size = slide_area_length/(max_val-min_val);
			int k = (int) Math.round(val*slide_area_length/unit_size);
			marker_x = slide_area_x + (int) Math.round(k*unit_size);
		}
			
			
		int marker_diam = (int) Math.round(20*sy); // diametro della monopola dello slider
		int mid_slider_y = pos.y+size.y/2;
		g.drawImage(handle_texture, marker_x-marker_diam/2, mid_slider_y-marker_diam/2, marker_diam, marker_diam, null);

		// PULSANTI AGLI ESTREMI DESTRA E SINSITRA 
		g.drawImage(button_textures[0], pos.x, pos.y, scaled_w, scaled_h, null); // immagine estremo sinistra
		g.drawImage(button_textures[1], pos.x+size.x-scaled_w, pos.y, scaled_w, scaled_h, null); // immagine estremo destra
		
		g.setColor(prev_color);
	}
	
	@Override
	protected void onMouseEnter() {
		window.setCursor("interaction");
	}

	@Override
	protected void onMouseExit() {
		window.setCursor("default");
	}
	
	@Override
	public void onMouseDragged(MouseEvent event) {
		super.onMouseDragged(event);
		int mx = event.getX(); int my = event.getY();
		if (onWidget(mx, my) || dragging_handle)
			onClick(mx, my);
	}

	@Override
	public void onMousePressed(MouseEvent event) {
		super.onMousePressed(event);
		int mx = event.getX(), my = event.getY();
		if (onWidget(mx, my))
			onClick(mx, my);
	}
	
	@Override
	protected void onClick(int x, int y) {		
		int scaled_w = Math.round(23*size.y/42f); // lunghezza del "pulsante" a sinistra
		int x_fixed = (int) Utils.clamp(x, pos.x+scaled_w, pos.x+size.x-scaled_w); // x nei margini dello slider
		int slide_area_width = (size.x-2*scaled_w);
		val = (double) (x_fixed-(pos.x+scaled_w))/slide_area_width;
		dragging_handle = true;
		selection_trigger = true;
	}
	
	@Override
	public void onMouseReleased(MouseEvent event) {
		super.onMouseReleased(event);
		if (dragging_handle)
			dragging_handle = false;
	}
	
	// va sovrascritta perché voglio che venga contato un click solamente se è sopra la sezione dove si può selezionare il valore
	// dello slider
	@Override
	public boolean onWidget(int x, int y) {
		int rel_x = x-pos.x;
		int rel_y = y-pos.y;		
		boolean y_on_widget = rel_y >= 13*size.y/42f && rel_y <= 28*size.y/42f;
		boolean x_on_widget = rel_x >= 23*size.y/42f && rel_x <= size.x-23*size.y/42f;
		return x_on_widget && y_on_widget;
	}
	
	public void setValue(double val) { 
		// il valore deve essere in percentuale
		this.val = Utils.clamp((val-min_val)/(max_val-min_val), 0, 1);
	}
	
	public boolean hasValueChanged() { 
		boolean prev_value_trigger = selection_trigger;
		selection_trigger = false;
		return prev_value_trigger;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("value", val);
		info.put("min-val", min_val); 
		info.put("max-val", max_val);
		info.put("discrete", discrete);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		if (info.containsKey("discrete"))
			discrete = (boolean) info.get("discrete");
		
		min_val = (info.containsKey("min-val"))?((Long) info.get("min-val")).doubleValue():0;
		max_val = (info.containsKey("max-val"))?((Long) info.get("max-val")).doubleValue():1;
		if (info.containsKey("value")) {
			val = (Long) info.get("value");
			val = (val - min_val)/(max_val-min_val);
		}
	}

	public double getSelectedValue() { 
		double value = min_val+val*(max_val-min_val);
		return (discrete)?(int) Math.round(value):value; 
	}
	
	@Override
	public Object getValue() { return getSelectedValue(); }
	
	@Override
	protected void onExternalClick() {}

}
