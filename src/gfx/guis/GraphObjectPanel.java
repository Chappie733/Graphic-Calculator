package gfx.guis;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;

import engine.Input;
import gfx.GUI;
import gfx.widgets.composites.ColorPicker;
import gfx.widgets.composites.OpacitySelector;
import gfx.widgets.standard.Image;
import gfx.widgets.standard.RoundColorDisplayer;
import gfx.widgets.standard.Slider;
import gfx.widgets.standard.TextBox;
import gfx.widgets.standard.dropdownlist.DropDownImageList;
import gfx.widgets.standard.dropdownlist.DropDownList;
import gfx.widgets.standard.tickbox.TickBox;
import math.CartesianPlane;
import math.PlaneObject;
import math.gfx.PathStroke;
import math.gfx.PlaneObjectRenderSettings;
import math.primitives.Vector2i;
import utils.JSONUtils;
import utils.Utils;
import window.Window;

public class GraphObjectPanel extends GUI {

	private CartesianPlane plane;
	private PlaneObject plane_obj;
	private boolean enabled;
	
	public GraphObjectPanel(CartesianPlane plane, Window window) {
		super();
		this.plane = plane;
		loadJSONInfo(JSONUtils.readJSONObject("res/guis/graph_object_panel.json"), window);
		enabled = false;
	}
	
	@Override
	public void render(Graphics2D g) {
		if (enabled)
			super.render(g);
	}
	
	@Override
	public void onKeyPressed(KeyEvent e) {
		if (enabled)
			super.onKeyPressed(e);
	}
	
	@Override
	public void onKeyReleased(KeyEvent e) {
		if (!enabled)
			return;
		
		super.onKeyReleased(e);
		handleOpacityTextBox();
	}
	
	@Override
	public void onKeyTyped(KeyEvent e) {
		if (enabled)
			super.onKeyTyped(e);
	}
	
	@Override
	public void onMousePressed(MouseEvent e) {
		if (enabled)
			super.onMousePressed(e);
		
		if (!focused)
			enabled = false;
	}
	
	@Override
	public void onMouseReleased(MouseEvent e) {
		if (!focused)
			enabled = false;
		
		if (!enabled) {
			PlaneObject selected_obj;
			if (e.getButton() == Input.RIGHT_MOUSE_BUTTON) {
				if ((selected_obj = plane.getSelectedObject()) != null)
					openPanel(selected_obj, e.getX(), e.getY());
				else if ((selected_obj = plane.getHoveredObject()) != null)
					openPanel(selected_obj, e.getX(), e.getY());
			}
			return;
		}
		
		super.onMouseReleased(e);
		
		handleColorMenu();
		handleOpacityMenu();
		handleThicknessSubMenu();
		handleStrokeSubMenu();
	}
	
	@Override
	public void onMouseMoved(MouseEvent e) {
		if (enabled)
			super.onMouseMoved(e);
	}
	
	@Override
	public void onMouseDragged(MouseEvent e) {
		if (enabled)
			super.onMouseDragged(e);
	}
	
	private void handleOpacityTextBox() {
		TextBox opacity_textbox = this.<TextBox>getWidget("opacity textbox");
		// se viene cambiato il valore nella textbox dell'opacità dell'oggetto
		if (opacity_textbox.isContentConfirmed()) {
			// l'opacity textbox è numeric quindi sono sicuro che non ci siano caratteri non convertibili
			int val = Integer.parseInt(opacity_textbox.getText()); 
			int val_u16 = (int) Math.round(Utils.clamp(val, 0, 100)*255d/100d); // il valore in scala 0-255
			OpacitySelector opacity_selector = this.<OpacitySelector>getWidget("opacity selector");
			opacity_selector.setValue(val_u16);
		}
	}
	
	private void handleOpacityMenu() {
		TextBox opacity_textbox = this.<TextBox>getWidget("opacity textbox");
		OpacitySelector opacity_selector = this.<OpacitySelector>getWidget("opacity selector");
		TickBox opacity_button = this.<TickBox>getWidget("opacity button");

		if (opacity_selector.hasValueChanged()) {
			int opacity_perc = (int) Math.round(opacity_selector.getSelectedValue()*100/255d);
			opacity_textbox.setText(String.valueOf(opacity_perc));
		}
		
		boolean clicked = isClicked("opacity submenu cancel button");
		if (opacity_button.hasBeenToggled() || clicked)
			toggleOpacitySubMenu(opacity_button.isTicked());	
		
		if (isClicked("opacity submenu confirm button")) {
			toggleOpacitySubMenu(false);
			int opacity = (int) Math.round(opacity_selector.getSelectedValue());
			plane_obj.setOpacity(opacity);
			this.<RoundColorDisplayer>getWidget("opacity displayer").setColor(new Color(0, 0, 0, opacity));
		}
		
		if (isClicked("label toggle button")) {
			Image label_icon = this.<Image>getWidget("label toggle icon");
			PlaneObjectRenderSettings render_settings = plane_obj.getRenderSettings();
			render_settings.label_shown = !render_settings.label_shown;
			label_icon.setEnabled(render_settings.label_shown);
		}
		
		handleOpacityTextBox();
	}
	
