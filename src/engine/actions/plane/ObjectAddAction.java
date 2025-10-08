package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

public class ObjectAddAction extends PlaneAction {

	public ObjectAddAction(PlaneObject obj) {
		super(obj);
	}

	// rifare l'aggiunta di un oggetto significa mettere l'oggeto specificato nel dato index
	@Override
	public void redo(CartesianPlane plane) {
		plane.addPlaneObject(obj);
	}	

	// cancellare l'aggiunta di un'azione significa togliere l'oggetto aggiunto
	@Override
	public void undo(CartesianPlane plane) {
		plane.removeEntry(obj.getId(), false); // il false serve per specificare che non voglio salvare un'altra azione
	}

}
