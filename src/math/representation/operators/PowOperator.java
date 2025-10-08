package math.representation.operators;

import math.representation.Command;
import math.representation.Expression;
import math.representation.MathObject;
import math.representation.Operator;
import math.representation.OperatorType;

public class PowOperator extends Operator {

	public PowOperator() {
		super(OperatorType.POW);
	}

	@Override
	public double apply(double... vals) {
		return Math.pow(vals[0], vals[1]);
	}

	public String LaTeXjoin(MathObject a, MathObject b, String content) {
		String a_LaTeX = a.toLaTeXString();
		String b_LaTeX = b.toLaTeXString();
		
		String first_term = "{%s}".formatted(a.toLaTeXString());
		String second_term = "{%s}".formatted(b.toLaTeXString());
		boolean a_expr = (a instanceof Expression);
		if (a_expr || (a instanceof Command)) {
			if ((a_expr && ((Expression) a).isPowerEncapsulable()) || (!a_expr && ((Command) a).isPowerEncapsulable()))
				first_term = "\\left(%s\\right)".formatted(a_LaTeX);
		}
		boolean b_expr = (b instanceof Expression);
		if (b_expr || (b instanceof Command)) {
			if ((b_expr && ((Expression) b).isPowerEncapsulable()) || (!b_expr && ((Command) b).isPowerEncapsulable()))
				first_term = "\\left(%s\\right)".formatted(b_LaTeX);
		}
		return "%s^%s".formatted(first_term, second_term);
	}
	
}
