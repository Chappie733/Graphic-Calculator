package utils;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class JSONUtils {

	// salva l'oggetto json passato in un file .json 
	public static void writeJSONFile(JSONObject obj, String filepath) {
		try {
			String project_dir = System.getProperty("user.dir")  + "\\";
			FileWriter writer = new FileWriter(project_dir + filepath);
			writer.write(obj.toJSONString());
			writer.close();
		} catch (IOException e) { e.printStackTrace(); }
	}
	
	// salva l'array json passato in un file .json 
	public static void writeJSONFile(JSONArray obj, String filepath) {
		try {
			String project_dir = System.getProperty("user.dir") + "\\";
			FileWriter writer = new FileWriter(project_dir + filepath);
			writer.write(obj.toJSONString());
			writer.close();
		} catch (IOException e) { e.printStackTrace(); }
	}

	// prova a caricare un oggetto json da un file .json
	public static JSONObject readJSONObject(String filepath) {
        JSONParser jsonParser = new JSONParser();
        try  {
    		String project_dir = System.getProperty("user.dir") + "\\";
        	FileReader reader = new FileReader(project_dir + filepath);
        	return (JSONObject) jsonParser.parse(reader);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
	}
	
	// prova a caricare un oggetto json da un file .json
	public static JSONObject readJSONObject(File file) {
        JSONParser jsonParser = new JSONParser();
        try  {
        	FileReader reader = new FileReader(file);
        	return (JSONObject) jsonParser.parse(reader);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
	}
	
	// prova a caricare un oggetto json da un file .json
	public static JSONArray readJSONArray(String filepath) {
		JSONParser jsonParser = new JSONParser();
		try  {
			String project_dir = System.getProperty("user.dir");
			FileReader reader = new FileReader(project_dir + filepath);
			return (JSONArray) jsonParser.parse(reader);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return null;
	}
		
	@SuppressWarnings("unchecked")
	public static <T> JSONArray toJSONArray(T[] arr) {
		JSONArray j_arr = new JSONArray();
		for (T obj : arr)
			j_arr.add(obj);
		return j_arr;
	}
	
	@SuppressWarnings("unchecked")
	public static <T> JSONArray toJSONArray(List<T> arr) {
		JSONArray j_arr = new JSONArray();
		for (T obj : arr)
			j_arr.add(obj);
		return j_arr;
	}
	
	@SuppressWarnings("unchecked")
	public static <T> ArrayList<T> toList(JSONArray arr) {
		ArrayList<T> list = new ArrayList<T>();
		for (Object obj : arr)
			list.add((T) obj);
		return list;
	}
	
	// aggiunge all'oggetto passato una entry con come nome il nome passato e come valore un array con i 4 elementi rgba del colore
	@SuppressWarnings("unchecked")
	public static void saveRGBAColor(JSONObject obj, String name, Color color) {
		JSONArray color_arr = new JSONArray();
		color_arr.add(color.getRed());
		color_arr.add(color.getGreen());
		color_arr.add(color.getBlue());
		color_arr.add(color.getAlpha());
		obj.put(name, color_arr);
	}
	
	// aggiunge all'oggetto passato una entry con come nome il nome passato e come valore un array con i 3 elementi rgb del colore
	@SuppressWarnings("unchecked")
	public static void saveRGBColor(JSONObject obj, String name, Color color) {
		JSONArray color_arr = new JSONArray();
		color_arr.add(color.getRed());
		color_arr.add(color.getGreen());
		color_arr.add(color.getBlue());
		obj.put(name, color_arr);
	}
	
	public static Color getColor(JSONObject obj, String name) {
		if (!obj.containsKey(name)) {
			System.err.printf("Trying to load a color object from a JSONObject with the inexistent name \"%s\"", name);
			return null;
		}
		
		JSONArray arr = (JSONArray) obj.get(name);
		int r,g,b,a;
		try {
			r = ((Long) arr.get(0)).intValue();
			g = ((Long) arr.get(1)).intValue();
			b = ((Long) arr.get(2)).intValue();
			a = (arr.size() > 3)?((Long) arr.get(3)).intValue():255;
		} catch (Exception e) {
			r = ((Integer) arr.get(0)).intValue();
			g = ((Integer) arr.get(1)).intValue();
			b = ((Integer) arr.get(2)).intValue();
			a = (arr.size() > 3)?((Integer) arr.get(3)).intValue():255;
		}
		
		Color color = new Color(r, g, b, a);
		return color;
	}
	
	/** ordina gli elementi di obj in diversi JSONObject che saranno poi nel JSONObject ritornato come risultato, in base al nome
	 * degli elementi di obj.<br>
	 * per esempio se esiste un JSONObject dove i primi 7 elementi che contengono iniziano con il nome "aldo", come per <br>
	 * <li>"aldo 1" <li> "aldo 2" <li> ... <br>
	 * ecc. e gli 8 elementi successivi inziano con la parola "giovanni", se questa funzione viene chiamata con group_names pari a 
	 * {"aldo", "giovanni"} ritornerà un json object
	 * con un primo oggetto di nome "aldo" con i 7 elementi meno il nome iniziale e con un altro di nome "giovanni" con gli altri
	 * 8 elementi. <br>
	 * Se un elemento non appartiene a nessun gruppo viene semplicemente rimesso nel JSONObject restituito così com'è
	 * */
	@SuppressWarnings("unchecked")
	public static JSONObject sortInGroups(JSONObject obj, String...group_names) {
		int n_groups = group_names.length;
		JSONObject[] group_jsons = new JSONObject[n_groups+1];
		
		// mi assicuro prima di aver inizializzato tutti i json dei gruppi, dato che poi dovrò inserirli nell'oggetto finale che ritorno
		for (int idx = 0; idx < group_jsons.length; idx++)
			group_jsons[idx] = new JSONObject();
		
		JSONObject res = new JSONObject(); // risultato finale
		// per ogni elemento dell'oggetto json controllo se è parte di un gruppo e in caso aggiungilo al JsonObject appropriato
		Iterator<String> key_iterator = obj.keySet().iterator();
		while(key_iterator.hasNext()) {
			String key = key_iterator.next();
			int group_idx = -1;
			for (int idx = 0; idx < n_groups; idx++) {
				if (key.startsWith(group_names[idx])) {
					group_idx = idx;
					break;
				}
			}
			
			if (group_idx != -1) {
				String parsed_key = key.substring(group_names[group_idx].length());
				group_jsons[group_idx].put(parsed_key, obj.get(key));
			}
			else // l'oggetto non appartiene a un gruppo
				res.put(key, obj.get(key));
		}
		
		for (int idx = 0; idx < n_groups; idx++)
			res.put(group_names[idx], group_jsons[idx]);
		
		return res;
	}
	
}
