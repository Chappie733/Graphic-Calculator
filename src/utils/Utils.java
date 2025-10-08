package utils;

import java.awt.Color;
import java.util.LinkedList;

import math.primitives.Vector2i;

public class Utils {

	public static boolean isNumeric(String str) {
		// se la stringa finisce con un punto, tipo "3.", voglio rimuovere quel punto in
		// modo che anche "3." sia numerico
		if (str.charAt(str.length() - 1) == '.')
			str = str.substring(0, str.length() - 1);

		return str.matches("-?\\d+(\\.\\d+)?"); // match a number with optional '-' and decimal.
	}

	/**
	 * @param elements
	 * @param str
	 * @return Se esiste una stringa s in elements tale che s inizia con str
	 */
	public static boolean elementStartsWith(String elements[], String str) {
		for (String s : elements)
			if (s.startsWith(str))
				return true;
		return false;
	}

	// Ritorna una lista di tutti gli indici in cui appare keyword dentro a text
	public static LinkedList<Integer> getOccurrenceIndices(String text, String keyword) {
		LinkedList<Integer> occurrences = new LinkedList<Integer>();
		int deleted_text_length = 0;
		int curr_occurrence_idx = 0;
		while ((curr_occurrence_idx = text.indexOf(keyword)) != -1) {
			occurrences.add(curr_occurrence_idx + deleted_text_length);
			text = text.substring(curr_occurrence_idx + keyword.length());
			deleted_text_length += curr_occurrence_idx + keyword.length();
		}

		return occurrences;
	}

	/*
	 * Data una stringa e l'indice di una parentesi trova dove si chiude e ritorna
	 * il suo contenuto come una stringa, se la parentesi non viene chiusa ritorna
	 * la stringa così come è stata passata
	 */
	public static String getParenthesisContent(String str, int parenthesis_idx) {
		str = str.substring(parenthesis_idx);
		int curr_open = 0; // conto di quante altre parentesi sono state chiuse
		for (int c_idx = 0; c_idx < str.length(); c_idx++) {
			char c = str.charAt(c_idx);
			if (c == '(')
				curr_open++;
			else if (c == ')') {
				curr_open--;
				if (curr_open == 0)
					return str.substring(1, c_idx);
			}
		}
		return str;
	}

	/**
	 * Ritorna gli argomenti un comando specificato nella forma "(arg1, arg2, ...,
	 * argN)"<br>
	 * La differenza dall'usare String.split() è che ci potrebbero essere altri
	 * comandi in un qualsiasi degli argomenti, e questa funzione tiene conto anche
	 * di qualsiasi parentesi negli argomenti, evitando di tenere conto delle
	 * virgole al loro interno
	 * 
	 * @param cmd_parenthesis_content il contenuto nelle parentesi del comando
	 * @return la lista degli argomenti come vettore di String
	 */
	public static String[] getArguments(String cmd_parenthesis_content) {
		cmd_parenthesis_content = cmd_parenthesis_content.replaceAll("\\s+", ""); // togli gli spazi
		int content_str_length = cmd_parenthesis_content.length();
		LinkedList<String> args = new LinkedList<String>();
		int last_arg_end_idx = -1; // indice del carattere nel quale è finito l'ultimo argomento parsato
		for (int idx = 0; idx < content_str_length; idx++) {
			if (cmd_parenthesis_content.charAt(idx) == '(') {
				idx += getParenthesisContent(cmd_parenthesis_content, idx).length();
				if (idx == cmd_parenthesis_content.length())
					break;
			}

			// NON CREARE UNA VARIABILE PER "cmd_parenthesis_content.charAt(idx)" PERCHE'
			// DOPO LA LINEA SOPRA IDX E' CAMBIATO
			if (cmd_parenthesis_content.charAt(idx) == ',' || idx == content_str_length - 1) {
				int arg_end_idx = idx + ((idx == content_str_length - 1) ? 1 : 0);
				args.add(cmd_parenthesis_content.substring(last_arg_end_idx + 1, arg_end_idx));
				last_arg_end_idx = idx;
			}

		}
		return ArrayUtils.toStringArray(args);
	}

