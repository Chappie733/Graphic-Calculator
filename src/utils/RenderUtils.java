package utils;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

import math.primitives.Vector2d;
import math.primitives.Vector2i;
import utils.gfx.GaussianFilter;

public class RenderUtils {

	public static void renderCircledLine(Graphics2D g, Vector2i[] points, int circle_diameter) {
		double line_length = Vector2i.dist(points[0], points[1]);
		int num_circles = (int) Math.floor(line_length/(3*circle_diameter));

		// vettore nella direzione della linea da disegnare, non ho usato Vector2i per evitare di allocare memoria eccessiva
		// in una funzione che dovrebbe essere efficente
		double x_dir = (points[1].x-points[0].x)/line_length;
		double y_dir = (points[1].y-points[0].y)/line_length;
		
		for (int circle_idx = 0; circle_idx < num_circles; circle_idx++) {
			double segment_x_unit = x_dir * 3*circle_diameter;
			double segment_y_unit = y_dir * 3*circle_diameter;
			
			double circle_x = points[0].x + segment_x_unit * (circle_idx + 0.5d); // x di dove devo iniziare a disegnare il segmento
			double circle_y = points[0].y + segment_y_unit * (circle_idx + 0.5d);
			
			g.fillOval((int) circle_x, (int) circle_y, circle_diameter, circle_diameter);
		}
	}
	
	
	public static void renderCurve(Graphics2D g, Vector2i[] points) {
		float stroke_size = ((BasicStroke) g.getStroke()).getLineWidth();
		for (int idx = 0; idx < points.length-1; idx++) {
			Vector2i a = points[idx];
			Vector2i b = points[idx+1];
			// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
			if (a == null || b == null)
				continue;
			
			double dist = Math.sqrt((a.x-b.x)*(a.x-b.x) + (a.y-b.y)*(a.y-b.y));
			
			// distanza da cui si parte a disegnare la retta rispetto al punto a per evitare di ridisgnarci sopra,
			// che crea un effetto di curva "puntinata" se l'opacità non è completa
			int dx = (idx!=0)?(int) ((b.x-a.x)*stroke_size/dist):0;
			int dy = (idx!=0)?(int) ((b.y-a.y)*stroke_size/dist):0;
			
			g.drawLine(a.x+dx, a.y+dy, b.x, b.y);
		}
	}
	
	public static void renderSegmentedLine(Graphics2D g, Vector2i a, Vector2i b, double segment_size) {
		double line_length = Vector2i.dist(a, b);
		int num_segments = (int) Math.floor(line_length/segment_size);
		
		// vettore nella direzione della linea da disegnare, non ho usato Vector2i per evitare di allocare memoria eccessiva
		// in una funzione che dovrebbe essere efficente
		double x_dir = (b.x-a.x)/line_length;
		double y_dir = (b.y-a.y)/line_length;		
		
		for (int segment_idx = 0; segment_idx < num_segments; segment_idx++) {
			double segment_x_unit = x_dir * segment_size;
			double segment_y_unit = y_dir * segment_size;
			
			double segment_x = a.x + segment_x_unit * (segment_idx + 0.5d); // x di dove devo iniziare a disegnare il segmento
			double segment_y = a.y + segment_y_unit * (segment_idx + 0.5d);
			double segment_end_x = a.x + segment_x_unit * (segment_idx + 1);
			double segment_end_y = a.y + segment_y_unit * (segment_idx + 1);
			
			g.drawLine((int) segment_x, (int) segment_y, (int) segment_end_x, (int) segment_end_y);
		}
	}
	
	public static void renderSegmentedCurve(Graphics2D g, Vector2i[] points, double segment_size) {
		for (int start_point_idx = 0; start_point_idx < points.length-1; start_point_idx++) {
			Vector2i a = points[start_point_idx];
			// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
			if (a == null)
				continue;
			
			if (start_point_idx < points.length-2) {
				int next_reference_point_idx = start_point_idx+1;
				double delta = 0;
				while (delta < segment_size && next_reference_point_idx < points.length-1) {
					Vector2i point = points[next_reference_point_idx];
					// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
					if (point != null)
						delta = Vector2i.dist(a, point);
					next_reference_point_idx++;
				}
				
				Vector2i next = points[next_reference_point_idx];
				Vector2i next_prev = points[next_reference_point_idx-1];
				// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
				if (next == null || next_prev == null)
					continue;
				
				Vector2i delta_vec = Vector2i.sub(next_prev, a);
				Vector2d n = Vector2i.dir(next_prev, next);
				
				double gamma = delta_vec.x * n.x + delta_vec.y * n.y; // dot product
				double v = Math.sqrt(gamma*gamma + segment_size*segment_size - delta*delta) - gamma;
				Vector2i v_vec = Vector2i.mul(n, v);
				Vector2i next_segment_pos = Vector2i.add(next_prev, v_vec);
				Vector2i next_segment_end_pos = Vector2i.add(next_segment_pos, Vector2i.mul(n, segment_size));
				
				g.drawLine(next_segment_pos.x, next_segment_pos.y, next_segment_end_pos.x, next_segment_end_pos.y);
				start_point_idx = next_reference_point_idx;
			}
		}
	}
	
