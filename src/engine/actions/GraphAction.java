package engine.actions;

import engine.actions.gfx.EntriesPanelAction;
import engine.actions.plane.PlaneAction;
import gfx.guis.GraphEntriesPanel;
import math.CartesianPlane;

/*
 * Rappresenta un'azione condotta nel GraphViewState
 * ATTENZIONE: IN OGNI AZIONE LA FUNZIONE undo() PRESUME CHE NON SIANO STATE EFFETTUATE MODIFICHE ALLO STATO 
 * DEL PROGRAMMA DA QUANDO redo() E' STATA CHIAMATA
 * 		-> questo funziona perché la catena di azioni è sequenziale, per esempio, se conduco tre azioni A, B e C,
 * 		la catena di azioni sarà
 * 			A -> B -> C
 * 		Se poi torno indietro, le azioni fatte saranno A -> B, dunque dato che C è stata annullata lo stato è esattamente
 * 		quello ottenuto dopo che B è stata fatta, assumendo che tutti gli undo funzionino correttamente
 * */
public class GraphAction {

	protected PlaneAction plane_action;
	protected EntriesPanelAction gfx_action;
	
	public GraphAction(PlaneAction plane_action, EntriesPanelAction gfx_action) {
		this.plane_action = plane_action;
		this.gfx_action = gfx_action;
	}
	
	public void redo(CartesianPlane plane, GraphEntriesPanel panel) {
		plane_action.redo(plane);
		gfx_action.redo(panel);
	}
	
	public void undo(CartesianPlane plane, GraphEntriesPanel panel) {
		plane_action.undo(plane);
		gfx_action.undo(panel);		
	}

	public PlaneAction getPlaneAction() { return plane_action; }
	public EntriesPanelAction getPanelAction() { return gfx_action; }
	
}
