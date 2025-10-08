package math;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import engine.actions.plane.EmptyPlaneAction;
import engine.actions.plane.ObjectAddAction;
import engine.actions.plane.ObjectColorChangedAction;
import engine.actions.plane.ObjectOverwriteAction;
import engine.actions.plane.ObjectRemoveAction;
import engine.actions.plane.ObjectVisibilityToggledAction;
import engine.actions.plane.PlaneAction;
import gfx.Camera;
import math.primitives.Vector2i;
import math.sophisticated.Constant;
import math.sophisticated.Function;
import utils.ArrayUtils;
import utils.Assets;
import utils.JSONUtils;
import window.Window;

public class CartesianPlane {

	private Camera camera;
	private List<PlaneObject> objects; // da cambiare in futuro con lista di classe astratta GraphEntry
	private Grid main_grid, second_grid;
	private CartesianAxes axes;
	
	// lista di azioni effettuate (manualmente) sul grafico non ancora processate in GraphViewState, per ognuna di queste
	// viene inoltre generata in GraphEntriesPanel una corrispondente lista di EntriesPanelAction
	private List<PlaneAction> unprocessed_actions;
	
	private Color background_color;
	
	public CartesianPlane(Vector2i win_size) {
		camera = new Camera(win_size);
		objects = new ArrayList<PlaneObject>();
		main_grid = new Grid(camera, 2);
		second_grid = new Grid(camera, 4);
		axes = new CartesianAxes(camera);
		
		unprocessed_actions = new LinkedList<PlaneAction>();
		background_color = new Color(240, 240, 240);
	}
	
	public void render(Graphics2D g) {
		Color prev_color = g.getColor();
		g.setColor(background_color);
		Vector2i win_size = camera.getWinSize();
		g.fillRect(0, 0, win_size.x, win_size.y);
		g.setColor(prev_color);
		
		Font prev_font = g.getFont();
		g.setFont(Assets.getPresetFont("graph"));
		
		main_grid.render(g);
		second_grid.render(g);
		axes.render(g);
		
		// disegna gli oggetti sullo schermo
		for (int idx = 0; idx < objects.size(); idx++) {
			PlaneObject entry = objects.get(idx);
			if (entry.isVisible())
				entry.render(g, camera);
		}
		
		g.setFont(prev_font);
	}

	
	// se la funzione con il dato id è già presente, la rimpiazza con quella passata
	// se non è presente, la aggiunge al grafico
	// ATTENZIONE: A QUESTA FUNZIONE DEVE SEMPRE ESSERE ASSOCIATA L'AGGIUNTA DI UNA AZIONE
	public int[] setEntry(String expression, int entry_id) throws Exception {
		if (expression.isBlank())
			return removeEntry(entry_id);
		
		expression = expression.replaceAll(" ", "");
		int index = getEntryIdx(entry_id);
		String past_name = "";
		Color color = Color.black;
		PlaneObject new_obj;
		if (index != -1) {
			past_name = objects.get(index).getName();
			color = objects.get(index).getColor();
			new_obj = PlaneObject.loadPlaneObject(expression, entry_id, color, this);
		}
		else
			new_obj = PlaneObject.loadPlaneObject(expression, entry_id, Color.BLACK, this);			
		
		if (new_obj == null) {
			unprocessed_actions.add(new EmptyPlaneAction());
			throw new Exception();
		}
			
		// se è stata sostituita un entry già prima presente
		if (index != -1) {
			PlaneObject overwritten_obj = objects.get(index); // l'oggetto sostituito
			unprocessed_actions.add(new ObjectOverwriteAction(new_obj, overwritten_obj));
			objects.set(index, new_obj);
			return onEntryChanged(past_name);
		}
		
		objects.add(new_obj);
		unprocessed_actions.add(new ObjectAddAction(new_obj));
		return new int[]{};
	}
	
	// inserisce l'oggetto specificato stesso senza fare alcun controllo e senza salvare la cosa come un'azione, se un oggetto
	// con lo stesso id è già specificato lo sovrascrive
	public void pushEntry(PlaneObject plane_obj) {
		int index = getEntryIdx(plane_obj.getId());
		if (index != -1)
			objects.set(index, plane_obj);
		else
			objects.add(plane_obj);
		onEntryChanged(plane_obj.getName());
	}
	
