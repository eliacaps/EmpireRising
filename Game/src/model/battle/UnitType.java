package model.battle;

// Tipo di unità (truppa del giocatore o nemico): statistiche che crescono con il livello
public interface UnitType {

	double STAT_GROWTH = 1.5; // a ogni livello attacco e difesa crescono di questo fattore

	// Attacco di una singola unità al livello dato
	int getAttack(int level);

	// Difesa di una singola unità al livello dato
	int getDefense(int level);

	// Valore base scalato al livello: base * 1.5^(livello - 1), arrotondato
	static int scale(int base, int level) {
		return (int) Math.round(base * Math.pow(STAT_GROWTH, level - 1));
	}

	// true se l'unità vola; di default no
	default boolean isFlying() {
		return false;
	}

	// Moltiplicatore del danno contro le unità volanti; di default nessun effetto
	default double getFlyingMultiplier() {
		return 1.0;
	}
}
