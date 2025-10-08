package gfx.widgets.standard;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import org.json.simple.JSONObject;

import gfx.widgets.KeyInput;
import gfx.widgets.ValueWidget;
import gfx.widgets.WidgetState;
import utils.ArrayUtils;
import utils.Assets;
import utils.RenderUtils;
import window.Window;

/*
 * Classe che definisce una TextBox normale, si occupa di
 * 		- capire quando l'utente seleziona la textbox per scriverci e quando vi esce
 * 		- filtrare i caratteri scritti dall'utente, applicare canc e backspace
 * 		- disegnare il testo scritto e permettere di muoversi con le frecce tra i caratteri
 * 		- agire come uno "slider" quando il testo supera la lunghezza massima visualizzabile,
 * 			mostrando solo parte del testo
 * 
 * */
public class TextBox extends ValueWidget implements KeyInput {
	protected static final double BLINK_TIME = 0.5f; // tempo di lampeggio del cursore quando è selezionata la textbox
	protected static final int HORIZONTAL_MARGIN = 15;
	protected static final char[] math_characters = {'+', '-', '*', '/', '.', '^', '(', ')', '=', ','};
	
	protected Window window;
	protected String text;
	// il testo precedente all'ultimo confermato, utilizzato per capire se sono stati fatti cambiamenti alla textbox oppure no,
	// e quindi se si dovrebbe salvare un'azione per permettere gli undo/redo
	protected String previous_text; 
	protected int selected_char_idx; // indice del carattere selezionato
	protected int first_shown_character; // indice del carattere più a sinistra mostrato
	protected int last_shown_character; // indice del carattere più a destra mostrato
	
	protected long selection_time; // momento in cui la TextBox è stata selezionata
	protected Font font;
	
	// se in un modo o nell'altro il contenuto della textbox è stato confermato smettendo di scriverci sopra
	protected boolean writing;
	protected boolean content_confirmed;
	protected boolean editable;
	
	// massima lunghezza del testo inserito
	protected int max_length;
	protected String texture;
	
	// margine sopra e sotto al testo in percentuale rispetto all'altezza della textbox
	protected double vertical_perc_margin;
	protected boolean numeric;
	
	public TextBox(int x, int y, int w, int h, String name, Window window) {
		super(x, y, w, Math.max(h, 20), name);
		this.window = window;
		writing = false;
		text = "";
		previous_text = "";
		texture = "textbox";
		editable = true;
		// margine sopra e sotto al testo in percentuale rispetto all'altezza della textbox
		vertical_perc_margin = 9/50d * Math.log(h*Math.pow(64d/21, 25/18d)/64d)/Math.log(64d/21);
		font = RenderUtils.getFont("Roboto Mono Light", Font.PLAIN, (int) (h*(1-2*vertical_perc_margin)));
		selected_char_idx = 0;
		first_shown_character = 0;
		content_confirmed = false;
		numeric = false;
		max_length = Integer.MAX_VALUE;
	}
	
	public TextBox(Window window) { 
		super(); 
		this.window = window;
	}
	
	@Override
	public void render(Graphics2D g) {
		Font previous_font = g.getFont();
		Color previous_color = g.getColor();
		g.setFont(font);
		
		int marker_y = (int) (pos.y + size.y*vertical_perc_margin);
		int marker_height = (int) (size.y*(1-2*vertical_perc_margin));
		g.drawImage(Assets.getTexture(texture), pos.x, pos.y, size.x, size.y, null);
		
		String drawn_text = text.substring(first_shown_character, last_shown_character);
		g.setColor(Color.black);
		RenderUtils.drawString(g, drawn_text, pos.x+HORIZONTAL_MARGIN, marker_y, font);
		
		if (!writing) {
			g.setFont(previous_font);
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
	public void onMouseMoved(MouseEvent e) {
		super.onMouseMoved(e);
		if (state == WidgetState.HOVERED || state == WidgetState.CLICKED)
			window.setCursor("writing");
	}
	
	@Override
	protected void onMouseEnter() {
		window.setCursor("writing");
	}

	@Override
	protected void onMouseExit() {
		window.setCursor("default");
	}

	@Override
	protected void onClick(int x, int y) {
		previous_text = text;
		writing = editable;
		selection_time = System.nanoTime();
		
		// selezione carattere dove è stato clickato il mouse
		int x_offset = x - (pos.x + HORIZONTAL_MARGIN);
		int idx;
		for (idx = first_shown_character; idx < last_shown_character; idx++) {
			String sub_text = text.substring(first_shown_character, idx);
			int render_width = RenderUtils.getRenderWidth(sub_text, font, window.getDrawGraphics());
			if (render_width > x_offset)
				break;
		}
		selected_char_idx = idx;
	}
	
	@Override
	protected void onExternalClick() {
		if (writing)
			confirmContent();
	}
	
	@Override
	public void onKeyPressed(KeyEvent e) {
		if (!writing)
			return;
		
		int key_code = e.getKeyCode();
		
		if (key_code == 39) { // freccia a destra
			if (selected_char_idx == last_shown_character && last_shown_character != text.length()) {
				first_shown_character++;
				calculateLastCharacterIndex();
			}
			selected_char_idx = Math.min(selected_char_idx+1, text.length());
		}
		else if (key_code == 37) { // freccia a sinistra
			if (selected_char_idx == first_shown_character && first_shown_character > 0) {
				first_shown_character--;
				calculateLastCharacterIndex();
			}
			selected_char_idx = Math.max(0, selected_char_idx-1);
		}
			
		if (key_code == 127 && text.length() > selected_char_idx)
			onCancPressed();
		else if (key_code == 8 && selected_char_idx > 0) // backspace
			onBackSpacePressed();
	}
	
	protected void confirmContent() {
		content_confirmed = editable;
		writing = false;		
	}
	
	@Override
	public void onKeyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ENTER && writing)
			confirmContent();
	}
	
