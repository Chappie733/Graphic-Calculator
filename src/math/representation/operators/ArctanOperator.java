package math.representation.operators;

import math.representation.FunctionOperator;

public class ArctanOperator extends FunctionOperator {

	@Override
	public double apply(double... args) {
		return Math.atan(args[0]);
	}
	
	@Override
	public String getLaTeXName() {
		return "\\arctan";
	}


}
