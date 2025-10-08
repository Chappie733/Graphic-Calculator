package engine.actions.plane;

import java.awt.Color;

import math.CartesianPlane;
import math.PlaneObject;

public class ObjectColorChangedAction extends PlaneAction {

	private Color prev_color;
	private Color new_color;
	
	public ObjectColorChangedAction(PlaneObject obj, Color prev_color, Color new_color) {
		super(obj);
		this.prev_color = prev_color;
		this.new_color = new_color;
	}

	@Override
	public void redo(CartesianPlane plane) {
		obj.setColor(new_color);
	}

	@Override
	public void undo(CartesianPlane plane) {
		obj.setColor(prev_color);
	}
	
	
	
}
