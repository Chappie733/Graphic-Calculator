package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

public class EmptyPlaneAction extends PlaneAction {

	public EmptyPlaneAction() {
		super((PlaneObject) null);
	}

	@Override
	public void redo(CartesianPlane plane) {}

	@Override
	public void undo(CartesianPlane plane) {		}
	
}
