package gfx.guis;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.LinkedList;
import java.util.List;

import engine.actions.gfx.EntriesPanelAction;
import engine.actions.gfx.EntryAddAction;
import engine.actions.gfx.EntryColorChangedAction;
import engine.actions.gfx.EntryRemoveAction;
import engine.actions.gfx.EntryTextChangedAction;
import engine.actions.gfx.EntryVisibilityToggledAction;
import gfx.ScrollingPaneGUI;
import gfx.components.GUIBehaviorType;
import gfx.components.GUISlideBehavior;
import gfx.widgets.Widget;
import gfx.widgets.composites.ColorPicker;
import gfx.widgets.composites.FunctionColorButton;
import gfx.widgets.composites.FunctionVisibilitySelector;
import gfx.widgets.composites.MathTextBox;
import gfx.widgets.composites.PopUpBox;
import gfx.widgets.standard.Button;
import gfx.widgets.standard.Image;
import gfx.widgets.standard.TextBox;
import gfx.widgets.standard.tickbox.TickBox;
import math.CartesianPlane;
import math.PlaneObject;
import utils.ArrayUtils;
import utils.JSONUtils;
import window.Window;

public class GraphEntriesPanel extends ScrollingPaneGUI {

	private Window window;
	private CartesianPlane plane;
	
	// lista delle azioni non ancora processate in GraphViewState, anche se potrei inserire una nuova entrata a questa lista 
	// dopo ogni chiamata ad una funzione, devo comunque fare una lista perché una sola funzione onMouseReleased() potrebbe 
	// portare a più azioni, come per esempio la conferma del contenuto di una TextBox e allo stesso tempo alla creazione di un 
	// nuovo pulsante
	// ogni azione in questa lista è accompagnata da una corrispondente azione sul piano in una lista di PlaneAction nell'oggetto plane
	private List<EntriesPanelAction> unprocessed_actions;
	
	public GraphEntriesPanel(CartesianPlane plane, Window window) {
		super(0, 0, 474, 1080, "graph entrylist background", window);
		this.window = window;
		this.plane = plane;
		unprocessed_actions = new LinkedList<EntriesPanelAction>();
		loadJSONInfo(JSONUtils.readJSONObject("res/guis/graph_entries_panel.json"), window);
	}
	
	public void onMouseReleased(MouseEvent e) {
		super.onMouseReleased(e);
		
		if (this.<Button>getWidget("entry add button").isClicked()) {
			addEntry();
			unprocessed_actions.add(new EntryAddAction());
			plane.logEmptyAction();
		}
		
		updateEntryGFXSettings(); // aggiorna la GUI per la visibilità e il colore scelto per le entries del grafico
		checkForTextboxUpdates();
		
		// apertura e chiusura del menù a sinistra
		if (this.<TickBox>getWidget("pane toggle tickbox").hasBeenToggled()) {
			GUISlideBehavior behavior = this.<GUISlideBehavior>getBehaviorComponent(GUIBehaviorType.SLIDE);
			behavior.slide(0.4d);
		}
	}
	
	public void onKeyReleased(KeyEvent e) {
		super.onKeyReleased(e);
		checkForTextboxUpdates();
	}

	// aggiunge una textbox all'id più alto disponibile, viene chiamata anche da EntryAddAction, per questo non logga l'azione
	public void addEntry() {
		addEntry(getNumByType("TextBox"));
	}
	
