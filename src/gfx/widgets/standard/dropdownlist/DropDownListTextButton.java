package gfx.widgets.standard.dropdownlist;

import java.awt.Color;
import java.awt.Graphics2D;

import gfx.widgets.standard.Text;
import window.Window;

public class DropDownListTextButton extends DropDownListButton {
	private static final double TEXT_SIDE_MARGIN = 0.1d; // in percentuale
	private static final double TEXT_WIDTH = 1-2*TEXT_SIDE_MARGIN; // ""
	private static final double TEXT_TOP_MARGIN = 0.1d;
	private static final double TEXT_HEIGHT = 1-2*TEXT_TOP_MARGIN;
	
	private Text text;
		
	public DropDownListTextButton(int x, int y, int w, int h, String name, Window window, String element, String entry_name) {
		super(x, y, w, h, name, window, entry_name);
		setText(element, window);
	}
	
	private void setText(String content, Window window) {
		int text_x = (int) Math.round(size.x*TEXT_SIDE_MARGIN);
		int text_y = (int) Math.round(size.y*TEXT_TOP_MARGIN);
		int text_w = (int) Math.round(size.x*TEXT_WIDTH);
		int text_h = (int) Math.round(size.y*TEXT_HEIGHT);
		
		text = Text.buildText(pos.x+text_x, pos.y+text_y, text_w, text_h, "text", content, window);
	}
	
	public String getContent() { return text.getContent(); }
	
	@Override
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		
		super.render(g);
		g.setColor(Color.WHITE);
		g.fillRect(pos.x, pos.y, size.x, size.y);
		super.renderOverlay(g);
		text.render(g);
		
		g.setColor(prev_color);
	}
		
	@Override
	public void setY(int y) {
		int text_rel_y = text.getY()-pos.y;
		pos.y = y;
		text.setY(pos.y+text_rel_y);
	}
	
	@Override
	public void setX(int x) {
		int text_rel_x = text.getX()-pos.x;
		pos.x = x;
		text.setX(pos.x+text_rel_x);
	}
	
	public boolean isSliding() { return sliding; }
	
}
