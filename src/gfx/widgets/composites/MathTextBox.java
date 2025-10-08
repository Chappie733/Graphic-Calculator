package gfx.widgets.composites;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import org.json.simple.JSONObject;

import gfx.widgets.standard.MathDisplayer;
import gfx.widgets.standard.Scroller;
import gfx.widgets.standard.TextBox;
import math.primitives.Vector2i;
import utils.Assets;
import utils.RenderUtils;
import window.Window;

/*
 * Una TextBox dove si può scrivere e che converte il testo, se in linguaggio matematico LIME (ossia scritto nel linguaggio 
 * che LIME può parsare), in un'immagine LaTeX renderizzata nei bounds della textbox
 * */
public class MathTextBox extends TextBox {

	private MathDisplayer latex_displayer;
	private Scroller scroller;
	private int max_scroll_amt;
	
	public MathTextBox(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name, window);
		
		this.priority = priority;
		init(x, y, w, h, window);
	}
	
	public MathTextBox(Window window) {
		super(window);
	}
	
	// non uso pos.x, pos.y, size.x e size.y perché se più avanti dovrò scalare i widget in base alla risoluzione della finestra
	// potrei fare sì che le coordinate e la grandezza vengano già cambiato nel costruttore di Widget, e che quindi siano già alterate
	// quando viene chiamata init(), ma se poi i widgets usati da MathTextBox facessero lo stesso la trasformazione verrebbe applicata
	// due volte
	private void init(int x, int y, int w, int h, Window window) {
		int disp_h =  (int) (h*(1-2*vertical_perc_margin));
		int disp_w = w-2*HORIZONTAL_MARGIN;
		int vertical_margin = (int) (h*vertical_perc_margin);
		latex_displayer = new MathDisplayer(x+HORIZONTAL_MARGIN, y+vertical_margin, disp_w, disp_h, "math displayer", 0);
		latex_displayer.setCentered(false);
		
		// ottimalmente con le textures di default lo scroller dovrebbe tenere un rapporto w/h pari a 255/8
		int scroller_height = (int) (8*w/255d);
		scroller = new Scroller(x, y+h-scroller_height, w, scroller_height, "scroller", window, false); 
		scroller.setEnabled(false);
		this.max_scroll_amt = 0;
	}
	
	@Override
	public void render(Graphics2D g) {
		Font previous_font = g.getFont();
		Color previous_color = g.getColor();
		g.setFont(font);
		
		int marker_y = (int) (pos.y + size.y*vertical_perc_margin);
		int marker_height = (int) (size.y*(1-2*vertical_perc_margin));
		g.drawImage(Assets.getTexture(texture), pos.x, pos.y, size.x, size.y, null);						
		g.setColor(Color.BLACK);
		
		if (writing) {
			String drawn_text = text.substring(first_shown_character, last_shown_character);
			RenderUtils.drawString(g, drawn_text, pos.x+HORIZONTAL_MARGIN, marker_y, font);
		} else {
			g.setFont(previous_font);
			latex_displayer.render(g);
			if (scroller.isEnabled())
				scroller.render(g);
			return;
		}
		
		if (isBlinkActive()) {
			int text_width = g.getFontMetrics().stringWidth(text.substring(0, selected_char_idx-first_shown_character));
			g.fillRect(pos.x + text_width + (int) HORIZONTAL_MARGIN, marker_y, 5, marker_height);
		}
		
		g.setFont(previous_font);
		g.setColor(previous_color);
	}
	
	@Override
	public void onMousePressed(MouseEvent e) {
		if (!writing && scroller.isEnabled())
			scroller.onMousePressed(e);
		
		if (!scroller.onWidget(e.getX(), e.getY()) || writing)
			super.onMousePressed(e);
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		if (!writing && scroller.isEnabled())
			scroller.onMouseReleased(e);
		
		if (!scroller.onWidget(e.getX(), e.getY()) || writing)
			super.onMouseReleased(e);
	}
	
	@Override
	public void onMouseMoved(MouseEvent e) {
		if (!writing && scroller.isEnabled())
			scroller.onMouseMoved(e);
		
		if (!scroller.onWidget(e.getX(), e.getY()) || writing)
			super.onMouseMoved(e);
	}
	
	@Override
	public void onMouseDragged(MouseEvent e) {
		if (!writing && scroller.isEnabled()) {
			scroller.onMouseDragged(e);
			
			if (scroller.isSliding()) {
				// offset da applicare all'icona con la formula LaTeX
				int icon_xoffset = (int) (-max_scroll_amt*scroller.getSlidePercentage());
				latex_displayer.setIconXOffset(icon_xoffset);
				// {Imposta l'offset di -max_scroll_amt * scroller.getSlidePercentage() alla formula in MathDisplayer}
			}

		}
		
		if (!scroller.onWidget(e.getX(), e.getY()) || writing)
			super.onMouseDragged(e);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("latex-text", latex_displayer.getLaTeXText());
		return info;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		init(pos.x, pos.y, size.x, size.y, window); // da cambiare in futuro, quando devo mettere il resizing della finestra
		
		String latex_text = (info.containsKey("latex-text"))?(String) info.get("latex-text"):"";
		latex_displayer.setLaTeXText(latex_text);
	}
	
	public void setLaTeXText(String LaTeX_text) {
		latex_displayer.setLaTeXText(LaTeX_text);
		
		// ammontare di offset massimo della formula sulla x se lo slider è tirato tutto a destra
		max_scroll_amt = latex_displayer.getIconWidth()-latex_displayer.getWidth();
		scroller.setEnabled(max_scroll_amt > 0);
	}	
	
	@Override
	public void setPos(Vector2i pos) {
		Vector2i rel_scroller_dist = Vector2i.sub(scroller.getPos(), pos);
		super.setPos(pos);
		scroller.setPos(Vector2i.add(pos, rel_scroller_dist)); // mantengo la stessa posizione relativa tra pos e lo scroller
		
		int vertical_margin = (int) (size.y*vertical_perc_margin);
		latex_displayer.setPos(new Vector2i(pos.x+HORIZONTAL_MARGIN, pos.y+vertical_margin));
	}
	
	@Override
	public void setX(int x) {
		int rel_scroller_x_dist = scroller.getX() - pos.x;
		super.setX(x);
		scroller.setX(pos.x+rel_scroller_x_dist);
		latex_displayer.setX(x+HORIZONTAL_MARGIN);
	}
	
	@Override
	public void setY(int y) {
		int rel_scroller_y_dist = scroller.getY() - pos.y;
		super.setY(y);
		scroller.setY(pos.y+rel_scroller_y_dist);
		
		int vertical_margin = (int) (size.y*vertical_perc_margin);
		latex_displayer.setY(y+vertical_margin);
	}
	
	public String getLaTeXText() { return latex_displayer.getLaTeXText(); }
	
}
