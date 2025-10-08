package math.representation;

import math.representation.commands.IntegralCommand;
import math.representation.commands.SumCommand;
import math.sophisticated.Function;
import utils.ArrayUtils;
import utils.Utils;

public abstract class Command extends MathObject implements Numeric {
	public static final String[] commands = {"sum", "integral", "product"};
	
	public Command() {}

	// carica le variabili e la knowledge representation necessaria per applicare il comando, tenendo anche conto delle altre
	// funzioni definite nel grafico in cui viene caricato il comando
	public abstract void build(String[] args, char[] variables, Function defined_functions[]) throws Exception;

	/** @return Se il comando deve essere racchiuso in delle parentesi quando viene elevato a una potenza e si deve convertire
	 *  a LaTeX  */
	public abstract boolean isPowerEncapsulable();
	
	public static int getCommandOperator(String token) {
		return ArrayUtils.indexOf(token, commands);
	}
	
	public static boolean isPartOfCommand(String token) {
		return Utils.elementStartsWith(commands, token);
	}
	
	public static Command getCommandInstance(int cmd_idx) {
		switch (cmd_idx) {
			case 0: return new SumCommand();
			case 1: return new IntegralCommand();
		}
		return null;
	}
	
	
}