	private void toggleOpacitySubMenu(boolean toggled) {
		this.<TickBox>getWidget("opacity button").setTicked(toggled);
		getWidget("opacity submenu background").setEnabled(toggled);
		getWidget("opacity selector").setEnabled(toggled);
		getWidget("opacity textbox").setEnabled(toggled);
		getWidget("% symbol").setEnabled(toggled);
		getWidget("opacity submenu confirm button").setEnabled(toggled);
		getWidget("opacity submenu cancel button").setEnabled(toggled);
		
		if (!toggled)
			return;
		
		TextBox opacity_textbox = this.<TextBox>getWidget("opacity textbox");
		opacity_textbox.setText(String.valueOf(plane_obj.getRenderSettings().getOpacityPercentage()));
		this.<OpacitySelector>getWidget("opacity selector").setValue(plane_obj.getOpacity());
		
		
		// disattiva il menù di thickness se è attivo
		TickBox thickness_tickbox = this.<TickBox>getWidget("thickness button");
		TickBox stroke_tickbox = this.<TickBox>getWidget("stroke button");
		if (thickness_tickbox.isTicked())
			toggleThicknessSubMenu(false);
		if (stroke_tickbox.isTicked())
			toggleStrokeSubMenu(false);
	}
	
	private void toggleThicknessSubMenu(boolean toggled) {
		this.<TickBox>getWidget("thickness button").setTicked(toggled);
		Slider thickness_slider = this.<Slider>getWidget("thickness slider");
		TextBox thickness_textbox = this.<TextBox>getWidget("thickness textbox");
		thickness_textbox.setEnabled(toggled);
		thickness_slider.setEnabled(toggled);
		getWidget("thickness submenu background").setEnabled(toggled);
		getWidget("thickness textbox").setEnabled(toggled);
		getWidget("thickness px text").setEnabled(toggled);
		getWidget("thickness submenu confirm button").setEnabled(toggled);
		getWidget("thickness submenu cancel button").setEnabled(toggled);
		
		if (!toggled)
			return;
		
		int thickness = plane_obj.getThickness();
		thickness_slider.setValue(thickness);
		thickness_textbox.setText(String.valueOf(thickness));
		
		// disattiva il menù di opacità se è attivo
		TickBox opacity_tickbox = this.<TickBox>getWidget("opacity button");
		TickBox stroke_tickbox = this.<TickBox>getWidget("stroke button");
		if (opacity_tickbox.isTicked())
			toggleOpacitySubMenu(false);
		if (stroke_tickbox.isTicked())
			toggleStrokeSubMenu(false);
	}
	
	private void toggleStrokeSubMenu(boolean toggled) {
		this.<TickBox>getWidget("stroke button").setTicked(toggled);
		getWidget("stroke type droplist").setEnabled(toggled);
		
		DropDownImageList stroke_list = this.<DropDownImageList>getWidget("stroke type droplist");
		if (!toggled)
			return;
		
		stroke_list.setOpened(false);
		String stroke_type = plane_obj.getRenderSettings().path_type.name();
		stroke_list.setSelectedElement(stroke_type);
		
		// disattiva il menù di opacità se è attivo
		TickBox opacity_tickbox = this.<TickBox>getWidget("opacity button");
		TickBox thickness_tickbox = this.<TickBox>getWidget("thickness button");
		if (opacity_tickbox.isTicked())
			toggleOpacitySubMenu(false);
		if (thickness_tickbox.isTicked())
			toggleThicknessSubMenu(false);
	}
	
	private void handleColorMenu() {
		ColorPicker color_picker = this.<ColorPicker>getWidget("object color picker");
		if (color_picker.isColorSelected()) {
			Color picked_color = color_picker.getPickedColor();
			plane_obj.setColor(picked_color);
			this.<RoundColorDisplayer>getWidget("object color displayer").setColor(picked_color);
			color_picker.setEnabled(false);
		}
			
		if (isClicked("color button"))
			color_picker.setEnabled(true);
	}
	
	private void handleThicknessSubMenu() {
		TickBox thickness_tickbox = this.<TickBox>getWidget("thickness button");
		Slider thickness_slider = this.<Slider>getWidget("thickness slider");
		TextBox thickness_textbox = this.<TextBox>getWidget("thickness textbox");
		
		// se il menù viene aperto o chiuso
		if (thickness_tickbox.hasBeenToggled() || isClicked("thickness submenu cancel button"))
			toggleThicknessSubMenu(thickness_tickbox.isTicked());
		
		if (thickness_slider.hasValueChanged()) {
			int thickness = (int) thickness_slider.getSelectedValue();
			thickness_textbox.setText(String.valueOf(thickness));
		}
		
		if (isClicked("thickness submenu confirm button"))
			plane_obj.setThickness((int) thickness_slider.getSelectedValue());
	}
	
	private void handleStrokeSubMenu() {
		TickBox stroke_tickbox = this.<TickBox>getWidget("stroke button");
		DropDownList strokes_list = this.<DropDownList>getWidget("stroke type droplist");
		
		if (stroke_tickbox.hasBeenToggled())
			toggleStrokeSubMenu(stroke_tickbox.isTicked());
		if (strokes_list.hasStateChanged()) {
			String selected_entry = strokes_list.getSelectedEntryName();
			plane_obj.setPathType(PathStroke.getType(selected_entry));
		}
	}
	
	private void openPanel(PlaneObject obj, int mouse_x, int mouse_y) {
		this.plane_obj = obj;
		setOffset(new Vector2i(mouse_x-14, mouse_y-18));
		
		Color obj_color = Utils.toRGB(obj.getColor());
		this.<RoundColorDisplayer>getWidget("object color displayer").setColor(obj_color);
		
		Color opacity_color = Utils.toRGBA(Color.BLACK, obj_color.getAlpha());
		this.<RoundColorDisplayer>getWidget("opacity displayer").setColor(opacity_color);
		
		enabled = true;	
		toggleOpacitySubMenu(false);
		toggleThicknessSubMenu(false);
		toggleStrokeSubMenu(false);
		toggleStrokeSubMenu(false);
	}
	
	
}
