package gfx.guis;

import java.awt.event.MouseEvent;

import gfx.GUI;
import gfx.components.GUIBehaviorType;
import gfx.components.GUISlideBehavior;
import gfx.widgets.composites.ColorButton;
import gfx.widgets.composites.ColorPicker;
import main.states.SettingsState;
import utils.JSONUtils;
import window.Window;

public class SettingsMenuPanel extends GUI {

	private GUISlideBehavior slide_behavior;
	private SettingsState state;
	
	public SettingsMenuPanel(Window window, SettingsState state) { 
		super(); 
		this.state = state;
		loadJSONInfo(JSONUtils.readJSONObject("res/guis/settings_panel.json"), window);
		slide_behavior = getBehaviorComponent(GUIBehaviorType.SLIDE);
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		super.onMouseReleased(e);
		
		if (isClicked("close button")) {
			slide_behavior.slide();
			state.onMenuClosure();
		}
		
		ColorPicker axes_color_picker = getWidget("axes color picker");
		if (isClicked("axes color button"))
			axes_color_picker.setEnabled(true);
		if (axes_color_picker.isColorSelected())
			this.<ColorButton>getWidget("axes color button").setColor(axes_color_picker.getPickedColor());
		
		ColorPicker grid_color_picker = getWidget("grid color picker");
		if (isClicked("grid color button"))
			grid_color_picker.setEnabled(true);		
		if (grid_color_picker.isColorSelected())
			this.<ColorButton>getWidget("grid color button").setColor(grid_color_picker.getPickedColor());
		
		ColorPicker plane_background_color_picker = getWidget("background color picker");
		if (isClicked("background color button"))
			plane_background_color_picker.setEnabled(true);
		if (plane_background_color_picker.isColorSelected())
			this.<ColorButton>getWidget("background color button").setColor(plane_background_color_picker.getPickedColor());
	}
	
	public void onStateEnter() {
		slide_behavior.slide();
	}
	
	public double getSlideTime() { return slide_behavior.getSlideTime(); } 
	
}
