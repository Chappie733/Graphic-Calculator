package gfx.widgets.composites;

import java.awt.Graphics2D;

import org.json.simple.JSONObject;

import gfx.widgets.standard.Text;
import math.primitives.Vector2i;
import window.Window;

public class TextButton extends ColorButton {
	private static final double HORIZONTAL_MARGIN = 0.1f;
	
	private Text text;
	
	public TextButton(int x, int y, int w, int h, String name, Window window, int priority, String content) {
		super(x, y, w, h, name, window, priority);
		prepareText(content, "Roboto Mono Light");
	}

	public TextButton(Window window) {
		super(window);
	}
	
	@Override
	public void render(Graphics2D g) {
		super.render(g);
		text.render(g);
	}
	
	private void prepareText(String content, String font) {
		int text_width = (int) (size.x*(1-2*HORIZONTAL_MARGIN));
		double vertical_perc_margin = 9/50d * Math.log(size.y*Math.pow(64d/21, 25/18d)/64d)/Math.log(64d/21);
		int text_height = (int) (size.y*(1-2*vertical_perc_margin));	
		text = Text.buildText(0, 0, text_width, text_height, name, content, font, window);
		text.setPriority(priority);
		text.setCenterPos(pos.x+size.x/2, (int) (pos.y+size.y*3d/5));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("content", text.getContent());
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		String font = (info.containsKey("font"))?(String) info.get("font"):"Roboto Mono Light";
		prepareText((String) info.get("content"), font);
	}
	
	@Override
	public void setPos(Vector2i pos) {
		super.setPos(pos);
		text.setCenterPos(pos.x+size.x/2, (int) (pos.y+size.y*3d/5));
	}
	
}
