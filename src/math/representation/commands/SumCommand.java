package math.representation.commands;

import java.util.HashMap;

import math.representation.Command;
import math.representation.Expression;
import math.sophisticated.Function;
import utils.ArrayUtils;

public class SumCommand extends Command {

	private Expression summand;
	private Expression subscript_expr;
	private Expression superscript_expr;
	private String iterating_var; // variabile sulla quale si itera
	
	@Override
	public void build(String[] args, char[] variables, Function defined_functions[]) throws Exception {
		String summand_str = args[0];
		String subscript = args[1];
		String superscript = args[2];
		
		parseSubscript(subscript, variables, defined_functions);
		parseSuperscript(superscript, variables, defined_functions);
		parseSumterm(summand_str, variables, defined_functions);
	}
	
	/* parsa il subscript, presume che possa essere dei tipi: 
	 * 		- ex: '5' (un semplice numero)
	 * 			-> il valore della variabile di iterazione viene impostato automaticamente a n
	 * 		- ex: 'n=floor(x)' (un uguale con a sinistra il nome della variabile di iterazione e a destra un'Expression)
	 * */
	private void parseSubscript(String subscript, char[] variables, Function defined_functions[]) throws Exception {
		int equal_idx = subscript.indexOf("=");
		// da fare: sostituire n con una variabile necessariamente non già presente in variables
		iterating_var = (equal_idx == -1)?"n":String.valueOf(subscript.charAt(0));
		
		// se c'è l'uguale salta il carattere di dichiarazione della variabile vera e propria e passa a quella del suo valore
		int iteration_expr_start_idx = (equal_idx == -1)?0:2;
		String iteration_start_expr_str = subscript.substring(iteration_expr_start_idx);
		subscript_expr = new Expression();
		subscript_expr.setVariables(variables);
		subscript_expr.build(iteration_start_expr_str, defined_functions);		
	}
	
	// parsa il superscript, presume che sia un'espressione che usa valori numerici e costanti definite nella funzione o nel piano
	private void parseSuperscript(String superscript, char[] variables, Function defined_functions[]) throws Exception {
		superscript_expr = new Expression();
		superscript_expr.setVariables(variables);
		superscript_expr.build(superscript, defined_functions);
	}
	
	// parsa il superscript, presume che sia un'espressione che usa valori numerici e costanti definite nella funzione o nel piano
	private void parseSumterm(String summand_str, char[] variables, Function defined_functions[]) throws Exception {
		summand = new Expression();
		char[] vars = ArrayUtils.concatenate(variables, iterating_var.charAt(0));
		summand.setVariables(vars);
		summand.build(summand_str, defined_functions);
	}
	
	@Override
	public boolean isPowerEncapsulable() { return true; }
	
	@Override
	public double getValue(HashMap<String, Double> variables) {
		int iterating_var_start = (int) Math.round(subscript_expr.getValue(variables));
		int iterating_var_end = (int) Math.round(superscript_expr.getValue(variables));
		if (iterating_var_start > iterating_var_end)
			return 0;
		double sum = 0;
		
		for (int n = iterating_var_start; n <= iterating_var_end; n++) {
			@SuppressWarnings("unchecked")
			HashMap<String, Double> vals = (HashMap<String, Double>) variables.clone();
			vals.put(iterating_var, (double) n);
			sum += summand.getValue(vals);
		}
		
		return sum;
	}

	@Override
	// mai chiamata ma tenuta per compatibilità con l'interfaccia Numeric
	public double getValue(char variable, double value) { return 0; } 

	@Override
	public String toLaTeXString() {
		return "\\sum_{%s}^{%s} %s".formatted(iterating_var + " = " + subscript_expr.toLaTeXString(), 
											  superscript_expr.toLaTeXString(), 
											  summand.toLaTeXString());
	}

	@Override
	public String toString() {
		return "";
	}
	
}