	// aggiunge una textbox al dato id, spostando quelle con un id maggiore in basso
	private void addEntry(int id) {
		Button entry_add_button = getWidget("entry add button");
		entry_add_button.setY(entry_add_button.getY() + 64);
		
		String[] names = getEntryWidgetNames(id);
		
		int entry_y = 64*id;
		MathTextBox new_entry_box = new MathTextBox(71, entry_y, 392, 64, names[0], window, 1);
		Button entry_delete_button = new Button(444, entry_y+4, 16, 16, names[1], "entry delete button", window, 2);
		FunctionVisibilitySelector new_visibility_button = new FunctionVisibilitySelector(8, entry_y+5, 54, names[2], window, 1);
		FunctionColorButton new_color_button = new FunctionColorButton(8, entry_y+5, 54, names[3], window, 1);
		ColorPicker new_color_picker = new ColorPicker(71, entry_y+5, 230, 230, names[4], window, 2);
		Image warning_mark = new Image(419, entry_y+14, 33, 29, "warning", names[5], 1);
		new_color_picker.setEnabled(false);
		warning_mark.setEnabled(false);
		
		moveTextboxes(id, 64);
		addWidgets(new_entry_box, entry_delete_button, new_visibility_button, new_color_button, new_color_picker, warning_mark);
	}
	
	// aggiunge una textbox di input con il dato id e con le date impostazioni per l'entry
	public void addEntry(int id, String text, String latex_text, Color color, boolean visible) {
		addEntry(id);
		String id_str = String.valueOf(id);
		MathTextBox math_textbox = getWidget("entry textbox " + id_str);
		math_textbox.setText(text);
		math_textbox.setLaTeXText(latex_text);
		FunctionVisibilitySelector visibility_selector = getWidget("entry visibility tickbox " + id_str);
		ColorPicker color_picker = getWidget("entry color picker " + id_str);	
		FunctionColorButton color_button = getWidget("entry color button " + id_str);
		visibility_selector.setTicked(visible);
		color_picker.setPickedColor(color);
		color_button.setColor(color);
	}
	
	// muove tutte le textbox dopo un dato id di 64 pixel in basso
	private void moveTextboxes(int id, int amt) {
		int idx = id;
		// loop su tutte le textbox e i relativi widget di id maggiore a quello passato
		while (true) {
			String idx_str = String.valueOf(idx);
			String textbox_name = "entry textbox " + idx_str;
			if (getWidget(textbox_name) == null)
				break;
			
			String[] idx_widget_names = getEntryWidgetNames(idx);
			for (String widget_name : idx_widget_names) {
				Widget widget = getWidget(widget_name);
				widget.setY(widget.getY() + amt);
			}
			
			idx++;
		}
		// modifica gli id anche nel piano in modo che combacino ancora con quelli in questa GUI
		plane.shiftWidgetIds(id);
	}
	
	// controlla eventuali cambi di settaggi per le entries del grafico
	private void updateEntryGFXSettings() {
		for (int idx = 0; idx < getNumByType("TextBox"); idx++) {
			String color_button_name = "entry color button " + String.valueOf(idx);
			ColorPicker picker = getWidget("entry color picker " + String.valueOf(idx));
			FunctionVisibilitySelector visibility_selector = getWidget("entry visibility tickbox " + String.valueOf(idx));
			
			if (isClicked(color_button_name)) // apertura di un ColorPicker
				picker.setEnabled(!picker.isEnabled());
			else if (picker.hasColorChanged()) { // impostazione del colore di una entry
				FunctionColorButton color_button = getWidget(color_button_name);
				PlaneObject corresponding_plane_obj = plane.getPlaneObject(idx);
				if (corresponding_plane_obj != null) {
					int plane_obj_id = corresponding_plane_obj.getId();
					Color prev_color = color_button.getColor();
					Color new_color = picker.getPickedColor();
					unprocessed_actions.add(new EntryColorChangedAction(plane_obj_id, prev_color, new_color));
					plane.setEntryColor(plane_obj_id, new_color); // NON CAMBIARE con corresponding_plane_obj.setColor() !!!!
					color_button.setColor(picker.getPickedColor());
				}
				else
					picker.resetColor();
			}
			
			// cambio di visibilità dell'oggetto
			if (visibility_selector.hasBeenToggled()) {
				plane.setEntryVisibility(idx, visibility_selector.isTicked());
				unprocessed_actions.add(new EntryVisibilityToggledAction(idx));
			}
		}
	}
	