	public static String removeInterval(String str, int startIndex, int endIndex) {
		return str.substring(0, startIndex) + str.substring(endIndex, str.length());
	}

	public static String insertString(String str, String text, int index) {
		return str.substring(0, index) + text + str.substring(index, str.length());
	}

	/*
	 * Data una stringa e l'indice di una parentesi trova dove si chiude e ritorna
	 * il suo contenuto come una stringa, se la parentesi non viene chiusa ritorna
	 * la stringa così come è stata passata
	 */
	public static String getParenthesisContentFromEndIndex(String str, int parenthesis_end_idx) {
		int curr_closed = 0; // conto di quante altre parentesi sono state chiuse
		for (int c_idx = parenthesis_end_idx; c_idx >= 0; c_idx--) {
			char c = str.charAt(c_idx);
			if (c == '(') {
				curr_closed--;
				if (curr_closed == 0)
					return str.substring(c_idx + 1, parenthesis_end_idx);
			} else if (c == ')')
				curr_closed++;
		}
		return str.substring(0, parenthesis_end_idx);
	}

	public static double round(double val, int num_digits) {
		return Math.round(Math.pow(10, num_digits) * val) / Math.pow(10, num_digits);
	}

	public static int randint(int min, int max) {
		return (int) Math.random() * (max - min) + min;
	}

	public static int randint(int max) {
		return (int) Math.random() * max;
	}

	// ritorna un valore all'interno dell'intervallo [min, max], usando val se
	// possibile, e altrimenti usando l'estremo più vicino
	public static double clamp(double val, double min, double max) {
		return Math.min(Math.max(val, min), max);
	}

	public static double log(double val, double base) {
		return Math.log10(val) / Math.log10(base);
	}

	public static String removeUnnecessaryZeros(String decimal_num) {
		int point_index = decimal_num.indexOf('.');
		if (point_index == -1) {
			System.err.println(
					"Error in function \"removeUnnecessaryZeros\": the argument is invalid, as it isn't a decimal number");
			return decimal_num;
		}

		for (int idx = decimal_num.length() - 1; idx > point_index; idx--) {
			if (decimal_num.charAt(idx) != '0')
				return decimal_num.substring(0, idx + 1);
		}
		return decimal_num.substring(0, point_index);
	}

	public static int getNumDecimals(double val) {
		String val_str = removeUnnecessaryZeros(String.valueOf(val));
		if (val_str.indexOf('.') == -1)
			return 0;

		return val_str.length() - (val_str.indexOf('.') + 1);
	}

	public static String getClassName(String class_path) {
		int idx = class_path.lastIndexOf(".");
		return class_path.substring(idx + 1);
	}

	public static double min(double... vals) {
		int min_idx = 0;
		for (int idx = 1; idx < vals.length; idx++)
			if (vals[idx] < vals[min_idx])
				min_idx = idx;
		return vals[min_idx];
	}

	// si assicura di ritornare il colore senza la componente alpha
	public static Color toRGB(Color color) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue());
	}

	// crea un nuovo colore dati i componenti RGB di color e l'alpha specificato
	public static Color toRGBA(Color color, int alpha) {
		int _alpha = (int) clamp(alpha, 0, 255);
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), _alpha);
	}

	// ritorna la grandezza che più si avvicina alla data lunghezza e altezza
	// mantenendo però
	// il rapporto tra l'altezza e la lunghezza iniziali
	public static Vector2i scaleWithProportions(int w, int h, int desired_w, int desired_h) {
		double x_scale = (double) desired_w / w;
		double y_scale = (double) desired_h / h;
		double scale = Math.min(x_scale, y_scale);
		return new Vector2i((int) Math.round(desired_w * scale), (int) Math.round(desired_h * scale));
	}

}
