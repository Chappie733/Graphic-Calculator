package engine.actions.gfx;

import gfx.guis.GraphEntriesPanel;

/*
 * Azione che raffigura l'aggiunta di una entry alla GUI premendo il pulsante apposito
 * */
public class EntryAddAction implements EntriesPanelAction {
	
	@Override
	public void redo(GraphEntriesPanel panel) {
		panel.addEntry();
	}

	@Override
	public void undo(GraphEntriesPanel panel) {
		panel.removeEntryWidgets(panel.getNumEntries()-1, false);
	}
	
}