	public static void renderCircledCurve(Graphics2D g, Vector2i[] points, double circles_dist, int circle_diameter) {
		for (int start_point_idx = 0; start_point_idx < points.length-1; start_point_idx++) {
			Vector2i a = points[start_point_idx];
			// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
			if (a == null)
				continue;
			
			if (start_point_idx < points.length-2) {
				int next_reference_point_idx = start_point_idx+1;
				double delta = 0;
				while (delta < circles_dist && next_reference_point_idx < points.length-1) {
					Vector2i point = points[next_reference_point_idx];
					// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
					if (point != null)
						delta = Vector2i.dist(a, point);
					next_reference_point_idx++;
				}
				
				Vector2i next = points[next_reference_point_idx];
				Vector2i next_prev = points[next_reference_point_idx-1];
				// in certi casi se il punto non è nel dominio di una funzione che devo disegnare i punti potrebbero risultare null
				if (next == null || next_prev == null)
					continue;
				
				Vector2i delta_vec = Vector2i.sub(next_prev, a);
				Vector2d n = Vector2i.dir(next_prev, next);
				
				double gamma = delta_vec.x * n.x + delta_vec.y * n.y; // dot product
				double v = Math.sqrt(gamma*gamma + circles_dist*circles_dist - delta*delta) - gamma;
				Vector2i v_vec = Vector2i.mul(n, v);
				Vector2i next_circle_pos = Vector2i.add(next_prev, v_vec);
				
				g.fillOval(next_circle_pos.x, next_circle_pos.y, circle_diameter, circle_diameter);
				start_point_idx = next_reference_point_idx;
			}
		}
	}
	
	/** Disegna la stringa specificata nella data posizione, tenendo conto
	 * dei caratteri {@code \n} all'interno della stringa*/
	public static void drawString(Graphics2D g, String str, int x, int y) {
		int ascent = g.getFontMetrics().getAscent();
		String lines[] = str.split("\n");
		for (int idx = 0; idx < lines.length; idx++)
			g.drawString(lines[idx], x, y+g.getFontMetrics().getHeight()*idx + ascent);
	}
	
	/** Disegna la stringa specificata con il dato font e nella data posizione, tenendo conto
	 * dei caratteri {@code \n} all'interno della stringa*/
	public static void drawString(Graphics2D g, String str, int x, int y, Font font) {
		Font previous_font = g.getFont();
		g.setFont(font);
		int ascent = g.getFontMetrics().getAscent();
		String lines[] = str.split("\n");
		for (int idx = 0; idx < lines.length; idx++)
			g.drawString(lines[idx], x, y+g.getFontMetrics().getHeight()*idx + ascent);
		
		g.setFont(previous_font);		
	}
	
	// ritorna il font del dato nome, già presente sul sistema, con il dato stile e la data altezza
	public static Font getFont(String name, int style, int height) {
		double fontSize = 72.0 * height / Toolkit.getDefaultToolkit().getScreenResolution();
		return new Font(name, style, (int) fontSize);
	}
	
	// ritorna la lunghezza del testo passato in pixel quando viene disegnato sullo schermo con il dato font
	public static int getRenderWidth(String text, Font font, Graphics2D g) {
		Font previous_font = g.getFont();
		g.setFont(font);
		int render_width = g.getFontMetrics().stringWidth(text);
		g.setFont(previous_font);
		return render_width;
	}
	
