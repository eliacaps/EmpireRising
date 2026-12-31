package model.battle;

import java.util.Optional;

// Calendario delle ondate nemiche che attaccano il villaggio
public interface WaveSchedule {

	// Copia dell'ondata del giorno dato, vuoto se quel giorno non ce n'è
	Optional<Army> getWave(int day);

	// Primo giorno con un'ondata dopo il giorno dato, vuoto se non ce ne sono più
	Optional<Integer> getNextWaveDay(int day);
}
