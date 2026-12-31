package model.game;

import java.util.Map;
import java.util.Optional;

import model.battle.BattleResult;
import model.battle.TroopType;
import model.battle.UnitType;
import model.building.Building;
import model.map.GameMap;

// Partita: è il punto di accesso al model per il controller.
// Le azioni del giocatore restituiscono un ActionResult con l'esito o il motivo del fallimento
public interface Game {

	// Giorno corrente (la partita parte dal giorno 0)
	int getCurrentDay();

	// Passa al giorno successivo: raccoglie la produzione e, se c'è, combatte l'ondata del giorno
	Optional<BattleResult> nextDay();

	// Stato della partita: in corso, vinta o persa
	GameStatus getStatus();

	// true se la partita è ancora in corso
	boolean isRunning();

	// Giocatore, con risorse, villaggio ed esercito
	Player getPlayer();

	// Mappa della partita, con le zone e il loro stato
	GameMap getMap();

	// Costruisce l'edificio, se le regole e le risorse lo permettono
	ActionResult build(Building b);

	// Potenzia l'edificio: nessun edificio supera il livello del Town Hall
	ActionResult upgradeBuilding(Building b);

	// Potenzia un tipo di truppa: nessuna truppa supera il livello dell'Academy
	ActionResult upgradeTroop(TroopType type);

	// Addestra amount truppe di quel tipo, pagando in FOOD
	ActionResult trainTroops(TroopType type, int amount);

	// SUCCESS se si può addestrare almeno una truppa di quel tipo, altrimenti il motivo
	ActionResult canTrain(TroopType type);

	// Numero massimo di truppe di quel tipo addestrabili adesso (quota giornaliera, spazio e cibo)
	int getMaxTrainable(TroopType type);

	// true se l'edificio può essere rimosso (Town Hall, Academy e Barracks no)
	boolean isRemovable(Building b);

	// Rimuove un edificio, senza rimborso
	ActionResult removeBuilding(Building b);

	// Attacca la zona in anteprima; vuoto se non si può attaccare (partita finita o nessuna truppa)
	Optional<BattleResult> attack();

	// Giorno della prossima ondata, vuoto se non ce ne sono più
	Optional<Integer> getNextWaveDay();

	// Composizione dell'ondata del giorno dato, vuota se quel giorno non c'è
	Map<UnitType, Integer> getWaveComposition(int day);

	// Attacco totale dell'ondata del giorno dato, 0 se quel giorno non c'è
	int getWavePower(int day);
}
