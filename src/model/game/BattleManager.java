package model.game;

import java.util.Optional;

import model.battle.BattleResult;
import model.battle.WaveSchedule;
import model.map.GameMap;

// Gestisce gli scontri: attacco alle zone e difesa dalle ondate.
// Sta in model.game perché coordina giocatore, mappa e battaglie
public interface BattleManager {

	// Calendario delle ondate
	WaveSchedule getSchedule();

	// Mappa con le zone da attaccare
	GameMap getMap();

	// L'esercito del giocatore attacca la zona in anteprima; se vince la zona si sblocca
	BattleResult attackNextZone();

	// Se nel giorno dato arriva un'ondata la combatte e restituisce l'esito, altrimenti vuoto
	Optional<BattleResult> defenseWave(int day);
}
