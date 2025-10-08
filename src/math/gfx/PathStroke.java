package math.gfx;

// ATTENZIONE: CAMBIARE IL NOME DELLE COSTANTI SIGNIFICA ANCHE DOVER CAMBIARE IL NOME IN GRAPH_OBJECT_PANEL,
// LA GUI CHE SI APRE QUANDO SI APRE IL TASTO DESTRO SU UN OGGETTO DEL GRAFICO PER SETTARNE I PASSAGGI
public enum PathStroke {
	CONTINUOUS_LINE,
	SEGMENTED_LINE,
	CIRCLED;
	
	public static PathStroke getType(String name) {
		for (PathStroke type : PathStroke.values())
			if (type.name().equals(name))
				return type;
		return null;
	}
}
