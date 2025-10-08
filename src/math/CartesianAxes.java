package math;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Stroke;

import org.json.simple.JSONObject;

import gfx.Camera;
import math.primitives.Vector2i;
import utils.Assets;
import utils.JSONUtils;
import utils.RenderUtils;
import utils.Utils;

public class CartesianAxes {
	private static final int AXES_RECT_MIN = 4,
							 AXES_RECT_MAX = 8;
	private static final double AXES_STEP_SIZE = 1;

	private Camera camera;
	private boolean drawn;
	private Color color;
	
	private String vertical_tag, horizontal_tag;
	
	private BasicStroke stroke;
	
	public CartesianAxes(Camera camera) {
		this.camera = camera;
		drawn = true;
		color = Color.BLACK;
		horizontal_tag = "x";
		vertical_tag = "y";
		setThickness(3);
	}
	
	public void render(Graphics2D g) {
		if (!drawn)
			return;
		
		double exponent = Math.floor(Utils.log(119/(camera.getScale()*AXES_STEP_SIZE), 2));
		double graph_step_size = AXES_STEP_SIZE*Math.pow(2, exponent);
		
		Font prev_font = g.getFont();
		Color prev_color = g.getColor();
		Stroke prev_stroke = g.getStroke();
		
		int screen_xaxis_y = camera.getScreenY(0);
		int screen_yaxis_x = camera.getScreenX(0);
		
		g.setColor(color);
		g.setFont(Assets.getPresetFont("graph"));
		g.setStroke(stroke);
		
		g.drawLine(0, screen_xaxis_y, camera.getWinSize().getX(), screen_xaxis_y); // asse x
		g.drawLine(screen_yaxis_x, 0, screen_yaxis_x, camera.getWinSize().getY()); // asse y
		renderTicks(g, screen_xaxis_y, screen_yaxis_x, graph_step_size);	
		
		g.setFont(Assets.getPresetFont("default"));
		g.drawString(horizontal_tag, camera.getWinSize().getX()-50, screen_xaxis_y-25);
		g.drawString(vertical_tag, screen_yaxis_x+15, 50);
		
		g.setFont(prev_font);
		g.setColor(prev_color);
		g.setStroke(prev_stroke);
	}


	// disegna i "tick" negli assi x e y 
	private void renderTicks(Graphics2D g, int screen_xaxis_y, int screen_yaxis_x, double graph_step_size) {
		double graph_x_start = Math.abs(camera.getScreenLength(camera.getGraphX(0)%graph_step_size)); // x (nel grafico) della prima tacca sull'asse x 
		double graph_y_start = Math.abs(camera.getScreenLength(camera.getGraphY(0)%graph_step_size)); // y (nel grafico) della prima tacca sull'asse y
		
		int num_digits = Math.max(1, Utils.getNumDecimals(graph_step_size)-1);
		
		String first_tick_text = String.valueOf(Utils.round(camera.getGraphX(graph_x_start), num_digits));
		int width = g.getFontMetrics().stringWidth(first_tick_text);
		double offset = Math.max(camera.getPreciseScreenLength(graph_step_size), width+5); // spazio tra una tacca e l'altra sullo schermo
		
		Vector2i win_size = camera.getWinSize();

		for (double x = graph_x_start; x < win_size.getX(); x += offset) {
			if (Math.abs(x-screen_yaxis_x) <= offset/2) // salta la tacchetta dello 0 sulla x
				continue;
			int x_int = (int) Math.round(x);
			
			String tick_text = String.valueOf(Utils.round(camera.getGraphX(x), num_digits));
			int text_width = g.getFontMetrics().stringWidth(tick_text);
			g.fillRect(x_int-AXES_RECT_MIN/2, screen_xaxis_y-AXES_RECT_MAX/2, AXES_RECT_MIN, AXES_RECT_MAX);
			g.drawString(tick_text, x_int-text_width/2, screen_xaxis_y+AXES_RECT_MAX*2);
		}
		for (double y = graph_y_start; y < win_size.getY(); y += offset) {
			if (Math.abs(y-screen_xaxis_y) <= offset/2) // salta la tacchetta dello 0 sulla y
				continue;
			int y_int = (int) Math.round(y);
			
			String tick_text = String.valueOf(Utils.round(camera.getGraphY(y), num_digits));
			int text_width = g.getFontMetrics().stringWidth(tick_text);
			g.fillRect(screen_yaxis_x-AXES_RECT_MAX/2, y_int-AXES_RECT_MIN/2, AXES_RECT_MAX, AXES_RECT_MIN);
			g.drawString(tick_text, screen_yaxis_x-(text_width+10), y_int+AXES_RECT_MIN);
		}
		
		RenderUtils.drawString(g, "O", screen_yaxis_x-10, screen_xaxis_y+3, Assets.getPresetFont("graph"));
	}
	
	private void setThickness(int thickness) {
		stroke = new BasicStroke(thickness);
	}
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject obj = new JSONObject();
		JSONUtils.saveRGBAColor(obj, "axes-color", color);
		obj.put("drawn", drawn);
		obj.put("thickness", stroke.getLineWidth());
		obj.put("vertical-tag", vertical_tag);
		obj.put("horizontal-tag", horizontal_tag);
		return obj;
	}
	
	public void loadJSONInfo(JSONObject info) {
		drawn = (boolean) info.get("drawn");
		int thickness = ((Double) info.get("thickness")).intValue();
		setThickness(thickness);
		color = JSONUtils.getColor(info, "color");
		vertical_tag = (String) info.get("vertical-tag");
		horizontal_tag = (String) info.get("horizontal-tag");
		
		if (info.containsKey("opacity")) {
			int opacity = ((Double) info.get("opacity")).intValue();
			color = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
		}
	}
	
	public static CartesianAxes loadCartesianAxes(JSONObject info, Camera camera) {
		CartesianAxes axes = new CartesianAxes(camera);
		axes.loadJSONInfo(info);
		return axes;
	}
	
}
