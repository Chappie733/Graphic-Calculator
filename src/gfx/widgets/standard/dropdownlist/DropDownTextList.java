package gfx.widgets.standard.dropdownlist;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import gfx.widgets.standard.Text;
import utils.JSONUtils;
import window.Window;

public class DropDownTextList extends DropDownList {

	public DropDownTextList(int x, int y, int w, int h, String name, Window window, int priority) {
		super(x, y, w, h, name, window, priority);
	}
	
	public DropDownTextList(Window window) { super(window); }
	
	@Override
	public void setEntries(String[] entries, String[] entries_names) {
		entry_buttons.clear();
		elements_icons.clear();
		for (int idx = 0; idx < entries.length; idx++) {
			String entry_content = entries[idx];
			String entry_name = entries_names[idx];
			
			String button_name = "entry button " + String.valueOf(idx);
			DropDownListButton button = new DropDownListTextButton(pos.x, pos.y+size.y/4, 
																size.x, size.y*3/4, button_name, 
																window, entry_content, entry_name);
			entry_buttons.add(button);
			int rel_text_x = (int) Math.round(size.x*MARGIN_X);
			int rel_text_y = (int) Math.round(size.y*MARGIN_Y);
			int text_w = (int) Math.round(rel_state_marker_x - size.x*MARGIN_X*1.5d);
			int text_h = size.y-rel_text_y*2;
			Text entry_text = Text.buildText(pos.x+rel_text_x, pos.y+rel_text_y, 
											 text_w, text_h, "selected entry text", 
											 entry_content, window);
			elements_icons.add(entry_text);
		}
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject obj = super.getJSONInfo();
		obj.put("chosen-element-index", chosen_element);
		
		JSONArray j_entries_arr = new JSONArray();
		for (DropDownListButton button : entry_buttons) {
			DropDownListTextButton text_button = (DropDownListTextButton) button;
			j_entries_arr.add(text_button.getContent());
		}
		obj.put("entries", j_entries_arr);
		
		return obj;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		JSONArray j_entries_arr = (JSONArray) info.get("entries-texts");
		String[] entries = new String[j_entries_arr.size()];
		JSONUtils.toList(j_entries_arr).toArray(entries);
		
		JSONArray j_entry_names_arr = (JSONArray) info.get("entries-names");
		String[] entries_names = new String[j_entries_arr.size()];
		JSONUtils.toList(j_entry_names_arr).toArray(entries_names);
		setEntries(entries, entries_names);
	}
}
