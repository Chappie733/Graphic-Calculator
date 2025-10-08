package engine.actions.gfx;

import java.awt.Color;

import gfx.guis.GraphEntriesPanel;

public class EntryRemoveAction implements EntriesPanelAction {

	private int entry_id;
	private Color entry_color;
	private boolean entry_visible;
	private String entry_text, entry_latex;
	
	// indici di entries che sono state rese invalide con la rimozione della entry specificata
	private int[] invalid_entries;
	
	public EntryRemoveAction(int entry_id, String entry_text, String entry_latex, 
				Color entry_color, boolean entry_visible, int[] invalid_entries) {
		this.entry_id = entry_id;
		this.entry_color = entry_color;
		this.entry_visible = entry_visible;
		this.invalid_entries = invalid_entries;
		this.entry_text = entry_text;
		this.entry_latex = entry_latex;
	}
	
	@Override
	public void redo(GraphEntriesPanel panel) {
		// il pannello si occupa autonomamente di matchare gli id degli oggetti del grafico con quelli del piano
		panel.removeEntryWidgets(entry_id);
		panel.setEntriesValidity(invalid_entries, false);
	}

	@Override
	public void undo(GraphEntriesPanel panel) {
		panel.addEntry(entry_id, entry_text, entry_latex, entry_color, entry_visible); 
		panel.setEntriesValidity(invalid_entries, true);
	}

}
