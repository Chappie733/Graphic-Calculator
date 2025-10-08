package math.representation.operators;

import math.representation.FunctionOperator;

public class ArcsinOperator extends FunctionOperator {

	@Override
	public double apply(double... args) {
		return Math.asin(args[0]);
	}
	
	@Override
	public String getLaTeXName() { return "\\arcsin"; }

}
