package gfx.widgets.composites;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import org.json.simple.JSONObject;

import gfx.widgets.standard.Slider;
import utils.Assets;
import utils.Utils;
import window.Window;

public class OpacitySelector extends Slider {
	
	private BufferedImage background_texture;
	
	public OpacitySelector(Window window) { 
		super(window); 
		background_texture = Assets.getTexture("opacity selector");
		handle_texture = Assets.getTexture("opacity selector marker");
		max_val = 255;
		min_val = 0;
		discrete = true;
	}
	
	@Override
	public void render(Graphics2D g) {
		g.drawImage(background_texture, pos.x, pos.y, size.x, size.y, null);
		// DISEGNA IL MARKER
		int marker_h = (int) Math.round(size.y*0.8666d);
		double marker_w = marker_h*0.692307d;
		int marker_x = (int) Math.round(val*size.x - marker_w/2);
		marker_x =(int)  Utils.clamp(marker_x, 0, size.x-marker_w);
		int marker_y = (int) Math.round(size.y/15d);
		
		g.drawImage(handle_texture, pos.x+marker_x, pos.y+marker_y, (int) Math.round(marker_w), marker_h, null);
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
		val = (double) (x-pos.x)/size.x;
		val = Utils.clamp(val, 0, 1);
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
		boolean x_on_widget = (x > pos.x && x < pos.x+size.x);
		boolean y_on_widget = (y > pos.y && y < pos.y+size.y);
		return x_on_widget && y_on_widget;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("value", val);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);		
		max_val = 255;
		min_val = 0;
		if (info.containsKey("value")) {
			val = (Long) info.get("value");
			val = Utils.clamp(val/255d, 0, 255);
		}
	}
	
}
