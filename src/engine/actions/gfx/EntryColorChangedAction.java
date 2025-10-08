package engine.actions.gfx;

import java.awt.Color;

import gfx.guis.GraphEntriesPanel;
import gfx.widgets.composites.ColorPicker;
import gfx.widgets.composites.FunctionColorButton;

public class EntryColorChangedAction implements EntriesPanelAction {

	private int entry_id;
	private Color new_color, prev_color;
	
	public EntryColorChangedAction(int entry_id, Color prev_color, Color new_color) {
		this.entry_id = entry_id;
		this.prev_color = prev_color;
		this.new_color = new_color;
	}
	
	@Override
	public void redo(GraphEntriesPanel panel) {
		String entry_id_str = String.valueOf(entry_id);
		FunctionColorButton color_button = panel.getWidget("entry color button " + entry_id_str);
		color_button.setColor(new_color);
		ColorPicker color_picker = panel.getWidget("entry color picker " + entry_id_str);
		color_picker.setEnabled(false);
	}

	@Override
	public void undo(GraphEntriesPanel panel) {
		String entry_id_str = String.valueOf(entry_id);
		FunctionColorButton color_button = panel.getWidget("entry color button " + entry_id_str);
		color_button.setColor(prev_color);
		ColorPicker color_picker = panel.getWidget("entry color picker " + entry_id_str);
		color_picker.setEnabled(false);
	}
	
}
