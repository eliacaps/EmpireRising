package model.map;

import java.util.Optional;

// Mappa di gioco: una griglia di zone che si sbloccano una alla volta
public interface GameMap {

	// Dimensioni della mappa, in zone
	int COLS = 4;
	int ROWS = 3;

	// Aggiunge una zona nella posizione data e la mette in coda nell'ordine di sblocco
	void addZone(Position pos, Zone z);

	// Zona nella posizione data (coordinate in zone, non in tile)
	Zone getZone(Position pos);

	// Sblocca la zona in anteprima e mette in anteprima la successiva; false se erano tutte sbloccate
	boolean unlockNext();

	// Stato iniziale: prima zona sbloccata, seconda in anteprima
	void initStates();

	// Zona che si può attaccare adesso, vuoto se sono tutte sbloccate
	Optional<Zone> getPreviewZone();
}
