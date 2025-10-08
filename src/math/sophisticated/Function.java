package math.sophisticated;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.HashMap;

import gfx.Camera;
import math.CartesianPlane;
import math.PlaneObject;
import math.gfx.PathRenderer;
import math.gfx.PathStroke;
import math.primitives.Vector2i;
import math.representation.Expression;
import utils.ArrayUtils;
import utils.Assets;
import utils.RenderUtils;
import utils.Utils;

public class Function extends PlaneObject {
	public static final int STEP_SIZE = 5;
	
	private Expression expr;
	// lista di variabili definite esternamente, aggiornata tramite onExternalEntryChange()
	private HashMap<String, Double> used_vars_values;
	private String variable; // la variabile principale usata dalla funzione, come "x" in "f(x)=3x"
	private PathRenderer renderer;
	
	public Function(String expression, int id, Color color, CartesianPlane plane) throws Exception {
		super(expression, id, color, plane);
		renderer = new PathRenderer(PathRenderer.CURVE);
	}
	
	public Function(CartesianPlane plane) { 
		super(plane); 
		renderer = new PathRenderer(PathRenderer.CURVE);
	}
	
	// carica le informazioni della funzione (nome, variabile e espressione) a seconda della stringa passata,
	// che deve essere qualcosa del tipo "f(x) = x^2 + 1"
	public void loadInfo(String expression) throws Exception {
		int main_equal_idx = expression.indexOf('=');
		if (main_equal_idx == -1)
			throw new Exception(String.format("Invalid expression passed to function \"%s\": '=' sign missing\n", expression));
		
		// il lato dell'espressione della funzione "f(x)"
		String def_side = expression.substring(0, main_equal_idx);
		String func_side = expression.substring(main_equal_idx+1, expression.length()); // il lato della funzione vera e propria che la definisce
		
		used_variables = PlaneObject.getUsedVariables(def_side, plane);
		
		int parenthesis_idx = def_side.indexOf('(');
		if (parenthesis_idx == -1) 
			throw new Exception(String.format("Invalid expression passed to function \"%s\": variable not specified\n", expression));
		
		String parenthesis_content = Utils.getParenthesisContent(def_side, parenthesis_idx);
		if (parenthesis_content.length() != 1) 
			throw new Exception(String.format("Invalid expression passed to function \"%s\": invalid variable specification\n", expression));
		
		char main_var = parenthesis_content.charAt(0);
		this.variable = String.valueOf(main_var);
		
		this.name = def_side.substring(0, parenthesis_idx);
		if (!isNameValid(name)) {
			String substitute_name = plane.getFirstPlaneObjectValidName();
			if (!substitute_name.isBlank())
				name = substitute_name;
			else 
				throw new Exception(String.format("Invalid name given to PlaneObject: \"%s\"", name));
		}		
		used_vars_values = plane.getDefinedConstants(used_variables);
		
		if (used_vars_values.containsKey(variable))
			used_vars_values.remove(variable);		
		
		expr = new Expression();
		expr.addVariable(main_var);
		expr.addAllVariables(ArrayUtils.toCharArray(used_variables));
		expr.build(func_side, plane.getDefinedFunctions());
	}
	
	public void draw(Graphics2D g, Camera camera) {
		Color prev_color = g.getColor();
		
		int idx = 0;
		int num_steps = (int) Math.ceil(camera.getWinSize().getX()/STEP_SIZE);
		g.setColor(render_settings.color);		
		HashMap<String, Double> vals = new HashMap<String, Double>(used_vars_values);
		Vector2i points[] = new Vector2i[num_steps];
		
		vals.put("__integral_step_size", camera.getGraphLength(STEP_SIZE));
		
		while (idx < num_steps) {
			int screen_x = idx*STEP_SIZE;
			double graph_x = camera.getGraphX(screen_x);
			vals.put(variable, graph_x);		
			
			double graph_y = expr.getValue(vals);
			int screen_y = camera.getScreenY(graph_y);
			Vector2i point = new Vector2i(screen_x, screen_y);
			boolean in_domain = !Double.isNaN(graph_y) && !Double.isInfinite(graph_y);
			
			if (in_domain)
				points[idx] = point;
			
			idx++;
		}

		renderer.setPoints(points);
		renderer.render(g);
		
		if (render_settings.label_shown) {
			int scr_x = (camera.getWinSize().getX()-g.getFontMetrics().stringWidth(name))/2;
			vals.put(variable, camera.getGraphX(scr_x));
			int graph_name_ypos = camera.getScreenY(expr.getValue(vals));
			Font font = Assets.getPresetFont("graph objects");
			RenderUtils.drawString(g, name, scr_x, graph_name_ypos-font.getSize()*2, font);
		}
		
		g.setColor(prev_color);
	}
	
	public void setPathType(PathStroke stroke) {
		super.setPathType(stroke);
		renderer.setStroke(stroke);
	}
	
	public boolean isInDomain(double val) {
		double graph_val = getValue(val);
		return !Double.isNaN(graph_val) && !Double.isInfinite(graph_val);
	}
	
	public String getText() { return expr.getExpression(); }
	
@Override
	public String getLaTeXText() {
		return "%s(%s) = %s".formatted(name, variable, expr.toLaTeXString());
	}
	
	
	public double getValue(HashMap<String, Double> variables) {
		return expr.getValue(variables);
	}

	// tiene già conto delle variabili già definite nel piano
	public double getValue(double value) {
		HashMap<String, Double> vars = new HashMap<String, Double>(used_vars_values);
		vars.put(this.variable, value);
		vars.put("__integral_step_size", plane.getCamera().getGraphLength(STEP_SIZE));
		return expr.getValue(vars);
	}
	
	@Override
	public boolean onExternalEntryChange() { 
		boolean entry_change = super.onExternalEntryChange();
		if (entry_change)
			used_vars_values = plane.getDefinedConstants(used_variables); // aggiorna i valori di tutte le variabili
		
		return entry_change;
	}

	@Override
	protected boolean isOnObject(int screen_x, int screen_y) {
		Camera plane_camera = plane.getCamera();
		double corresponding_graph_x = plane_camera.getGraphX(screen_x);
		double corresponding_graph_y = getValue(corresponding_graph_x);
		if (Double.isNaN(corresponding_graph_y) || Double.isInfinite(corresponding_graph_y))
			return false;
		
		int function_screen_y = plane_camera.getScreenY(corresponding_graph_y);
		return Math.abs(function_screen_y - screen_y) < 10;
	}
	
	public Expression getExpression() {
		return expr;
	}
	
}
