package gfx.widgets.standard;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

import org.json.simple.JSONObject;

import gfx.widgets.Widget;
import utils.RenderUtils;
import window.Window;

public class Text extends Widget {
	/* modalità con le qualisi fa stare il testo in un certo spazio, con FIT si trova la grandezza che permette
	 * a tutto il testo di stare in una regione, con TRIM si taglia il testo sull'asse X facendone vedere solo una parte per
	 * farlo stare
	*/
	public static final int FIT = 0,
							TRIM_LENGTH = 1;
	
	private String content;
	private Font font;
	private Color color;
	
	private Text(int x, int y, int w, int h, String name, String font, String content, Color color) {
		super(x, y, w, h, name);
		this.font = RenderUtils.getFont(font, Font.PLAIN, h);
		this.content = content;
		this.color = color;
	}
	
	private Text(int x, int y, int w, int h, String name, String font, String content) {
		super(x, y, w, h, name);
		this.font = RenderUtils.getFont(font, Font.PLAIN, h);
		this.content = content;
		color = Color.BLACK;
	}
	
	private Text(int x, int y, int w, int h, String name, String content) {
		super(x, y, w, h, name);
		this.content = content;
		font = RenderUtils.getFont("Roboto Mono Light", Font.PLAIN, h);
		color = Color.BLACK;
	}
	
	public Text() { super(); }
	
	@Override
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		g.setColor(color);
		RenderUtils.drawString(g, content, pos.x, pos.y, font);
		g.setColor(prev_color);
	}

	public void setContent(String content) { this.content = content; }
	public String getContent() { return content; }

	
	public void setCenterPos(int x, int y) {
		pos.x = x - size.x/2;
		pos.y = y - size.y/2;
	}
	
	@Override
	protected void onMouseEnter() {}
	@Override
	protected void onMouseExit() {}
	@Override
	protected void onClick(int x, int y) {}
	@Override
	protected void onExternalClick() {}

	/**
	 * Ritorna un oggetto di testo con il dato nome e contenuto che occupa al massimo uno spazio interno al rettangolo
	 * dato dal vertice in alto a sinistra (x,y) e dalla grandezza (w,h)
 	  */
	public static Text buildText(int x, int y, int w, int h, String name, String content, Window window) {
		int curr_height = 1, curr_width = -1;
		while (curr_height < h && curr_width < w) {	
			Font curr_font = RenderUtils.getFont("Roboto Mono Light", Font.PLAIN, curr_height);
			curr_width = RenderUtils.getRenderWidth(content, curr_font, window.getDrawGraphics());
			curr_height++;
		}

		return new Text(x, y, curr_width, curr_height, name, content);
	}
	
	public static Text buildText(int x, int y, int w, int h, String name, String content, String font, Window window) {
		int curr_height = 0, curr_width = -1;
		while (curr_height < h && curr_width < w) {			
			curr_height++;
			Font curr_font = RenderUtils.getFont(font, Font.PLAIN, curr_height);
			curr_width = RenderUtils.getRenderWidth(content, curr_font, window.getDrawGraphics());
		}		
		
		return new Text(x, y, curr_width, curr_height, name, font, content);
	}
	
	public static Text buildText(int x, int y, int w, int h, String name, String content, String font, Color color, Window window) {
		int curr_height = 1, curr_width = -1;
		while (curr_height < h && curr_width < w) {			
			Font curr_font = RenderUtils.getFont(font, Font.PLAIN, curr_height);
			curr_width = RenderUtils.getRenderWidth(content, curr_font, window.getDrawGraphics());
			curr_height++;
		}
				
		return new Text(x, y, curr_width, curr_height, name, font, content, color);
	}
	
	public Font getFont() { return font; }
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("content", content);
		info.put("font", font.getName());
		info.put("color-red", color.getRed());
		info.put("color-green", color.getGreen());
		info.put("color-blue", color.getBlue());
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		content = (String) info.get("content");
		String font_name = (info.containsKey("font"))?(String)info.get("font"):"Roboto Mono Light";
		font = RenderUtils.getFont(font_name, Font.PLAIN, size.y);
		if (info.containsKey("color-red")) {
			int red = ((Long) info.get("color-red")).intValue();
			int green = ((Long) info.get("color-green")).intValue();
			int blue = ((Long) info.get("color-blue")).intValue();
			color = new Color(red, green, blue);
		}
	}
	
}
