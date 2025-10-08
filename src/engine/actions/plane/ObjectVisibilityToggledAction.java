package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

public class ObjectVisibilityToggledAction extends PlaneAction {

	private boolean visible;
	
	public ObjectVisibilityToggledAction(PlaneObject obj, boolean visible) {
		super(obj);
		this.visible = visible;
	}

	@Override
	public void redo(CartesianPlane plane) {
		if (obj != null)
			obj.setVisible(visible);
	}

	@Override
	public void undo(CartesianPlane plane) {
		if (obj != null)
			obj.setVisible(!visible);
	}
	
	

}
