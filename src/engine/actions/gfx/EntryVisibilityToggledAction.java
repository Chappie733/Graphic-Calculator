package engine.actions.gfx;

import gfx.guis.GraphEntriesPanel;
import gfx.widgets.composites.FunctionVisibilitySelector;

public class EntryVisibilityToggledAction implements EntriesPanelAction {

	private int entry_id;
	
	public EntryVisibilityToggledAction(int entry_id) {
		this.entry_id = entry_id;
	}

	@Override
	public void redo(GraphEntriesPanel panel) {
		FunctionVisibilitySelector selector = panel.getWidget("entry visibility tickbox " + String.valueOf(entry_id));
		selector.setTicked(!selector.isTicked());
	}

	@Override
	public void undo(GraphEntriesPanel panel) {
		FunctionVisibilitySelector selector = panel.getWidget("entry visibility tickbox " + String.valueOf(entry_id));
		selector.setTicked(!selector.isTicked());
	}
	
}
