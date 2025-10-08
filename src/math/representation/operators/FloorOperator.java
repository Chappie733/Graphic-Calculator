package math.representation.operators;

import math.representation.FunctionOperator;

public class FloorOperator extends FunctionOperator {

	@Override
	public double apply(double... args) {
		return Math.floor(args[0]);
	}	
	
	public String applyLaTeX(String arg) { return "\\lfloor %s \\rfloor".formatted(arg); }
	@Override
	public String getLaTeXName() { return "floor"; }
	
}