	public void setEntryColor(int id, Color color) {
		PlaneObject obj = getPlaneObject(id);
		if (obj == null)
			return;
		
		unprocessed_actions.add(new ObjectColorChangedAction(obj, obj.getColor(), color));
		obj.setColor(color);
	}
	
	public void setEntryVisibility(int id, boolean visible) {
		PlaneObject obj = getPlaneObject(id);
		unprocessed_actions.add(new ObjectVisibilityToggledAction(obj, visible));
		
		if (obj != null)
			obj.setVisible(visible);
	}

	// aggiunge l'oggetto passato al piano con l'id specificato nell'istanza, spostando però gli oggetti seguenti ad un id maggiore,
	// in poche parole questa funzione è l'opposto di removEntry[]
	public void insertEntry(PlaneObject obj) {
		objects.add(obj);
		for (int idx = 0; idx < objects.size(); idx++) {
			PlaneObject object = objects.get(idx);
			int obj_id = object.getId();
			if (obj_id > obj.getId())
				object.setId(obj_id - 1);
		}
	}
	
	// rimuove la entry con l'id dato
	public int[] removeEntry(int id) {
		int index = getEntryIdx(id);
		if (index != -1) {
			String name = objects.get(index).getName();
			
			for (int idx = index+1; idx < objects.size(); idx++) {
				PlaneObject obj = objects.get(idx);
				obj.setId(obj.getId()-1);
			}
			
			unprocessed_actions.add(new ObjectRemoveAction(objects.get(index)));
			objects.remove(index);
			return onEntryChanged(name);
		}
		
		unprocessed_actions.add(new EmptyPlaneAction());
		return new int[]{};
	}
	
	// rimuove la entry con l'id dato salvando l'azione solo se specificato
	public int[] removeEntry(int id, boolean log_action) {
		int indices[] = removeEntry(id);
		if (!log_action)
			unprocessed_actions.remove(unprocessed_actions.size()-1);
		return indices;
	}
	
	// fa si che gli oggetti del piano si aggiornino quando una delle variabili usate è cambiata, e nel mentre ritorna gli id 
	// dei componenti del piano che non hanno più una delle variabili di riferimento usate
	private int[] onEntryChanged(String entry_name) {
		LinkedList<Integer> invalid_objects_ids = new LinkedList<Integer>();

		for (PlaneObject obj : objects) {
			boolean uses_entry = obj.usesEntry(entry_name);
			boolean invalid = !obj.onExternalEntryChange();
		
			if (uses_entry && invalid && !obj.getName().equals(entry_name))
				invalid_objects_ids.add(obj.getId());			
		}

		// converte la lista dei PlaneObject con id invalidi in un vettore e lo ritorna come risultato della funzione
		return invalid_objects_ids.stream().mapToInt(Integer::intValue).toArray();
	}
	
	// TODO: aggiungere la ricerca con lettere greche
	public String getFirstPlaneObjectValidName() {
		for (char ch = 'a'; ch < 'z'; ch++) {
			String name_lowercase = String.valueOf(ch);
			String name_uppercase = String.valueOf((char) ((int) ch+32));
			if (!isNameTaken(String.valueOf(name_lowercase), -1))
				return name_lowercase;
			else if (!isNameTaken(String.valueOf(name_uppercase), -1))
				return name_uppercase;
		}
		return "";
	}
	
	// ritorna l'indice nella lista functions della funzione con l'id func_id;
	// se tale funzione non è presente nella lista ritorna -1
	private int getEntryIdx(int entry_id) {
		for (int idx = 0; idx < objects.size(); idx++)
			if (objects.get(idx).getId() == entry_id)
				return idx;
		return -1;
	}
	
	// ritorna l'elemento del piano corrispondente ai widgets nella GUI con l'id specificato
	@SuppressWarnings("unchecked")
	public <T extends PlaneObject> T getPlaneObject(int id) {
		for (PlaneObject obj : objects)
			if (obj.getId() == id)
				return (T) obj;
		return null;
	}
	
	@SuppressWarnings("unchecked")
	public <T extends PlaneObject> T getPlaneObject(String name) {
		for (PlaneObject obj : objects)
			if (obj.getName().equals(name))
				return (T) obj;
		return null;
	}
	
