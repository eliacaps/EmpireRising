package model.battle;

import java.util.Map;

// Esito di una battaglia: se ha vinto l'attaccante e quante truppe ha perso il vincitore, tipo per tipo
public record BattleResult(boolean attackerWon, Map<UnitType, Integer> winnerLosses) {

	// Copia immutabile delle perdite, così il risultato non può essere modificato dall'esterno
	public BattleResult {
		winnerLosses = Map.copyOf(winnerLosses);
	}
}
