package engine.actions.gfx;

import gfx.guis.GraphEntriesPanel;
import gfx.widgets.standard.TextBox;

public class EntryTextChangedAction implements EntriesPanelAction {

	private int entry_id;
	private String prev_text, new_text; // testo precedente e successivo all'azione
	private boolean was_valid, is_valid;
	
	public EntryTextChangedAction(int entry_id, String prev_text, boolean was_valid, String new_text, boolean is_valid) {
		this.entry_id = entry_id;
		this.prev_text = prev_text;
		this.new_text = new_text;
		this.was_valid = was_valid;
		this.is_valid = is_valid;
	}
	
	@Override
	public void redo(GraphEntriesPanel panel) {
		TextBox textbox = panel.getWidget("entry textbox " + String.valueOf(entry_id));
		textbox.setText(new_text);
		panel.getWidget("entry warning mark " + String.valueOf(entry_id)).setEnabled(!is_valid);
	}

	@Override
	public void undo(GraphEntriesPanel panel) {
		TextBox textbox = panel.getWidget("entry textbox " + String.valueOf(entry_id));
		textbox.setText(prev_text);
		panel.getWidget("entry warning mark " + String.valueOf(entry_id)).setEnabled(!was_valid);
	}
	
}
