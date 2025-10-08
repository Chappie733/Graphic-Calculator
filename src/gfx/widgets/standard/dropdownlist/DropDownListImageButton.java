package gfx.widgets.standard.dropdownlist;

import java.awt.Graphics2D;

import utils.Assets;
import window.Window;

public class DropDownListImageButton extends DropDownListButton {

	private String texture_name;
	private String entry_name;
	
	public DropDownListImageButton(int x, int y, int w, int h, String name, Window window, 
			String texture_name, String entry_name) {
		super(x, y, w, h, name, window, entry_name);
		this.texture_name = texture_name;
		this.entry_name = entry_name;
	}
	
	public void render(Graphics2D g) {
		super.render(g);
		g.drawImage(Assets.getTexture(texture_name), pos.x, pos.y, size.x, size.y, null);
		super.renderOverlay(g);
	}
	
	public String getEntryName() { return entry_name; }
	
}
