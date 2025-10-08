package math;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.event.MouseEvent;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import engine.Input;
import gfx.Camera;
import math.gfx.PathStroke;
import math.gfx.PlaneObjectRenderSettings;
import math.representation.Expression;
import math.sophisticated.Constant;
import math.sophisticated.Function;
import math.sophisticated.Point;
import math.sophisticated.Segment;
import math.sophisticated.Vector;
import utils.ArrayUtils;
import utils.Assets;
import utils.Utils;

/**
 * Classe che rappresenta un qualsiasi oggetto di un piano, che può essere una funzione, un punto, una costante, un poligono o una curva
 * e così via.
 * */
public abstract class PlaneObject {

	// numero identificativo dell'elemento, ogni oggetto in un grafico deve averne uno unico, combacia con l'indice
	// della textbox nella GUI che la esprime nella ScrollingPaneGUI in GraphViewState
	protected int id;
	protected String name;
	protected CartesianPlane plane;
	protected String[] used_variables;
	protected String expression;
	
	protected ObjectInteractionState state;
	
	protected PlaneObjectRenderSettings render_settings;
	
	public PlaneObject(String expression, int id, Color color, CartesianPlane plane) throws Exception {
		this.id = id;
		this.plane = plane;	
		this.expression = expression;
		this.render_settings = new PlaneObjectRenderSettings(color);
		state = ObjectInteractionState.DEFAULT;
		loadInfo(expression.replaceAll(" ", ""));
	}
	
	// usato solo in concomitanza con loadPlaneObject(JSONObject info, CartesianPlane plane);
	public PlaneObject(CartesianPlane plane) { 
		this.plane = plane; 
		this.render_settings = new PlaneObjectRenderSettings(Color.BLACK);
		state = ObjectInteractionState.DEFAULT;
	}
	
	/** stabilisce se un nome è valido per un oggetto del piano, i nomi utilizzabili devono essere lettere e non devono essere numeri */
	// TODO: permettere nomi più complessi --> adattare il caricamento delle espressioni per permettere variabili a più lettere?
	protected boolean isNameValid(String name) {
		for (int i = (int) '0'; i < (int) '9'; i++)
			if (name.indexOf(i) != -1)
				return false;
		return name.length() == 1 && !plane.isNameTaken(name, id);
	}
	
	protected void loadInfo(String expression) throws Exception {
		String[] components = expression.split("=");	
		if (components.length != 2)
			components = new String[] {plane.getFirstPlaneObjectValidName(), expression};
			
		used_variables = PlaneObject.getUsedVariables(components[1], plane);
		name = components[0];
		if (!isNameValid(name)) {
			String substitute_name = plane.getFirstPlaneObjectValidName();
			if (!substitute_name.isBlank())
				name = substitute_name;
			else 
				throw new Exception(String.format("Invalid name given to PlaneObject: \"%s\"", name));
		}
	}	
	
	public void render(Graphics2D g, Camera camera) {
		Stroke prev_stroke = g.getStroke();
		Color prev_color = g.getColor();
		switch (state) {
		case DEFAULT: g.setStroke(Assets.getStroke("thickness " + String.valueOf(render_settings.thickness))); break;
		case HOVERED: g.setStroke(Assets.getStroke("thickness " + String.valueOf(render_settings.thickness+1))); break;
		case SELECTED: g.setStroke(Assets.getStroke("thickness " + String.valueOf(render_settings.thickness+2))); break;
		}
		g.setColor(render_settings.color);
		draw(g, camera);
		g.setStroke(prev_stroke);
		g.setColor(prev_color);
	}
	
	// specificare il rendering vero e proprio di ogni elemento singolarmente
	public abstract void draw(Graphics2D g, Camera camera);
	
	public abstract String getLaTeXText();
	
	/** quando una delle "entrate" al grafico è cambiata, ritorna se il valore dell'entrata è ancora valido */
	public boolean onExternalEntryChange() {
		if (!isValid()) {
			render_settings.visible = false;
			return false;
		}
				
		return true;
	} 
	
	/** ritorna se l'oggetto, per come è definito, può avere un valore determinato */
	public boolean isValid() {
		String[] defined_vars = plane.getDefinedConstantsNames();
		for (String var :  used_variables) {
			if (ArrayUtils.indexOf(var, defined_vars) == -1) { // se la variabile (usata) non è più definita
				return false;
			}
		}
		return true;
	}
	
	/** se il valore dell'altra entrata nel grafico viene usata nell'oggetto */
	public boolean usesEntry(String entry_name) {
		if (ArrayUtils.indexOf(entry_name, used_variables) != -1)
			return true;
		
		for (String var : used_variables) {
			PlaneObject c = plane.getPlaneObject(var);
			if (c.usesEntry(entry_name))
				return true;
		}
		return false;
	} 
	
