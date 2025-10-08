package math.representation.commands;

import java.util.HashMap;

import math.representation.Command;
import math.representation.Expression;
import math.sophisticated.Function;
import utils.ArrayUtils;

public class IntegralCommand extends Command {

	private Expression integrand_expr;
	private Expression lowerbound_expr;
	private Expression upperbound_expr;
	private String integrating_var;

	@Override
	public void build(String[] args, char[] variables, Function defined_functions[]) throws Exception {
		String integrand_str = args[0];
		String lowerbound_str = args[1];
		String upperbound_str = args[2];
		integrating_var = args[3];
		
		parseIntegrand(integrand_str, variables, defined_functions);
		parseLowerbound(lowerbound_str, variables, defined_functions);
		parseUpperbound(upperbound_str, variables, defined_functions);
	}
	
	private void parseIntegrand(String integrand_str, char[] variables, Function defined_functions[]) throws Exception {
		integrand_expr = new Expression();
		char vars[] = ArrayUtils.concatenate(variables, integrating_var.charAt(0));
		integrand_expr.setVariables(vars);
		integrand_expr.build(integrand_str, defined_functions);
	}
	
	private void parseLowerbound(String lowerbound_str, char[] variables, Function defined_functions[]) throws Exception {
		lowerbound_expr = new Expression();
		lowerbound_expr.setVariables(variables);
		lowerbound_expr.build(lowerbound_str, defined_functions);
	}
	
	private void parseUpperbound(String upperbound_str, char[] variables, Function defined_functions[]) throws Exception {
		upperbound_expr = new Expression();
		upperbound_expr.setVariables(variables);
		upperbound_expr.build(upperbound_str, defined_functions);
	}
	
	@Override
	public boolean isPowerEncapsulable() { return true; }
	
	// METODO DI CAVALIERI - SIMPSON
	@Override
	public double getValue(HashMap<String, Double> values) {
		HashMap<String, Double> vars_copy = new HashMap<String, Double>(values);
		double lowerbound = lowerbound_expr.getValue(values);
		double upperbound = upperbound_expr.getValue(values);
		double a = Math.min(lowerbound, upperbound);
		double b = Math.max(lowerbound, upperbound);
		double h = (values.containsKey("__integral_step_size"))?values.get("__integral_step_size"):0.001d;
		
		int num_steps = (int) Math.round((b - a)/h);
		double val = 0;
		
		for (int n = 0; n <= num_steps; n++) {
			double xn = a + n*h;
			vars_copy.put(integrating_var, xn);
			double yn = integrand_expr.getValue(vars_copy);
			
			int coeff = (n%2 == 0)?2:4;
			if (n == 0 || n == num_steps)
				coeff = 1;
			val += coeff*yn;
		}
		
		return Math.signum(upperbound-lowerbound)*h*val/3;
	}

	@Override
	// mai chiamata ma tenuta per compatibilità con l'interfaccia Numeric
	public double getValue(char variable, double value) { return 0; }

	@Override
	public String toLaTeXString() {
		return "\\int_{%s}^{%s} %s \\, d%s".formatted(lowerbound_expr.toLaTeXString(), 
											  	  upperbound_expr.toLaTeXString(),
											  	  integrand_expr.toLaTeXString(),
											  	  integrating_var);
	}

	@Override
	public String toString() {
		return null;
	}

}
