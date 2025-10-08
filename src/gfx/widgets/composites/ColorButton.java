package gfx.widgets.composites;

import java.awt.Color;
import java.awt.Graphics2D;

import org.json.simple.JSONObject;

import gfx.widgets.WidgetState;
import gfx.widgets.standard.Button;
import utils.Assets;
import window.Window;

public class ColorButton extends Button {
	public static final Color HOVER_OVERLAY = new Color(0,0,0,40);
	public static final Color CLICK_OVERLAY = new Color(0,0,0,80);
	private static final double MARGINS_SMOOTHNESS = 0.1;
	private static final double MARGIN_SIZE = 0.1;
	
	protected Color color;
	protected Color border_color;
	
	public ColorButton(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name, window, priority);
		color = Color.WHITE;
		border_color = Assets.getColor("hovered");
	}
	
	public ColorButton(Window window) { 
		super(window); 
		color = Color.WHITE;
		border_color = Assets.getColor("hovered");
	}
	
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		g.setColor(border_color);
		int xt = (int) Math.round(pos.x+size.x*MARGINS_SMOOTHNESS); // x del vertice in alto a sinistra della regione rettangolare
		int wt = (int) Math.round(size.x*(1-2*MARGINS_SMOOTHNESS)); // lunghezza della regione rettangole
		int i_size_y = (int) (size.y*(1-2*MARGIN_SIZE)); // internal size y, altezza y dentro al pulsante
		
		// regione rettangolare interna
		g.fillRect(xt, pos.y, wt, size.y);
		g.setColor(color);
		g.fillRect(xt, pos.y+(int) (size.y*MARGIN_SIZE), wt, i_size_y); 
		
		if (state == WidgetState.HOVERED) {
			g.setColor(HOVER_OVERLAY);
			g.fillRect(xt, pos.y+(int) (size.y*MARGIN_SIZE), wt, i_size_y);
		} 
		else if (state == WidgetState.CLICKED) {
			g.setColor(CLICK_OVERLAY);
			g.fillRect(xt, pos.y+(int) (size.y*MARGIN_SIZE), wt, i_size_y);
		}
			
		int arc_radius = (int) (size.x*MARGINS_SMOOTHNESS);
		int margin_width = (int) Math.round(size.y*MARGIN_SIZE);
		for (int y = 0; y < 2; y++) {
			for (int x = 1; x >= 0; x--) {
				// bordo nell'angolo
				int start_angle = (y*2-1)*(x-1)*90 + 270*y;
				int arc_x = (int) (pos.x + wt*x);
				int arc_y = (int) (pos.y + y*(size.y-2*arc_radius));
				g.setColor(border_color);
				g.fillArc(arc_x, arc_y, 2*arc_radius, 2*arc_radius, start_angle, 90);
				
				// "internal - {arc x/y/radius}", qui disegno la parte colorata ai margini
				int i_arc_x = arc_x+margin_width;
				int i_arc_y = arc_y+margin_width;
				int i_arc_r = arc_radius-margin_width;
				g.setColor(color);
				g.fillArc(i_arc_x, i_arc_y, 2*i_arc_r, 2*(arc_radius-margin_width), start_angle, 90);
				
				if (state == WidgetState.HOVERED) {
					g.setColor(HOVER_OVERLAY);
					g.fillArc(i_arc_x, i_arc_y, 2*i_arc_r, 2*(arc_radius-margin_width), start_angle, 90);
				}
				else if (state == WidgetState.CLICKED) {
					g.setColor(CLICK_OVERLAY);
					g.fillArc(i_arc_x, i_arc_y, 2*i_arc_r, 2*(arc_radius-margin_width), start_angle, 90);
				}
			}
		}
		
		g.setColor(border_color);
		g.fillRect(pos.x, pos.y+margin_width, margin_width, i_size_y);
		
		int wtt = size.x-margin_width;
		g.fillRect(pos.x+wtt, pos.y+(int) (size.y*MARGINS_SMOOTHNESS), margin_width, i_size_y);
		
		
		g.setColor(color);
		g.fillRect(pos.x+margin_width, pos.y+margin_width, arc_radius-margin_width, i_size_y);
		g.fillRect(pos.x+size.x-arc_radius, pos.y+margin_width, arc_radius-margin_width, i_size_y);
		
		if (state == WidgetState.HOVERED) {
			g.setColor(HOVER_OVERLAY);
			g.fillRect(pos.x+margin_width, pos.y+margin_width, arc_radius-margin_width, i_size_y);
			g.fillRect(pos.x+size.x-arc_radius, pos.y+margin_width, arc_radius-margin_width, i_size_y);
		}
		else if (state == WidgetState.CLICKED) {
			g.setColor(CLICK_OVERLAY);
			g.fillRect(pos.x+margin_width, pos.y+margin_width, arc_radius-margin_width, i_size_y);
			g.fillRect(pos.x+size.x-arc_radius, pos.y+margin_width, arc_radius-margin_width, i_size_y);			
		}
		
		g.setColor(prev_color);
	}
	
	public void setColor(Color color) { this.color = color; }
	public Color getColor() { return color; }
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("color-red", color.getRed());
		info.put("color-green", color.getGreen());
		info.put("color-blue", color.getBlue());
		return info;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		if (info.containsKey("color-red")) {
			int r = ((Long) info.get("color-red")).intValue();
			int g = ((Long) info.get("color-green")).intValue();
			int b = ((Long) info.get("color-blue")).intValue();
			color = new Color(r, g, b);
		}
		else
			color = Color.WHITE;
	}
	
}