	public void onMouseReleased(MouseEvent e) {
		if (e.getButton() != Input.LEFT_MOUSE_BUTTON)
			return;
		
		if (isOnObject(e.getX(), e.getY()) && state != ObjectInteractionState.SELECTED)
			state = ObjectInteractionState.SELECTED;
		else
			state = ObjectInteractionState.DEFAULT;		
	}
	
	public void onMouseMoved(MouseEvent e) {
		if (isOnObject(e.getX(), e.getY())) {
			if (state == ObjectInteractionState.DEFAULT)
				state = ObjectInteractionState.HOVERED;
		}
		else if (state == ObjectInteractionState.HOVERED)
			state = ObjectInteractionState.DEFAULT;
	}
	
	protected abstract boolean isOnObject(int screen_x, int screen_y);
	
	public boolean isSelected() { return state == ObjectInteractionState.SELECTED; }
	public boolean isHovered() { return state == ObjectInteractionState.HOVERED; }
	public void setId(int id) { this.id = id; }
	public int getId() { return id; }
	public void setColor(Color color) { this.render_settings.color = Utils.toRGBA(color, render_settings.color.getAlpha()); }
	public Color getColor() { return this.render_settings.color; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public void setVisible(boolean visible) { 
		this.render_settings.visible = visible && isValid(); 
	}
	public boolean isVisible() { return render_settings.visible; }
	public PlaneObjectRenderSettings getRenderSettings() { return render_settings; }
	public void setPathType(PathStroke path_type) { render_settings.path_type = path_type; }
	// in scala da 0-255
	public void setOpacity(int opacity) { render_settings.setOpacity(opacity); }  
	public int getOpacity() { return (int) Math.round(render_settings.getOpacityPercentage()*255d/100d); }
	public int getThickness() { return render_settings.thickness; }
	public void setThickness(int thickness) { this.render_settings.thickness = thickness; }
	
	/** prova a caricare un PlaneObject dalla data espressione, se non è possibile ritorna null */
	public static PlaneObject loadPlaneObject(String expression, int id, Color color, CartesianPlane plane) {
		PlaneObject obj = null;
		try {
			obj = new Function(expression, id, color, plane);
			return obj;
		} catch (Exception e) {}
		try {
			obj = new Point(expression, id, color, plane);
			return obj;
		} catch (Exception e) {}
		try {
			obj = new Constant(expression, id, color, plane);
			return obj;
		} catch (Exception e) {}
		try {
			obj = new Segment(expression, id, color, plane);
			return obj;
		} catch (Exception e) {}
		try {
			obj = new Vector(expression, id, color, plane);
			return obj;
		} catch (Exception e) {}
		
		return obj;
	}
	
	/** data un'espressione con comandi o altro, ritorna tutte le variabili che l'espressione usa */
	public static String[] getUsedVariables(String expression, CartesianPlane plane) {
		return Expression.getUsedVariables(expression, plane.getDefinedConstantsNames());
	}
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject info = new JSONObject();
		info.put("id", id);
		info.put("name", name);
		info.put("visible", render_settings.visible);
		info.put("type", Utils.getClassName(getClass().getName()));
		info.put("expression", expression);
		
		JSONArray j_used_arr = new JSONArray();
		for (String used_var : used_variables)
			j_used_arr.add(used_var);
		info.put("used-variables", j_used_arr);
		
		JSONObject render_settings_info = render_settings.getJSONInfo();
		info.put("render-settings", render_settings_info);
		return info;
	}
	
	// chiamato ASSUMENDO CHE LE VARIABILI NECESSARIE SIANO GIA' DEFINITE IN PLANE!!!
	@SuppressWarnings("unchecked")
	public void loadJSONInfo(JSONObject info) {
		id = ((Long) info.get("id")).intValue();
		name = (String) info.get("name");
		expression = (String) info.get("expression");
		
		JSONArray j_used_arr = (JSONArray) info.get("used-variables");
		if (j_used_arr.size() != 0)
			used_variables = ArrayUtils.<String>toArray(j_used_arr);
		else
			used_variables = new String[0];
		
		try {
			loadInfo(expression);
		} catch (Exception e) { e.printStackTrace(); }
	
		JSONObject render_settings_info = (JSONObject) info.get("render-settings");
		render_settings.loadJSONInfo(render_settings_info);
	}
	
	public static PlaneObject loadPlaneObject(JSONObject info, CartesianPlane plane) {
		PlaneObject obj = null;
		String type = (String) info.get("type");
		
		switch (type) {
		case "Constant": obj = new Constant(plane); break;
		case "Function": obj = new Function(plane); break;
		case "Point": obj = new Point(plane); break;
		case "Segment": obj = new Segment(plane); break;
		case "Vector": obj = new Vector(plane); break;
		}
		
		obj.loadJSONInfo(info);
		return obj;
	}
	
}