	public HashMap<String, Double> getDefinedConstants(String[] names) {
		HashMap<String, Double> constants = new HashMap<String, Double>();
		// carica prima le constanti puramente numeriche, che potrebbero poi essere usate nelle definizioni delle altre
		for (PlaneObject obj : objects) {
			int names_idx = ArrayUtils.indexOf(obj.getName(), names);
			if (names_idx == -1) // se il nome non è uno di quello delle variabili richieste
				continue;
			
			if (obj instanceof Constant)
				constants.put(obj.getName(), ((Constant) obj).getValue());
		}
		return constants;
	}
	
	public Function[] getDefinedFunctions() {
		ArrayList<Function> functions = new ArrayList<Function>();
		for (PlaneObject obj : objects)
			if (obj instanceof Function)
					functions.add((Function) obj);
		
		return functions.toArray(new Function[0]);
	}
	
	public String[] getDefinedConstantsNames() {
		LinkedList<String> names = new LinkedList<String>();
		for (PlaneObject obj : objects)
			if (obj instanceof Constant)
				names.add(obj.getName());
		return names.toArray(new String[]{});
	}
	
	// ritorna se il nome è già usato da un PlaneObject con id diverso da ignored_id
	// l'ignored_id serve perchè così se uno conferma una textbox con già qualcosa dentro ignora il nome di quella cosa in quanto
	// è rimasto uguale
	public boolean isNameTaken(String name, int ignored_id) {
		for (PlaneObject obj : objects)
			if (obj.getName().equals(name) && obj.getId() != ignored_id)
				return true;
		return false;
	}
	
	public boolean isVariableDefined(String variable_name) {
		for (PlaneObject obj : objects)
			if (obj.getName().equals(variable_name))
				return true;
		return false;
	}
	
	public void addPlaneObject(PlaneObject obj) {
		if (obj == null)
			return;
		
		objects.add(obj);
		// per aggiornare i valori e la validità delle altre variabili in seguito a quella nuova inserita
		onEntryChanged(obj.getName());
	}
	
	public int[] getInvalidIndices() {
		LinkedList<Integer> invalid_indices = new LinkedList<Integer>();
		for (PlaneObject obj : objects)
			if (!obj.isValid())
				invalid_indices.add(obj.getId());
		return invalid_indices.stream().mapToInt(Integer::intValue).toArray();
	}
	
	public boolean isEntryValid(int entry_id) {
		int idx = getEntryIdx(entry_id);
		if (idx == -1)
			return false;
		
		return objects.get(idx).isValid();
	}
	
	public void onKeyPressed(KeyEvent e) {
		camera.onKeyPressed(e);
	}
	
	public void onKeyReleased(KeyEvent e) {
		camera.onKeyPressed(e);
	}
	
	public void onMousePressed(MouseEvent e) {
		camera.onMousePressed(e);
	}
	
	public void onMouseReleased(MouseEvent e) {
		for (PlaneObject obj : objects)
			obj.onMouseReleased(e);
	}
	
	public void onMouseDragged(MouseEvent e) {
		camera.onMouseDragged(e);
	}
	
	public void onMouseWheelMoved(MouseWheelEvent e) {
		camera.onMouseWheelMoved(e);
	}
	
	public void onMouseMoved(MouseEvent e) {
		for (PlaneObject obj : objects)
			obj.onMouseMoved(e);
	}
	
	// sposta tutti gli oggetti dal dato id (incluso) in poi di uno in basso
	public void shiftWidgetIds(int id) {
		for (PlaneObject obj : objects)
			if (obj.getId() >= id)
				obj.setId(obj.getId()+1);
	}
	
	public PlaneObject getSelectedObject() {
		for (PlaneObject obj : objects)
			if (obj.isSelected())
				return obj;
		return null;
	}
	
	public PlaneObject getHoveredObject() { 
		for (PlaneObject obj : objects)
			if (obj.isHovered())
				return obj;
		return null;
	}
	
	@SuppressWarnings("unchecked")
	public JSONObject getJSONInfo() {
		JSONObject info = new JSONObject();
		info.put("camera", camera.getJSONInfo());
		
		info.put("main-grid", main_grid.getJSONInfo());
		info.put("second-grid", second_grid.getJSONInfo());
		info.put("cartesian-axes", axes.getJSONInfo());

		// l'ordine rimane quello della lista "objects" anche nel file JSONArray
		JSONArray objects_arr = new JSONArray();
		for (PlaneObject obj : objects)
			objects_arr.add(obj.getJSONInfo());
		
		info.put("objects", objects_arr);
		
		return info;
	}
	
