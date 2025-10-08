package math.gfx;

import java.awt.Graphics2D;

import math.primitives.Vector2i;
import utils.RenderUtils;

public class PathRenderer {
	public static final int CURVE = 0,
							STRAIGHT_LINE = 1;
		
	// punti sullo schermo
	private Vector2i[] points;

	private PathStroke stroke;
	
	private double segment_size;
	private int circle_size;
	
	private int line_type;
	
	public PathRenderer(int line_type) {
		this.line_type = line_type;
		segment_size = 10;
		circle_size = 7;
		stroke = PathStroke.CONTINUOUS_LINE;
	}
	
	public void render(Graphics2D g) {
		if (line_type == CURVE)
			drawCurve(g);
		else if (line_type == STRAIGHT_LINE)
			drawLine(g);
		else
			System.err.println("Invalid line type specified in a PathRenderer Object!");
	}
	
	private void drawCurve(Graphics2D g) {
		switch (stroke) {
		case CONTINUOUS_LINE:
			RenderUtils.renderCurve(g, points);
			break;
		case SEGMENTED_LINE:
			RenderUtils.renderSegmentedCurve(g, points, segment_size);
			break;
		case CIRCLED:
			RenderUtils.renderCircledCurve(g, points, segment_size, circle_size);
			break;
		}
	}
	
	private void drawLine(Graphics2D g) {
		switch (stroke) {
		case CONTINUOUS_LINE:
			g.drawLine(points[0].x, points[0].y, points[1].x, points[1].y);
			break;
		case SEGMENTED_LINE:
			RenderUtils.renderSegmentedLine(g, points[0], points[1], segment_size);
			break;
		case CIRCLED:
			RenderUtils.renderCircledCurve(g, points, segment_size, circle_size);
			break;
		}
	}

	public void set(int line_type, Vector2i[] points) {
		this.line_type = line_type;
		this.points = points;
		
		if (line_type == STRAIGHT_LINE && points.length != 2)
			System.err.println("The mode \"STRAIGHT_LINE\" in PathRenderer is reserved for a line with only two points!");
			
	}
	
	public void setPoints(Vector2i[] points) { this.points = points; }
	public void setStroke(PathStroke stroke) { this.stroke = stroke; } 
	
}
