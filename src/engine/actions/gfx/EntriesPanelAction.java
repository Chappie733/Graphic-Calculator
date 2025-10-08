package engine.actions.gfx;

import gfx.guis.GraphEntriesPanel;

public interface EntriesPanelAction {

	public void redo(GraphEntriesPanel panel);
	public void undo(GraphEntriesPanel panel);
	
}
