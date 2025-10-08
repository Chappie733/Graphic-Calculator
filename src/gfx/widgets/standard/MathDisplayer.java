package gfx.widgets.standard;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.json.simple.JSONObject;
import org.scilab.forge.jlatexmath.TeXConstants;
import org.scilab.forge.jlatexmath.TeXFormula;
import org.scilab.forge.jlatexmath.TeXIcon;

import gfx.widgets.Widget;
import window.Window;

/*
 * Classe che definisce un riquadro normale che si occupa di mostrare il testo LaTeX specificato nella data posizione, rientrando
 * nei bounds specificati per quanto riguarda la lunghezza e l'altezza, un MathDisplayer mostra solo il tetsto LaTeX, senza background
 * e nient'altro di più
 * */
public class MathDisplayer extends Widget {
	private static final int DEFAULT_MIN_STYLE_SIZE = 20;
	
	private String LaTeX_text;
	private boolean centered;
	private TeXIcon icon;
	
	private BufferedImage image;
	private Graphics2D img_graphics;
	
	// offset dell'icona, l'immagine è sempre clippata nel rettangolo in (pos.x, pos.y, size.x, size.y) ma si può applicare
	// un'offset alla posizione in cui l'immagine viene disegnata
	private int icon_xoffset;
	
	// le dimensioni width e height specificate qui sono solo i bounds massimi in cui deve rientrare la formula
	public MathDisplayer(int x, int y, int w, int h, String name, int priority) {
		super(x, y, w, h, name, priority);
		centered = true;
		icon_xoffset = 0;
		setLaTeXText("");
	}
	
	public MathDisplayer(Window window) { 
		super(); 
	}
	
	@Override
	public void render(Graphics2D g) {
		// l'icona LaTeX viene disegnata in centro al rettangolo specificato dal widget
		int icon_x = (centered)?(size.x-icon.getIconWidth())/2:0;
		int icon_y = (size.y-icon.getIconHeight())/2;
		
		// è necessario ricrearla qui perché ad ogni chiamata di render() g viene cambiata
		img_graphics = (Graphics2D) g.create(pos.x+icon_x, pos.y+icon_y, size.x, image.getHeight());
		img_graphics.drawImage(image, icon_xoffset, 0, image.getWidth(), image.getHeight(), null);
		img_graphics.dispose();
	}

	// é necessario convertire la TexIcon in BufferedImage per poter definire l'ordine di rendering sullo schermo, oltre che
	// eventuali clipping dell'immagine per rimanere dentro a particolari bounds
	private BufferedImage createFormulaBufferedImage(TeXIcon icon) {
		int img_h = Math.max(icon.getIconHeight(), size.y);
		int img_w = Math.max(icon.getIconWidth(), size.x);
		BufferedImage image = new BufferedImage(img_w, img_h, BufferedImage.TYPE_INT_ARGB);
		img_graphics = image.createGraphics();
		
		icon.paintIcon(null, img_graphics, 0, 0);
		img_graphics.dispose();
		return image;
	}
	
	/**
	 * Genera l'immagine a partire dal testo LaTeX specificato, lo stile di latex avrà una grandezza minima specificata (pari a 20),
	 * se con quella grandezza l'immagine non può starci nei bounds di grandezza specificati verrà tagliata di netto per starci lungo la x.
	 * Per quanto riguarda la y, essa viene scalata per cercare di rimanere nei bounds, ma potrebbe uscire in caso di sommatorie o integrali
	 * per mantenere proporzioni sensate
	 * @param LaTeX_text il testo LaTeX dal quale creare l'immagine
	 */
	public void setLaTeXText(String LaTeX_text) {
		this.LaTeX_text = LaTeX_text;
		if (LaTeX_text.isBlank()) {
			icon = new TeXFormula("").createTeXIcon(TeXConstants.STYLE_DISPLAY, 20);
			image = createFormulaBufferedImage(icon);
			return;
		}

		TeXIcon new_icon = null;
		TeXIcon prev_icon = null;
		int width = 1, height = 1;
		int style_size = DEFAULT_MIN_STYLE_SIZE;
		do {
			style_size++;
			TeXFormula formula = new TeXFormula(LaTeX_text);
			prev_icon = new_icon;
			new_icon = formula.createTeXIcon(TeXConstants.STYLE_DISPLAY, style_size);
			width = new_icon.getIconWidth();
			height = new_icon.getIconHeight();
		} while (width < size.x && height < size.y);
		// se la style_size prima di questa linea è quella che ha fatto uscire l'icona dai bounds va diminuita
		style_size--;
		icon = (prev_icon != null)?prev_icon:new_icon;
		image = createFormulaBufferedImage(icon);
	}
	
	public String getLaTeXText() { return LaTeX_text; }
	
	/** @return  lunghezza vera e propria dell'icona della formula */
	public int getIconWidth() { return icon.getIconWidth(); }
	public void setIconXOffset(int icon_xoffset) { this.icon_xoffset = icon_xoffset; }
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject info = super.getJSONInfo();
		info.put("latex-text", LaTeX_text);
		info.put("centered", centered);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		LaTeX_text = (info.containsKey("latex-text"))?(String) info.get("latex-text"):"";
		centered = (info.containsKey("centered"))?(boolean) info.get("centered"):true;
		icon_xoffset = 0;
		setLaTeXText(LaTeX_text);
	}

	public void setCentered(boolean centered) { this.centered = centered; }
	public boolean isCentered() { return centered; }
	
	@Override
	protected void onMouseEnter() {}

	@Override
	protected void onMouseExit() {}

	@Override
	protected void onClick(int x, int y) {}

	@Override
	protected void onExternalClick() {}
	
}