	// controlla se una delle textbox è stata aggiornata, e in caso aggiorna il grafico e la GUI di conseguenza
	private void checkForTextboxUpdates() {
		for (int idx = 0;; idx++) {
			Button entry_del_button = getWidget("entry delete button " + String.valueOf(idx));			
			MathTextBox entry_textbox = getWidget("entry textbox " + String.valueOf(idx));
			
			if (entry_textbox != null && entry_textbox.isContentConfirmed())
				onTextboxContentConfirmed(entry_textbox, idx);
			
			if (idx == 0)
				continue;
			else if (entry_textbox == null)
				break;
			
			if (entry_del_button.isClicked()) 
				removeEntryWidgets(idx);
		}
	}
	
	private void onTextboxContentConfirmed(TextBox entry_textbox, int idx) {
		String written_text = entry_textbox.getText();
		String previous_text = entry_textbox.getPreviousText();		
		MathTextBox changed_textbox = getWidget("entry textbox " + String.valueOf(idx));
		
		if (written_text.isEmpty()) {
			if (previous_text.isEmpty())
				return;
			
			plane.removeEntry(idx);
			changed_textbox.setLaTeXText("");
			return;
		}
		
		boolean was_valid = !getWidget("entry warning mark " + String.valueOf(idx)).isEnabled();
		String new_entry_text = written_text.replaceAll(" ", "");
		try {
			int[] invalid_boxes_idxs = plane.setEntry(new_entry_text, idx); 
			ColorPicker entry_color_picker = getWidget("entry color picker " + String.valueOf(idx));
			FunctionVisibilitySelector entry_visibility_selector = getWidget("entry visibility tickbox " + String.valueOf(idx));
			
			PlaneObject new_plane_object = plane.getPlaneObject(idx);
			if (new_plane_object != null) {
				new_plane_object.setColor(entry_color_picker.getPickedColor());
				new_plane_object.setVisible(entry_visibility_selector.isTicked());
			}
			setInvalidEntries(invalid_boxes_idxs);
			getWidget("entry warning mark " + String.valueOf(idx)).setEnabled(false);
			
			changed_textbox.setLaTeXText(new_plane_object.getLaTeXText());
		} catch (Exception exception) {
			this.<PopUpBox>getWidget("pop up box").show("Invalid expression inserted!");
			getWidget("entry warning mark " + String.valueOf(idx)).setEnabled(true);
		}
		
		boolean is_valid = !getWidget("entry warning mark " + String.valueOf(idx)).isEnabled();
		unprocessed_actions.add(new EntryTextChangedAction(idx, previous_text, was_valid, entry_textbox.getText(), is_valid));
	}
	
	/** Rimuove la textbox e i relativi widgets specificati, poi aggiorna il piano, aggiunge inoltre un'azione */
	public void removeEntryWidgets(int idx) {
		removeEntryWidgets(idx, true);
	}
	
