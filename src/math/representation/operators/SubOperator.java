package math.representation.operators;

import math.representation.MathObject;
import math.representation.Operator;
import math.representation.OperatorType;

public class SubOperator extends Operator {

	public SubOperator() {
		super(OperatorType.SUB);
	}
	
	public double apply(double... args) {
		return args[0] - args[1];
	}

	public String LaTeXjoin(MathObject a, MathObject b, String content) {
		return "%s - %s".formatted(content, b.toLaTeXString());
	}
	
}
