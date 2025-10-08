package utils;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class ArrayUtils {

	// ritorna un vettore sottoinsieme di un altro dati gli indici di inizio e di fine che lo specificano
	@SuppressWarnings("unchecked")
	public static <T> T[] getSubArray(T[] arr, int begin, int end) {
		if (begin < 0 || begin >= arr.length || end > arr.length) {
			System.err.println("Error occurred in function \"getSubArray\": the indices specified are invalid!");
			return null;
		}
		if (begin == end) {
			return (T[]) Array.newInstance(arr[0].getClass().getComponentType(), 0);
		}
		if (end <= 0) {
			end %= arr.length;
			end = arr.length+end;
		}
		
		return Arrays.copyOfRange(arr, begin, end);
	}
	
	/*
	 * Trasforma una lista di un tipo generico in un vettore, se la lista è vuota ritorna null
	 * */
	@SuppressWarnings("unchecked")
	public static <T> T[] toArray(List<T> list) {
		if (list.size() == 0)
			return null;
		
		int list_size = list.size();
		T[] arr = (T[]) Array.newInstance(list.get(0).getClass().getComponentType(), list_size);
		for (int idx = 0; idx < list_size; idx++)
			arr[idx] = list.get(idx);
		return arr;
	}
	
	/*
	 * Trasforma un vettore di un tipo generico in una lista, in java di default c'è Arrays.asList(), ma il problema è che la lista
	 * che crea non è modificabile, ed è una semplice rappresentazione come lista del vettore da cui è generata, in quanto ogni modifica
	 * fatta al vettore si riflette anche sulla lista, con questa funzione invece si ottiene una nuova lista con gli stessi elementi
	 * modificabile a proprio piacere
	 * */
	public static <T> ArrayList<T> toArrayList(T[] arr) {
		ArrayList<T> list = new ArrayList<T>();
		for (T t : arr)
			list.add(t);
		return list;
	}
	
	public static String[] toStringArray(List<String> list) {
		if (list.size() == 0)
			return new String[0];
		
		int list_size = list.size();
		String[] arr = new String[list_size];
		for (int idx = 0; idx < list_size; idx++)
			arr[idx] = list.get(idx);
		return arr;
	}
	
	// concatena il vettore b alla fine di a e ritorna un unico vettore che comprende gli elementi di entrambi
	public static <T> T[] concatenate(T[] a, T[] b) {
		@SuppressWarnings("unchecked")
		T[] arr = (T[]) Array.newInstance(a.getClass().getComponentType(), a.length + b.length);
		for (int idx = 0; idx < a.length; idx++)
			arr[idx] = a[idx];
		
		for (int idx = 0; idx < b.length; idx++)
			arr[idx+a.length] = b[idx];
		
		return arr;	
	}

	public static char[] toCharArray(String[] arr) {
		char[] new_arr = new char[arr.length];
		for (int idx = 0; idx < arr.length; idx++)
			new_arr[idx] = arr[idx].charAt(0);
		return new_arr;
	}
	
	// ritorna l'indice dell'elemento element in arr, se l'elemento non è presente ritorna -1
	public static int indexOf(int element, int[] arr) {
		for (int idx = 0; idx < arr.length; idx++)
			if (arr[idx] == element)
				return idx;
		return -1;
	}
	
	// ritorna l'indice dell'elemento element in arr, se l'elemento non è presente ritorna -1
	public static <T> int indexOf(T element, T[] arr) {
		for (int idx = 0; idx < arr.length; idx++)
			if (arr[idx].equals(element))
				return idx;
		return -1;
	}
	
	// ritorna se il dato vettore di char contiene l'elemento specificato
	public static boolean contains(char[] arr, char element) {
		for (int idx = 0; idx < arr.length; idx++)
			if (arr[idx] == element)
				return true;
		return false;
	}
	
	// ritorna un vettore pari all'insieme a-b, ossia degli elementi di a non presenti anche in b
	public static int[] subtract(int[] a, int[] b) {
		LinkedList<Integer> res = new LinkedList<Integer>();
		for (int num : a) {
			if (indexOf(num, b) == -1)
				res.add(num);
		}
		return res.stream().mapToInt(Integer::intValue).toArray();
	}
	
	// shifta il vettore in modo tale che ogni valore superiore a val è aumentato di uno
	public static void shiftUpFromValue(int[] arr, int val) {
		for (int idx = 0; idx < arr.length; idx++)
			if (arr[idx] >= val)
				arr[idx]++;
	}
	
	// ritorna un nuovo vettore di chars uguale al primo, ma con l'aggiunta di ch all'ultimo index
	public static char[] concatenate(char[] arr, char ch) {
		char[] new_arr = new char[arr.length+1];
		for (int idx = 0; idx < arr.length; idx++)
			new_arr[idx] = arr[idx];
		new_arr[arr.length] = ch;
		return new_arr;
	}
	
}