	/** Rimuove la textbox e i relativi widgets specificati, poi aggiorna il piano di conseguenza */
	public void removeEntryWidgets(int idx, boolean log_action) {
		String idx_str = String.valueOf(idx);
		MathTextBox removed_textbox = getWidget("entry textbox " + idx_str);
		if (log_action) {
			// re = "removed entry"
			ColorPicker color_picker = this.<ColorPicker>getWidget("entry color picker " + idx_str);
			Color re_color = (color_picker.isColorSelected())?color_picker.getPickedColor():Color.WHITE;
			boolean re_visible = this.<FunctionVisibilitySelector>getWidget("entry visibility tickbox " + idx_str).isTicked();
			String re_text = removed_textbox.getText();
			String re_latex_text = removed_textbox.getLaTeXText();
			int prev_invalid_ids[] = plane.getInvalidIndices();
			
			// rimuovi l'entrata e controlla se ci sono entries che non sono più valide 
			int[] new_invalid_ids = plane.removeEntry(idx);
			
			// dopo la chiamata a removeEntry() gli id sopra idx sono stati diminuiti di 1 per far si che rimanessero in ordine crescente e senza salti
			// è dunque necessario aumentarli di 1 per renderli nuovamente compatibili con il grafico prima della rimozione
			ArrayUtils.shiftUpFromValue(new_invalid_ids, idx);
			setInvalidEntries(new_invalid_ids);
			
			// id degli oggetti che sono diventati invalidi proprio con la rimozione di questo oggetto
			int[] invalid_ids_changed = ArrayUtils.subtract(new_invalid_ids, prev_invalid_ids);
			unprocessed_actions.add(new EntryRemoveAction(idx, re_text, re_latex_text, re_color, re_visible, invalid_ids_changed));
		}
		removeWidgets(getEntryWidgetNames(idx));
		
		int i = idx+1;
		while (getWidget("entry textbox " + String.valueOf(i)) != null) {
			MathTextBox entry_textbox = getWidget("entry textbox " + String.valueOf(i));
			if (entry_textbox.getY() < removed_textbox.getY())
				continue;
			
			String[] entry_widget_names = getEntryWidgetNames(i);
			for (String widget_name : entry_widget_names) {
				Widget widget = getWidget(widget_name);
				widget.setY(widget.getY()-64);
				// "entry textbox 3" --> ["entry", "textbox", "3"] --> ["entry", "textbox"] --> "entry textbox"
				String new_widget_name = String.join(" ", ArrayUtils.getSubArray(widget_name.split("\\s+"), 0, -1));
				new_widget_name += " " + String.valueOf(i-1);
				widget.setName(new_widget_name);
			}
			
			i++;
		}

		Button entry_add_button = getWidget("entry add button");
		entry_add_button.setY(entry_add_button.getY() - 64);
	}
	

	// imposta lo stato di "warning" SOLO sulle textbox con i dati indici, mentre le altre, se già non lo erano, tornano valide 
	private void setInvalidEntries(int[] indices) {
		int idx = 0;
		while (getWidget("entry textbox " + String.valueOf(idx)) != null) {
			boolean valid = ArrayUtils.indexOf(idx, indices) == -1;
			String idx_str = String.valueOf(idx);
			getWidget("entry warning mark " + idx_str).setEnabled(!valid);
			
			if (!valid) // se una entry non era già visibile non devo renderla visibile, nemmeno se l'entry in questione è valida
				this.<FunctionVisibilitySelector>getWidget("entry visibility tickbox " + idx_str).setTicked(false);				
				
			idx++;
		}
	}
	
	// imposta lo stato di validità delle entrate agli indici specificati nel primo parametro, se valid è falso
	// verranno mostrati i warning marks di fianco alle entrate
	public void setEntriesValidity(int[] entry_indices, boolean valid) {
		int idx = -1;
		do {
			// se la entry con il dato index è specificata tra gli indici passati
			boolean specified = (ArrayUtils.indexOf(idx, entry_indices) != -1);
			idx++;
			if (!specified)
				continue;
			String idx_str = String.valueOf(idx);
						
			getWidget("entry warking mark " + idx_str).setEnabled(!valid);
			if (!valid)
				this.<FunctionVisibilitySelector>getWidget("entry visibility tickbox " + idx_str).setTicked(false);
		}
		while (getWidget("entry textbox " + String.valueOf(idx)) != null);
	}
	
	// dato l'id di un entry ritorna i nomi di tutti widgets riguardanti quell'entrata, 
	// è più per pulire il codice, che altro a dire il vero...
	private String[] getEntryWidgetNames(int entry_id) {
		String[] names = new String[6];
		String id_str = String.valueOf(entry_id);
		
		names[0] = "entry textbox " + id_str;
		names[1] = "entry delete button " + id_str;
		names[2] = "entry visibility tickbox " + id_str;
		names[3] = "entry color button " + id_str;
		names[4] = "entry color picker " + id_str;
		names[5] = "entry warning mark " + id_str;
		return names;
	}
	
	public int getNumEntries() { return getNumByType("TextBox"); }
	
	public List<EntriesPanelAction> getUnprocessedActions() { 
		// copia di unprocessed_actions
		List<EntriesPanelAction> actions = new LinkedList<EntriesPanelAction>(unprocessed_actions);
		unprocessed_actions.clear();
		return actions; 
	}
	
}
