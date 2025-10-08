package math.sophisticated;

import java.awt.Color;
import java.awt.Graphics2D;

import gfx.Camera;
import math.CartesianPlane;
import math.PlaneObject;
import math.primitives.Vector2d;
import math.primitives.Vector2i;
import utils.Utils;

public class Segment extends PlaneObject {

	// posizioni (nel grafico) dei punti in questione
	private Vector2d a, b;
	private String a_name, b_name;
	
	public Segment(String expression, int id, Color color, CartesianPlane plane) throws Exception {
		super(expression, id, color, plane);
	}

	public Segment(CartesianPlane plane) { super(plane); }
	
	public void loadInfo(String expression) throws Exception {
		super.loadInfo(expression);
		
		String[] comps = expression.split("=");
		if (!comps[1].startsWith("LineSegment"))
			throw new Exception(String.format("Invalid text when trying to load a LineSegment: %s", comps[1]));
		
		String args[] = Utils.getParenthesisContent(comps[1], 11).split(",");
		if (args.length != 2)
			throw new Exception(String.format("The LineSegment command only takes in two arguments, but %d where passed", args.length));
		
		Point first_point = plane.<Point>getPlaneObject(args[0]);
		if (first_point == null)
			throw new Exception(String.format("The first argument passed in the LineSegment command (\"%s\") is not a point", args[0]));
		
		Point second_point = plane.<Point>getPlaneObject(args[1]);
		
		if (second_point == null)
			throw new Exception(String.format("The second argument passed in the LineSegment command (\"%s\") is not a point", args[1]));
		
		a = first_point.getPosition();
		a_name = args[0];
		
		b = second_point.getPosition();
		b_name = args[1];
	}
	
	@Override
	public void draw(Graphics2D g, Camera camera) {
		Vector2i start_draw_pos = camera.getScreenPosition(a);
		Vector2i end_draw_pos = camera.getScreenPosition(b);
		g.drawLine(start_draw_pos.x, start_draw_pos.y, end_draw_pos.x, end_draw_pos.y);
		
		Vector2i diff = Vector2i.div(Vector2i.sub(end_draw_pos, start_draw_pos), 2);
		double diff_mag = diff.getMagnitude();
		Vector2i text_pos = Vector2i.fromPolarCoordinates(diff_mag, diff.getAngle()+15/diff_mag);
		text_pos.add(start_draw_pos);
		
		if (render_settings.label_shown)
			g.drawString(name, text_pos.x, text_pos.y);
		
	}

	@Override
	public boolean onExternalEntryChange() {
		boolean entry_change = super.onExternalEntryChange();
		// se il valore è ancora valido aggiorna la posizione del punto
		if (entry_change) {
			a = plane.<Point>getPlaneObject(a_name).getPosition();
			b = plane.<Point>getPlaneObject(b_name).getPosition();
		}
		
		return entry_change;
	}
	
	@Override
	public boolean isOnObject(int screen_x, int screen_y) {
		Vector2i c_scr = new Vector2i(screen_x, screen_y);
		Vector2i a_scr = plane.getCamera().getScreenPosition(a);
		Vector2i b_scr = plane.getCamera().getScreenPosition(b);
		// trova le coordinate in modo che xb > xa, e yb sia la corrispondente coordinata nei due punti di xb, ya "" di xa
		double xb = Math.max(a_scr.x, b_scr.y);
		double yb = Math.max(a_scr.y, b_scr.y);
		double xa = (xb == b_scr.x)?a_scr.x:b_scr.x;
		double ya = (yb == b_scr.y)?a_scr.y:b_scr.y;
		
		double m = (yb-ya)/(xb-xa); // coefficiente angolare della retta passante per i due punti
		
		double ortho_dist = Math.abs(m*(xa-c_scr.x)+c_scr.y-ya)/Math.sqrt(m*m+1);
		double min_dist = Utils.min(Vector2i.dist(a_scr, c_scr), Vector2i.dist(b_scr, c_scr), ortho_dist);
		
		return min_dist < 10;
	}
	
	@Override
	public String getLaTeXText() {
		return "%s = \\overline{\\rm %s%s}".formatted(name, a_name, b_name);
	}
	
}
