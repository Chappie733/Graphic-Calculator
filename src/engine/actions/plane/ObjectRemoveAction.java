package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

public class ObjectRemoveAction extends PlaneAction {

	public ObjectRemoveAction(PlaneObject obj) {
		super(obj);
	}
	
	@Override
	public void redo(CartesianPlane plane) {
		plane.removeEntry(obj.getId(), false);
	}
	
	@Override
	public void undo(CartesianPlane plane) {
		plane.addPlaneObject(obj);
	}

}
