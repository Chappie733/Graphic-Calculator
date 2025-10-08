package math.representation.operators;

import math.representation.MathObject;
import math.representation.Operator;
import math.representation.OperatorType;

public class SumOperator extends Operator {

	public SumOperator() {
		super(OperatorType.SUM);
	}

	@Override
	public double apply(double... vals) {
		return vals[0] + vals[1];
	}
	
	@Override
	public String LaTeXjoin(MathObject a, MathObject b, String content) {
		return "%s + %s".formatted(content, b.toLaTeXString());
	}

}
