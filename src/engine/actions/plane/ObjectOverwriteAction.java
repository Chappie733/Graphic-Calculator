package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

public class ObjectOverwriteAction extends PlaneAction {

	// l'oggetto sovrascritto con l'azione
	private PlaneObject overwritten_obj;
	
	public ObjectOverwriteAction(PlaneObject obj, PlaneObject overwritten_obj) {
		super(obj);
		this.overwritten_obj = overwritten_obj;
	}

	@Override
	public void redo(CartesianPlane plane) {
		plane.pushEntry(obj);
	}

	@Override
	public void undo(CartesianPlane plane) {
		plane.pushEntry(overwritten_obj);
	}
	
}