	/** Ritorna il massimo numero di caratteri che un dato testo può avere con il dato font senza superare la lunghezza stabilita */
	public static int getMaxNumCharacters(String text, int width, Font font, Graphics2D g) {
		int num_chars = text.length()+1;
		int render_w = Integer.MAX_VALUE;
		do {
			num_chars--;
			render_w = getRenderWidth(text.substring(0, num_chars), font, g);
		} while (render_w > width);
		return num_chars;
	}
	
	public static int getMaxAdvance(Font font, Graphics2D g) {
		Font prev_font = g.getFont();
		g.setFont(font);
		int max_advance = g.getFontMetrics().getMaxAdvance();
		g.setFont(prev_font);
		return max_advance;
	}

	public static BufferedImage GaussianBlur(BufferedImage image, float radius, float strength) {
	    GaussianFilter gaussian = new GaussianFilter(radius, strength);
	    BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
	    gaussian.filter(image, result);
	    return result;
	}
	
	// ritorna una copia esatta dell'immagine passata come parametro
	public static BufferedImage getCopy(BufferedImage img) {
		int w = img.getWidth(), h = img.getHeight();
		BufferedImage copy = new BufferedImage(w, h, img.getType());
		int[] rgb = img.getRGB(0, 0, w, h, null, 0, w);
		copy.setRGB(0, 0, w, h, rgb, 0, w);
		return copy;
	}

	// disegna una freccia con l'oggetto Graphics2D passato dalle coordinate specificate dal vettore "start" a quelle in "end", entrambe specificate sullo schermo
	public static void drawArrow(Graphics2D g, Vector2i start, Vector2i end) {
		Vector2i diff_vec = Vector2i.sub(end, start);
		double screen_vector_mag = diff_vec.getMagnitude();
		double vec_angle = diff_vec.getAngle();
		double tick_length = 2*Math.log(screen_vector_mag+1);
		
		Vector2i arrow_tick_end0 = Vector2i.add(end, Vector2i.fromPolarCoordinates(tick_length, -Math.PI*3/4 + vec_angle));
		Vector2i arrow_tick_end1 = Vector2i.add(end, Vector2i.fromPolarCoordinates(tick_length, -Math.PI*5/4 + vec_angle));
		
		g.drawLine(end.x, end.y, arrow_tick_end0.x, arrow_tick_end0.y);
		g.drawLine(end.x, end.y, arrow_tick_end1.x, arrow_tick_end1.y);
	}
	
	// ritorna un'immagine con un valore pari a una media pesata tra a e b, dove amt rappresenta il progresso verso b da a
	public static BufferedImage InterpolateImages(BufferedImage a, BufferedImage b, double amt) {
		if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight() || a.getType() != b.getType()) {
			System.err.println("Invalid data passed to InterpolateImages: the two images must have the same sizes and data representation");
			return null;
		}
		int w = a.getWidth(), h = a.getHeight();
		
		int[] a_rgb = a.getRGB(0, 0, w, h, null, 0, w);
		int[] b_rgb = b.getRGB(0, 0, w, h, null, 0, w);
		
		int[] out_pixels = new int[a_rgb.length];
		
		BufferedImage lerped = new BufferedImage(a.getWidth(), a.getHeight(), a.getType());
		for (int y = 0; y < a.getHeight(); y++) {
			for (int x = 0; x < a.getWidth(); x++) {
				int a_col  = a_rgb[y*w + x];
				int b_col = b_rgb[y*w+x];
				
				// valori colore pixel corrispondente in a
				int a_alpha = ((a_col >> 24) & 0xff);
				int ar = ((a_col >> 16) & 0xff);
				int ag = ((a_col >> 8) & 0xff);
				int ab = (a_col & 0xff);

				// valori colore pixel corrispondente in b
				int b_alpha = ((b_col >> 24) & 0xff);
				int br = ((b_col >> 16) & 0xff);
				int bg = ((b_col >> 8) & 0xff);
				int bb = (b_col & 0xff);
				
				int red = (int) (ar*(1-amt) + br*amt);
				int green = (int) (ag*(1-amt) + bg*amt);
				int blue = (int) (ab*(1-amt) + bb*amt);
				int alpha = (int) (a_alpha*(1-amt) + b_alpha*amt);
				out_pixels[y*w+x] = (alpha << 24) | (red << 16) | (green << 8) | blue;
			}
		}
		
		lerped.setRGB(0, 0, w, h, out_pixels, 0, w);
		return lerped;
	}

	public static float getLatexIconHeight(int max_height) {
		return (max_height - 0.4315197f)/3.5836773f; 
	}
	
}
