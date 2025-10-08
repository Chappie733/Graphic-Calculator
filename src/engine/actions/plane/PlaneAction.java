package engine.actions.plane;

import math.CartesianPlane;
import math.PlaneObject;

/**
 * Rappresenta un'azione generica condotta in un grafico, viene utilizzata per mantenere una lista delle
 * azioni fatte, in modo da poterle rifare o cancellare
 * 
 * @author Nicola Trombini
 *
 */
public abstract class PlaneAction {
	
	protected PlaneObject obj;
	
	public PlaneAction(PlaneObject obj) {
		this.obj = obj;
	}
	
	public abstract void redo(CartesianPlane plane);
	public abstract void undo(CartesianPlane plane);
	
}
