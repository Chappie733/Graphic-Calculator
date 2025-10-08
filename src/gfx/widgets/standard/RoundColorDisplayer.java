package gfx.widgets.standard;

import java.awt.Color;
import java.awt.Graphics2D;

import org.json.simple.JSONObject;

import gfx.widgets.Widget;
import utils.JSONUtils;

public class RoundColorDisplayer extends Widget {

	private Color color;
	
	// la x e la y sono quelle del margine in alto a sinistra
	public RoundColorDisplayer(int x, int y, int diameter, String name) {
		super(x, y, diameter, diameter, name);
		color = Color.BLACK;
	}
	
	public RoundColorDisplayer() { super(); }
	
	@Override
	public void render(Graphics2D g) {
		// di base con il colore (0,0,0,0) l'oggetto Graphics2D colora di nero, mentre 
		// in qualsiasi caso se alpha è 0 non voglio cambiare nessun pixel
		if (color.getAlpha() == 0)
			return;
		
		Color prev_color = g.getColor();
		g.setColor(color);
		g.fillOval(pos.x, pos.y, size.x, size.y);
		g.setColor(prev_color);
	}
	
	public void setColor(Color color) { this.color = color; }
	
	@Override
	protected void onMouseEnter() {}

	@Override
	protected void onMouseExit() {}

	@Override
	protected void onClick(int x, int y) {}

	@Override
	protected void onExternalClick() {}
	
	@Override
	public JSONObject getJSONInfo() {
		JSONObject obj = super.getJSONInfo();
		JSONUtils.saveRGBAColor(obj, "color", color);
		return obj;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		color = JSONUtils.getColor(info, "color");
	}
	
}
