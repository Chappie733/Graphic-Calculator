package math;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Stroke;

import org.json.simple.JSONObject;

import gfx.Camera;
import math.primitives.Vector2d;
import math.primitives.Vector2i;
import utils.Assets;
import utils.JSONUtils;
import utils.Utils;

enum GridType {
	CARTESIAN,
	POLAR,
	ISOMETRIC;
		
	static GridType getType(String name) {
		for (GridType type : GridType.values())
			if (type.name().equals(name))
				return type;
		return null;
	}
	
}


public class Grid {
	
	private Camera camera;
	
	private GridType type;
	private int grid_density;
	private Color color;
	private boolean drawn;
	
	private BasicStroke stroke;
	
	public Grid(Camera camera, int density) {
		this.camera = camera;
		type = GridType.CARTESIAN;
		grid_density = density;
		color = new Color(0, 0, 0, 30);
		stroke = new BasicStroke(2);
		drawn = true;
	}

	public Grid(Camera camera) {
		this.camera = camera;
		type = GridType.CARTESIAN;
		grid_density = 2;
		color = new Color(0, 0, 0, 30);
		stroke = new BasicStroke(2);
		drawn = true;
	}

	public void render(Graphics2D g) {
		if (!drawn)
			return;
		Font prev_font = g.getFont();
		Color prev_color = g.getColor();
		Stroke prev_stroke = g.getStroke();
		
		double exponent = Math.floor(Utils.log(119/(camera.getScale()), 2));
		double graph_step_size = Math.pow(2, exponent)/grid_density;

		g.setFont(Assets.getPresetFont("graph"));
		g.setColor(color);
		g.setStroke(stroke);

		drawGrid(g, graph_step_size);
		
		g.setColor(prev_color);
		g.setFont(prev_font);
		g.setStroke(prev_stroke);
	}
	
	private void drawGrid(Graphics2D g, double graph_step_size) {
		double len = graph_step_size; // lunghezza (nel grafico) tra uan tacca e l'altra
		double screen_x_start = Math.abs(camera.getScreenLength(camera.getGraphX(0)%len)); // x (nello schermo) della prima tacca sull'asse x 
		double screen_y_start = Math.abs(camera.getScreenLength(camera.getGraphY(0)%len)); // y (nello schermo) della prima tacca sull'asse y
		
		double scr_len = camera.getPreciseScreenLength(len); // lunghezza sullo schermo tra una tacca e l'altra
		
		switch (type) {
		case CARTESIAN: drawCartesianGrid(g, screen_x_start, screen_y_start, scr_len); break;
		case POLAR: drawPolarGrid(g, screen_x_start, len); break;
		case ISOMETRIC: drawIsometricGrid(g, screen_x_start, len, scr_len); break;
		}
	}
	
	private void drawPolarGrid(Graphics2D g, double x_start, double len) {		
		Vector2d furthest_corner = camera.getFurthestCornerFromOrigin();
		
		double graph_x_start = camera.getGraphX(x_start);
		double fc_gdist = furthest_corner.getMagnitude(); // distanza nel grafico del margine più lontano dall'origine mostrato sullo schermo
		
		double graph_w = camera.getGraphLength(camera.getWinSize().x);
		int n = (int) Math.ceil(graph_w/len);
		double graph_x_end = graph_x_start + n*len;
		
		if (furthest_corner.x > 0) {
			int k = (int) Math.ceil((fc_gdist - graph_x_start)/len);
			graph_x_end = graph_x_start + k*len;
		}
		else if (furthest_corner.x < 0) {
			int k = (int) Math.ceil((fc_gdist+graph_x_start)/len);
			graph_x_start -= k*len;
		}
		
		double screen_x_start = camera.getScreenX(graph_x_start);
		double screen_x_end = camera.getScreenX(graph_x_end);
		double scr_len = camera.getPreciseScreenLength(len);
		
		int screen_haxis_y = camera.getScreenY(0); // y sullo schermo dell'asse orizzontale
		int screen_yaxis_x = camera.getScreenX(0); // x sullo schermo dell'asse verticale
		for (double x = screen_x_start; x < screen_x_end; x += scr_len) {
			int radius = (int) Math.round(Math.abs(x-screen_yaxis_x));
			g.drawArc(screen_yaxis_x-radius, screen_haxis_y-radius, 2*radius, 2*radius, 0, 360);
		}
	}
	
