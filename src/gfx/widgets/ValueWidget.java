package gfx.widgets;

import org.json.simple.JSONObject;

// un widget che deve codificare un valore, utilizzabile poi come settaggio o in un altra parte del programma
public abstract class ValueWidget extends Widget {

	protected String value_name;
	
	public ValueWidget(int x, int y, int w, int h, String name, int priority) {
		super(x, y, w, h, name, priority);
	}
	
	public ValueWidget(int x, int y, int w, int h, String name) {
		super(x, y, w, h, name);
	}
	
	public ValueWidget() {}
	
	// ritorna il valore preso in input dal widget, può essere un colore, un testo, un numero o altro
	public abstract Object getValue();
	
	@SuppressWarnings("unchecked")
	@Override
	public JSONObject getJSONInfo() {
		JSONObject obj = super.getJSONInfo();
		if (value_name != null)
			obj.put("value-name", value_name);
		return obj;
	}
	
	@Override
	public void loadJSONInfo(JSONObject info) {
		super.loadJSONInfo(info);
		if (info.containsKey("value-name"))
			value_name = (String) info.get("value-name");
		else 
			value_name = name;
	}
	
	// aggiunge l'informazione sul proprio valore nell'oggetto json passato
	@SuppressWarnings("unchecked")
	public void addValueInfo(JSONObject obj) {
		obj.put(value_name, getValue());
	}
	
}
