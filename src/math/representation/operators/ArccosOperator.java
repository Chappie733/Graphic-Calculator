package math.representation.operators;

import math.representation.FunctionOperator;

public class ArccosOperator extends FunctionOperator {

	@Override
	public double apply(double... args) {
		return Math.acos(args[0]);
	}
	
	@Override
	public String getLaTeXName() { return "\\arccos"; }

}
