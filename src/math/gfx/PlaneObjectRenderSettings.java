package math.gfx;

import java.awt.Color;

import org.json.simple.JSONObject;

import utils.ArrayUtils;
import utils.JSONUtils;
import utils.Utils;

public class PlaneObjectRenderSettings {

	public Color color;
	public PathStroke path_type;
	public boolean label_shown;
	public boolean visible; // se l'oggetto, messo in un grafico, viene renderizzato o meno
	public int thickness;

	public PlaneObjectRenderSettings(Color color) {
		this.color = color;
		this.path_type = PathStroke.CONTINUOUS_LINE;
		this.label_shown = true;
		this.visible = true;
		thickness = 2;
	}

	public Color getColor() { return color; }
	public void setOpacity(int opacity) { this.color = Utils.toRGBA(color, opacity); } 
	public boolean isLabelVisible() { return label_shown; }
	public boolean isObjectVisible() { return visible; }
	public int getOpacityPercentage() { return (int) Math.round(color.getAlpha()*100/255d); }
	public int getThickness() { return thickness; } 
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject info = new JSONObject();
		JSONUtils.saveRGBColor(info, "color", color);
		int path_type_idx = ArrayUtils.indexOf(path_type, PathStroke.values());
		info.put("path-type", path_type_idx);
		info.put("label-visible", label_shown);
		info.put("visible", visible);
		info.put("thickness", thickness);
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		color = JSONUtils.getColor(info, "color");
		int path_type_idx = ((Long) info.get("path-type")).intValue();
		path_type = PathStroke.values()[path_type_idx];
		label_shown = (boolean) info.get("label-visible");
		thickness = ((Long) info.get("thickness")).intValue();
		visible = (boolean) info.get("visible");
	}
	
}