	public void loadJSONInfo(JSONObject info) {
		camera.loadJSONInfo((JSONObject) info.get("camera"));
		main_grid = Grid.loadGrid((JSONObject) info.get("main-grid"), camera);
		second_grid = Grid.loadGrid((JSONObject) info.get("second-grid"), camera);
		axes = CartesianAxes.loadCartesianAxes((JSONObject) info.get("cartesian-axes"), camera);
		
		JSONArray objects_arr = (JSONArray) info.get("objects");
		// vettore da riempire gradualmente con gli oggetti nei giusti indici, dato che l'idx di ogni elemento deve combaciare a quello
		// della rispettiva TextBox nella pane gui in GraphViewState. Da questo vettore si ricava objects trasformandolo in una lista
		PlaneObject[] obj_vec = new PlaneObject[objects_arr.size()];
		for (int idx = 0; idx < objects_arr.size(); idx++)
			loadPlaneObjectFromJSONInfo(objects_arr, idx, obj_vec);
		objects = ArrayUtils.toArrayList(obj_vec);	
	}
	
	@SuppressWarnings("unchecked")
	private void loadPlaneObjectFromJSONInfo(JSONArray objects_arr, int idx, PlaneObject[] obj_vec) {
		JSONObject obj_info = (JSONObject) objects_arr.get(idx);
		JSONArray jused_variables = (JSONArray) obj_info.get("used-variables");
		if (jused_variables.size() != 0) {
			String[] used_variables = ArrayUtils.<String>toArray(jused_variables);
			
			// per ogni variabile usata dall'oggetto, carica prima quella in modo da avere le variabili necessarie
			// a sua esse caricheranno quelle a loro necessarie fino a quando non saranno più dipendenti da altre
			for (String used_variable : used_variables) {
				if (!isVariableDefined(used_variable)) {
					for (int i = 0; i < objects_arr.size(); i++) {
						JSONObject obj = (JSONObject) objects_arr.get(i);
						String obj_name = (String) obj.get("name");
						if (obj_name.equals(used_variable)) {
							loadPlaneObjectFromJSONInfo(objects_arr, i, obj_vec);
							break;
						}
					}
					
				}
			}
		}
		
		PlaneObject plane_obj = PlaneObject.loadPlaneObject(obj_info, this);
		obj_vec[idx] = plane_obj;
	}
	
	// carica i settaggi specificati nel file json
	public void loadSettings(JSONObject settings) {
		JSONObject axes_settings = (JSONObject) settings.get("axes-");
		JSONObject main_grid_settings = (JSONObject) settings.get("main-grid-");
		JSONObject second_grid_settings = (JSONObject) settings.get("second-grid-");
		
		axes.loadJSONInfo(axes_settings);
		main_grid.loadJSONInfo(main_grid_settings);
		second_grid.loadJSONInfo(second_grid_settings);
		
		background_color = JSONUtils.getColor(settings, "background-color");
	}
	
	public Camera getCamera() { return camera; }
	
	// ritorna un'immagine della corrente visualizzazione del grafico
	public BufferedImage getCurrentViewImage(Window window) {
		BufferedImage image = new BufferedImage(window.getWidth(), window.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = (Graphics2D) image.createGraphics();
		graphics.setBackground(Color.WHITE);
		graphics.setColor(Color.WHITE);
		graphics.clearRect(0, 0, window.getWidth(), window.getHeight());
		this.render(graphics);
		graphics.dispose();
		return image;
	}
	
	public List<PlaneAction> getUnprocessedActions() { 
		// copia di unprocessed_actions
		List<PlaneAction> actions = new LinkedList<PlaneAction>(unprocessed_actions); 
		unprocessed_actions.clear();
		return actions; 
	}
	
	/**
	 * inserisce un'azione vuota a quelle non processate, chiamata in caso ci siano azioni della GUI che non corrispondono
	 * a cambiamenti sul grafico
	 */
	public void logEmptyAction() {
		unprocessed_actions.add(new EmptyPlaneAction());
	}
	
	/** Rimuove l'ultima azione introdotta */
	public void popAction() {
		unprocessed_actions.remove(unprocessed_actions.size()-1);
	}
	
}
