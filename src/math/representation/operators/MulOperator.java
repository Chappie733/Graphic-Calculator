package math.representation.operators;

import math.representation.Expression;
import math.representation.MathObject;
import math.representation.Operator;
import math.representation.OperatorType;

public class MulOperator extends Operator {

	public MulOperator() {
		super(OperatorType.MUL);
	}

	@Override
	public double apply(double... vals) {
		return vals[0]*vals[1];
	}

	@Override
	public String LaTeXjoin(MathObject a, MathObject b, String content) {
		String a_latex = a.toLaTeXString();
		String b_latex = b.toLaTeXString();
		if (a instanceof Expression) {
			if (((Expression) a).isMultiTerm())
				a_latex = "\\left(%s \\right)".formatted(a_latex);
		}
		if (b instanceof Expression) {
			if (((Expression) b).isMultiTerm())
				b_latex = "\\left(%s \\right)".formatted(b_latex);
		}
		return "%s \\cdot %s".formatted(a_latex, b_latex);
	}
	
}
