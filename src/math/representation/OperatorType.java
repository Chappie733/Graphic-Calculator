package math.representation;

public enum OperatorType {
	SUM("+"),
	SUB("-"),
	MUL("*"),
	DIV("/"),
	POW("^");
	
	public String symbol;
	
	OperatorType(String symbol) {
		this.symbol = symbol;
	}
	
	// ritorna una lista dei simboli di tutti gli operatori, non viene chiamata in tempo reale ma in LaTeXBuilder, è giusto per non
	// ricreare un secondo vettore con gli operatori che non sarebbe la migliore pratica, anche se ovviamente gli operatori non
	// cambieranno
	public static char[] getOperatorSymbols() {
		OperatorType[] enum_vals = values();
		char[] symbols = new char[enum_vals.length];
		for (int idx = 0; idx < symbols.length; idx++)
			symbols[idx] = enum_vals[idx].symbol.charAt(0);
		return symbols;
	}
	
}