	private void drawCartesianGrid(Graphics2D g, double screen_x_start, double screen_y_start, double scr_len) {
		Vector2i win_size = camera.getWinSize();		
		for (double x = screen_x_start; x < win_size.getX(); x += scr_len)
			g.drawLine((int) x, 0, (int) x, win_size.getY());
		for (double y = screen_y_start; y < win_size.getY(); y += scr_len)			
			g.drawLine(0, (int) y, win_size.getX(), (int) y);
	}
	
	private void drawIsometricGrid(Graphics2D g, double screen_x_start, double len, double scr_len) {
		Vector2i win_size = camera.getWinSize();
		Vector2d bl_corner = camera.getGraphPosition(new Vector2i(0, win_size.y)); // bottom - left corner
		Vector2d br_corner = camera.getGraphPosition(new Vector2i(win_size.x, win_size.y)); // bottom - right corner
		Vector2d tr_corner = camera.getGraphPosition(new Vector2i(win_size.x, 0)); // top - right corner
		Vector2d tl_corner = camera.getGraphPosition(Vector2i.zeros()); // top - left corner
		
		double sqrt3 = Math.sqrt(3);
		
		// LINEE CON COEFFICIENTE ANGOLARE NEGATIVO (per questo ho messo 'n' nel nome)
		double xn_start = bl_corner.x + sqrt3*bl_corner.y;
		double xn_end = tr_corner.x + sqrt3*tr_corner.x;
		double first_tick_xn = len*(int) Math.floor(xn_start/len);
		
		for (double xi = first_tick_xn; xi < xn_end; xi += len) {
			double yi = (xi - bl_corner.x)/sqrt3;
			double x2 = xi - sqrt3*bl_corner.y;
			
			int yi_scr = camera.getScreenY(yi);
			int x2_scr = camera.getScreenX(x2);
			
			g.drawLine(0, yi_scr, x2_scr, win_size.y);
		}
		
		// LINEE CON COEFFICIENTE ANGOLARE POSITIVO (per questo ho messo 'p' nel nome)
		double xp_start = tl_corner.x - sqrt3*tl_corner.y;
		double xp_end = br_corner.x - sqrt3*br_corner.y;
		double first_tick_xp = len*(int) Math.floor(xp_start/len);
		
		for (double xi = first_tick_xp; xi < xp_end; xi += len) {
			double yi = (tl_corner.x - xi)/sqrt3;
			double x2 = xi + sqrt3*tl_corner.y;
			
			int yi_scr = camera.getScreenY(yi);
			int x2_scr = camera.getScreenX(x2);
			
			g.drawLine(0, yi_scr, x2_scr, 0);
		}
		
		for (double x = screen_x_start; x < win_size.getX(); x += scr_len)
			g.drawLine((int) x, 0, (int) x, win_size.getY());
		
	}
	
	public void setGridVisible(boolean visible) { this.drawn = visible; }
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject info = new JSONObject();
		JSONUtils.saveRGBAColor(info, "grid-color", color);
		info.put("type", type.toString());
		info.put("thickness", stroke.getLineWidth());
		info.put("enabled", drawn);
		info.put("density", grid_density);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		if (info.containsKey("thickness")) {
			int thickness = ((Double) info.get("thickness")).intValue();
			stroke = new BasicStroke(thickness);		
		}
		if (info.containsKey("color"))
			color = JSONUtils.getColor(info, "color");
		
		if (info.containsKey("enabled"))
			drawn = (boolean) info.get("enabled");
		
		// altrimenti il valore rimane quello specificato nel costruttore, solitamente nel secondo, cio
		if (info.containsKey("density"))
			grid_density = ((Double) info.get("density")).intValue();
		
		if (info.containsKey("grid-type")) {
			String type_name = (String) info.get("type");
			type = GridType.getType(type_name);
		}
		if (info.containsKey("opacity")) {
			int opacity = ((Double) info.get("opacity")).intValue();
			color = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
		}
	}
	
	public int getDensity() { return grid_density; }
	
	public static Grid loadGrid(JSONObject info, Camera camera) {
		Grid grid = new Grid(camera);
		grid.loadJSONInfo(info);
		return grid;
	}
	
}
