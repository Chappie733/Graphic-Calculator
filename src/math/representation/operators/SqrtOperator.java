package math.representation.operators;

import math.representation.FunctionOperator;

public class SqrtOperator extends FunctionOperator {

	@Override
	public double apply(double... args) {
		return Math.sqrt(args[0]);
	}
	
	@Override
	public String applyLaTeX(String arg) { return "\\sqrt{%s}".formatted(arg); }
	
	@Override
	public String getLaTeXName() { return "sqrt"; }
	
}
