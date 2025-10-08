package main.states;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.LinkedList;
import java.util.List;

import engine.Input;
import engine.actions.GraphAction;
import engine.actions.gfx.EntriesPanelAction;
import engine.actions.plane.PlaneAction;
import gfx.guis.GraphEntriesPanel;
import gfx.guis.GraphObjectPanel;
import gfx.guis.OptionsPanel;
import main.State;
import main.StateManager;
import main.StateType;
import math.CartesianPlane;
import window.Window;

public class GraphViewState extends State {

	private CartesianPlane plane;
	private GraphEntriesPanel pane_gui;
	private OptionsPanel options_menu;
	private GraphObjectPanel graph_object_panel;
	
	// le azioni fatte sul grafico, sono necessarie per i pulsanti di redo/undo
	private List<GraphAction> actions;
	private int actions_index;
	
	public GraphViewState(StateManager sm, Window window) {
		super(sm, StateType.GRAPH_VIEW, window);
	}

	@Override
	public void init() {
		actions = new LinkedList<GraphAction>();
		actions_index = 0;
		plane = new CartesianPlane(window.getSize());
		pane_gui = new GraphEntriesPanel(plane, window);
		options_menu = new OptionsPanel(manager, pane_gui, window);
		graph_object_panel = new GraphObjectPanel(plane, window);
	}
	
	@Override
	public void render(Graphics2D g) {
		plane.render(g);
		graph_object_panel.render(g);
		pane_gui.render(g);
		options_menu.render(g);
	}

	@Override
	public void onMousePressed(MouseEvent e) {
		pane_gui.onMousePressed(e);
		options_menu.onMousePressed(e);
		graph_object_panel.onMousePressed(e);
		if (!pane_gui.isFocused() && !options_menu.isFocused() || !graph_object_panel.isFocused())
			plane.onMousePressed(e);
	}

	@Override
	public void onMouseReleased(MouseEvent e) {
		pane_gui.onMouseReleased(e);
		options_menu.onMouseReleased(e);
		graph_object_panel.onMouseReleased(e);
		if (!pane_gui.isFocused() && !options_menu.isFocused() && !graph_object_panel.isFocused())
			plane.onMouseReleased(e);
			
		processNewActions();
	}
	
	@Override
	public void onMouseMoved(MouseEvent e) {
		pane_gui.onMouseMoved(e);
		options_menu.onMouseMoved(e);
		plane.onMouseMoved(e);
		graph_object_panel.onMouseMoved(e);
	}

	@Override
	public void onMouseDragged(MouseEvent e) {
		pane_gui.onMouseDragged(e);
		options_menu.onMouseDragged(e);
		graph_object_panel.onMouseDragged(e);
		if (!pane_gui.isFocused() && !options_menu.isFocused() && !graph_object_panel.isFocused())
			plane.onMouseDragged(e);
	}
	
	@Override
	public void onMouseWheelMoved(MouseWheelEvent e) {
		plane.onMouseWheelMoved(e);
	}

	@Override
	public void onKeyPressed(KeyEvent e) {
		plane.onKeyPressed(e);
		pane_gui.onKeyPressed(e);
		options_menu.onKeyPressed(e);
		graph_object_panel.onKeyPressed(e);
		
		if (Input.areKeysPressed(KeyEvent.VK_CONTROL, KeyEvent.VK_Z))
			undoAction();
		else if (Input.areKeysPressed(KeyEvent.VK_CONTROL, KeyEvent.VK_Y))
			redoAction();
	}

	@Override
	public void onKeyReleased(KeyEvent e) {
		plane.onKeyReleased(e);
		pane_gui.onKeyReleased(e);
		options_menu.onKeyReleased(e);
		graph_object_panel.onKeyReleased(e);
		processNewActions();
	}

	@Override
	public void onKeyTyped(KeyEvent e) {
		pane_gui.onKeyTyped(e);
		options_menu.onKeyTyped(e);
		graph_object_panel.onKeyTyped(e);
	}
	
	public void openGraphSavePrompt() {
		options_menu.openGraphSavePrompt();
	}

	private void processNewActions() {
		List<EntriesPanelAction> panel_actions = pane_gui.getUnprocessedActions();
		List<PlaneAction> plane_actions = plane.getUnprocessedActions();
		
		// se l'utente è già tornato indietro nelle azioni e ne fa un'altra cancella le azioni salvate precedentemente per poter
		// loggare quelle successive
		if (actions.size() != 0 && actions_index != actions.size()-1 && panel_actions.size() != 0) {
			actions.clear();
			actions_index = 0;
		}
		
		assert(panel_actions.size() == plane_actions.size());
		
		for (int idx = 0; idx < panel_actions.size(); idx++) {
			EntriesPanelAction panel_action = panel_actions.get(idx);
			PlaneAction plane_action = plane_actions.get(idx);
			GraphAction action = new GraphAction(plane_action, panel_action);
			actions.add(action);
		}	
		
		if (panel_actions.size() != 0)
			actions_index = actions.size()-1;
	}
	
	public CartesianPlane getPlane() { return plane; }
	
	public void undoAction() {
		if (actions_index < 0 || actions.isEmpty())
			return;
		actions.get(actions_index).undo(plane, pane_gui);
		actions_index--;
	}
	
	public void redoAction() {
		if (actions_index >= actions.size()-1)
			return;
		actions.get(actions_index+1).redo(plane, pane_gui);
		actions_index++;
	}
	
}