	public void onKeyTyped(KeyEvent e) {
		if (writing && isCharacterAllowed(e.getKeyChar()) && text.length() < max_length) {
			text = text.substring(0, selected_char_idx) + e.getKeyChar() + text.substring(selected_char_idx, text.length());
			selected_char_idx++;
			
			// controllo se il testo uscirebbe dai bounds della textbox
			String displayed_text = text.substring(first_shown_character, selected_char_idx);
			int text_width = RenderUtils.getRenderWidth(displayed_text, font, window.getDrawGraphics());
			int max_text_width = size.x - 2*HORIZONTAL_MARGIN;
			if (text_width > max_text_width)
				first_shown_character++;
			calculateLastCharacterIndex();
		}
	}
	
	public boolean isContentConfirmed() {
		boolean prev_content_confirmed = content_confirmed;
		content_confirmed = false;
		return prev_content_confirmed;
	}
	
	// calcola l'indice dell'ultimo carattere visualizzato
	private void calculateLastCharacterIndex() {
		int idx;
		int max_render_width = size.x - 2*HORIZONTAL_MARGIN;
		for (idx = first_shown_character; idx < text.length(); idx++) {
			String text_portion = text.substring(first_shown_character, idx);
			int render_width = RenderUtils.getRenderWidth(text_portion, font, window.getDrawGraphics());
			int marker_offset = RenderUtils.getMaxAdvance(font, window.getDrawGraphics());
			if (render_width + marker_offset > max_render_width)
				break;
		}
		last_shown_character = idx;
	}
	
	private void onCancPressed() {
		text = text.substring(0, selected_char_idx) + text.substring(selected_char_idx+1);
		calculateLastCharacterIndex();
	}
	
	private void onBackSpacePressed() {
		text = text.substring(0, selected_char_idx-1) + text.substring(selected_char_idx);
		selected_char_idx--;
		first_shown_character = Math.max(0, first_shown_character-1);
		calculateLastCharacterIndex();
	}
	
	private boolean isCharacterAllowed(char ch) {
		int ascii_val = (int) ch;
		
		if (numeric)
			return ascii_val >= 48 && ascii_val <= 57;
		
		// lettere dell'alfabeto + parentesi quadrate e graffe
		if (ascii_val >= 65 && ascii_val <= 125)
			return ascii_val != 92 && ascii_val != 95 && ascii_val != 96 && ascii_val != 124; // 92 è '\', 95 è '_', 96 è ', 124 è '|'
		
		// numeri da 1 a 10
		if (ascii_val >= 48 && ascii_val <= 57)
			return true;
		
		return ArrayUtils.contains(math_characters, ch) || ascii_val == 32; // 32 è lo spazio
	}
	
	// ritorna se il marker del testo è attivo usando una funzione che oscilla tra 0 e 1 in base al tempo
	protected boolean isBlinkActive() {
		double dt = ((System.nanoTime() - selection_time) * Math.pow(10, -9));
		double f = Math.pow(Math.cos(Math.PI*(dt - BLINK_TIME/2)), 2);
		return Math.round(f) == 1;
	}
	
	public String getText() { return text; }
	public String getPreviousText() { return previous_text; }
	
	@Override
	public Object getValue() { return text; }
	
	public void setText(String text) {
		previous_text = text;
		this.text = text;
		first_shown_character = 0;
		calculateLastCharacterIndex();
	}

	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("text", text);
		info.put("max-length", max_length);
		info.put("texture", texture);
		info.put("numeric", numeric);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		vertical_perc_margin = 9/50d * Math.log(size.y*Math.pow(64d/21, 25/18d)/64d)/Math.log(64d/21);
		text = (info.containsKey("text"))?(String) info.get("text"):"";
		font = RenderUtils.getFont("Roboto Mono Light", Font.PLAIN, (int) (size.y*(1-2*vertical_perc_margin)));
		max_length = (info.containsKey("max-length"))?((Long) info.get("max-length")).intValue():Integer.MAX_VALUE;
		texture = (info.containsKey("texture"))?(String) info.get("texture"):"textbox";
		numeric = (info.containsKey("numeric"))?(boolean) info.get("numeric"):false;
		editable = (info.containsKey("editable"))?(boolean) info.get("editable"):true;
		calculateLastCharacterIndex();
	}
	
}
