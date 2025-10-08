package gfx.widgets.standard.dropdownlist;

import java.awt.Color;
import java.awt.Graphics2D;

import gfx.widgets.WidgetState;
import gfx.widgets.standard.Button;
import window.Window;

public abstract class DropDownListButton extends Button {
	protected static final Color HOVER_OVERLAY = new Color(0,0,0,40);
	protected static final Color CLICK_OVERLAY = new Color(0,0,0,80);
	protected static final double SLIDE_TIME = 0.27d;
	
	protected String entry_name;
	protected boolean sliding, slided;
	protected int standard_y; // posizione y iniziale
	protected int dy; // delta con la y a cui deve arrivare il pulsante se sta slidando
	protected long slide_time; // momento nel quale l'oggetto ha iniziato a slidare
	
	public DropDownListButton(int x, int y, int w, int h, String name, Window window, String entry_name) {
		super(x, y, w, h, name, window);
		this.entry_name = entry_name;
		standard_y = pos.getY();
		sliding = false;
		slided = false;
		enabled = false;
	}
	
	@Override
	public void render(Graphics2D g) {		
		// aggiorno la posizione prima di rendirizzare l'oggetto
		if (sliding) {
			double passed_time = (System.nanoTime()-slide_time)*Math.pow(10, -9);
			double slide_perc = Math.min(1, passed_time/SLIDE_TIME);
			setY((int) Math.round(standard_y + dy*slide_perc));

			// una volta che lo sliding è finito
			if (slide_perc == 1) {
				sliding = false;
				slided = !slided;
				
				if (!slided) // se il pulsante non è slidato
					enabled = false; // disattivalo, in questo caso si occuperà la DropDownList di verificare di non attivarlo
			}
		}
	}
	
	protected void renderOverlay(Graphics2D g) {
		Color prev_color = g.getColor();
		
		if (state == WidgetState.HOVERED) {
			g.setColor(HOVER_OVERLAY);
			g.fillRect(pos.x, pos.y, size.x, size.y);
		}
		else if (state == WidgetState.CLICKED) {
			g.setColor(CLICK_OVERLAY);
			g.fillRect(pos.x, pos.y, size.x, size.y);
		}
		
		g.setColor(prev_color);
	}
	
	// scende o risale dell'ammontare specificato (delta y) impiegandoci il tempo specificato dalla costante SLIDE_TIME
	public void slide(int dy) {
		this.dy = dy;
		sliding = true;
		enabled = true;
		slide_time = System.nanoTime();
		standard_y = pos.getY();
	}

	// il pulsante scende o risale dell'ammontare specificato (delta y) all'esatto istante in cui viene chiamta la funzione
	public void slideInstantaneously(int dy) {
		sliding = false;
		slided = !slided;
		enabled = slided; // DA NON SCAMBIARE CON LA RIGA DI CODICE SOPRA
		standard_y = pos.getY();
		setY((int) Math.round(standard_y + dy));
	}
	
	public boolean isSliding() { return sliding; }
	public String getEntryName() { return entry_name; } 
	
}
