package gfx.widgets.standard.dropdownlist;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import gfx.widgets.WidgetState;
import gfx.widgets.composites.ColorButton;
import gfx.widgets.standard.Image;
import math.primitives.Vector2i;
import utils.Assets;
import utils.JSONUtils;
import utils.Utils;
import window.Window;

public class DropDownImageList extends DropDownList {

	public DropDownImageList(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name, window, priority);
	}
	
	public DropDownImageList(Window window) { super(window); }

	// imposta le entrate della textbox a seconda delle immagini passate
	@Override
	public void setEntries(String[] texture_entries, String entry_names[]) {
		entry_buttons.clear();
		elements_icons.clear();
		// per ogni texture 
		for (int idx = 0; idx < texture_entries.length; idx++) {
			String entry = entry_names[idx];
			String texture_name = texture_entries[idx];
				
			String button_name = "entry button " + String.valueOf(idx);
			DropDownListButton button = new DropDownListImageButton(pos.x, pos.y+size.y/4, 
																    size.x, size.y*3/4, button_name, 
																    window, texture_name, entry);
			entry_buttons.add(button);
			int rel_img_x = (int) Math.round(size.x*MARGIN_X);
			int rel_img_y = (int) Math.round(size.y*MARGIN_Y);
			int desired_img_w = (int) Math.round(rel_state_marker_x - size.x*MARGIN_X*1.5d);
			int desired_img_h = size.y-rel_img_y*2;
			BufferedImage texture = Assets.getTexture(texture_name);
			Vector2i img_size = Utils.scaleWithProportions(texture.getWidth(), texture.getHeight(), desired_img_w, desired_img_h);
			
			
			Image entry_img = new Image(pos.x+rel_img_x, pos.y+rel_img_y, 
											 img_size.x, img_size.y, 
											 texture_name, entry);
			elements_icons.add(entry_img);
		}
	}
	
	@Override
	public void render(Graphics2D g) {
		super.render(g);
		
		WidgetState main_button_state = main_button.getState();
		if (main_button_state == WidgetState.HOVERED || main_button_state == WidgetState.CLICKED) {
 			g.setColor((main_button_state == WidgetState.HOVERED)?ColorButton.HOVER_OVERLAY:ColorButton.CLICK_OVERLAY);
 			Image element_icon = (Image) elements_icons.get(0);
 			g.fillRect(element_icon.getX(), element_icon.getY(), element_icon.getWidth(), element_icon.getHeight());
		}
	}

	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		JSONArray entry_textures_jarr = (JSONArray) info.get("entries-textures");
		String[] entry_textures = new String[entry_textures_jarr.size()]; // come entry_textures_jarr ma sotto forma di String[]
		JSONUtils.toList(entry_textures_jarr).toArray(entry_textures); 
		
		JSONArray entry_names_jarr = (JSONArray) info.get("entries-names");
		String[] entry_names = new String[entry_names_jarr.size()];
		JSONUtils.toList(entry_names_jarr).toArray(entry_names);
		
		setEntries(entry_textures, entry_names);
	}
	
}
