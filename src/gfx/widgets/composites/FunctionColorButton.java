package gfx.widgets.composites;

import java.awt.Color;
import java.awt.Graphics2D;

import org.json.simple.JSONObject;

import gfx.widgets.WidgetState;
import math.primitives.Vector2d;
import math.primitives.Vector2i;
import window.Window;

public class FunctionColorButton extends ColorButton {
	
	public FunctionColorButton(int x, int y, int d, String name, Window window, int priority) {
		super(x, y, d, d, name, window, priority);
	}
	
	public FunctionColorButton(Window window) { 
		super(window); 
	}
	
	@Override
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		g.setColor(border_color);
		g.drawArc(pos.x, pos.y, size.x, size.y, 180, 180);
		g.setColor(color);
		g.fillArc(pos.x+1, pos.y+1, size.x-2, size.y-2, 180, 180);
		if (state == WidgetState.HOVERED) {
			g.setColor(HOVER_OVERLAY);
			g.fillArc(pos.x+1, pos.y+1, size.x-2, size.y-2, 180, 180);
		}
		else if (state == WidgetState.CLICKED) {
			g.setColor(CLICK_OVERLAY);
			g.fillArc(pos.x+1, pos.y+1, size.x-2, size.y-2, 180, 180);		
		}
		g.setColor(prev_color);
	}
	
	@Override
	public boolean onWidget(int x, int y) {
		Vector2i given_pos = new Vector2i(x,y);
		Vector2d circle_origin_pos = Vector2d.add(Vector2d.div(size, 2), pos);
		return Vector2d.dist(circle_origin_pos, given_pos) < size.x/2 && y >= pos.y+size.y/2;
	}

	public void setColor(Color color) { this.color = color; }
	public Color getColor() { return color; }
	
	@SuppressWarnings("unchecked")
	@Override
	public void loadJSONInfo(JSONObject info) {
		// assicurati che la grandezza sulla y sia la stessa della grandezza sulla x
		if (!info.containsKey("size-y"))
			info.put("size-y", info.get("size-x"));
		super.loadJSONInfo(info);
	}
	
}
