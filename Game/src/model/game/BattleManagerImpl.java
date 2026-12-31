package model.game;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.battle.Army;
import model.battle.BattleImpl;
import model.battle.BattleResult;
import model.battle.UnitType;
import model.battle.WaveSchedule;
import model.building.DefenseBuilding;
import model.map.GameMap;
import model.map.Zone;

// Implementazione di BattleManager: applica a giocatore e zone gli esiti delle battaglie
public class BattleManagerImpl implements BattleManager {
	private static final int BASE_DEFEAT_PENALTY = 20;   // penalità base
	private static final int PENALTY_PER_ATTACK = 10;     // penalità per ogni punto di attacco rimasto all'ondata

	private final Player player;
	private final GameMap map;
	private final WaveSchedule schedule;

	public BattleManagerImpl(Player player, GameMap map, WaveSchedule schedule) {
		this.player = player;
		this.map = map;
		this.schedule = schedule;
	}

	@Override
	public GameMap getMap() {
		return this.map;
	}

	@Override
	public WaveSchedule getSchedule() {
		return this.schedule;
	}

	// L'esercito alleato combatte contro quello della zona e viene restituito il risultato
	@Override
	public BattleResult attackNextZone() {
		final Zone zone = map.getPreviewZone()
				.orElseThrow(() -> new IllegalStateException("Tutte le zone sono già sbloccate"));
		final Army playerArmy = this.player.getArmy();
		if (playerArmy.isDefeated())
			throw new IllegalStateException("Nessuna truppa disponibile");

		// result dice chi ha vinto e quante truppe ha perso il vincitore
		final BattleResult result = new BattleImpl(playerArmy, zone.getGarrison()).resolve();

		if (result.attackerWon()) {
			// il giocatore perde solo una parte delle truppe e la zona si sblocca
			this.removeLosses(playerArmy, result.winnerLosses());
			map.unlockNext();
		} else {
			// il giocatore perde tutte le truppe, la guarnigione vincitrice subisce le sue perdite
			this.removeAll(playerArmy);
			this.removeLosses(zone.getGarrison(), result.winnerLosses());
		}
		return result;
	}

	// Ondata del giorno contro esercito e difese del villaggio; vuoto se quel giorno non c'è ondata
	@Override
	public Optional<BattleResult> defenseWave(int day) {
		final Optional<Army> dailyWave = this.schedule.getWave(day);
		if (dailyWave.isEmpty())
			return Optional.empty();
		final Army wave = dailyWave.get();
		final List<DefenseBuilding> defenses = this.player.getVillage().getDefenseBuildings();
		final BattleResult result = new BattleImpl(wave, this.player.getArmy(), defenses).resolve();

		if (result.attackerWon()) {
			// l'ondata vince: perde la sua parte, quello che resta è il suo attacco rimasto
			this.removeLosses(wave, result.winnerLosses());
			// il giocatore perde tutte le truppe, e subisce una penalità
			this.removeAll(this.player.getArmy());
			// penalità in base al giorno + penalità in base all'attacco rimasto all'ondata
			final int penalty = BASE_DEFEAT_PENALTY * day
					+ PENALTY_PER_ATTACK * wave.getTotalAttack();
			this.player.applyDefeatPenalty(penalty);
		} else {
			// il giocatore subisce le perdite
			this.removeLosses(this.player.getArmy(), result.winnerLosses());
		}
		return Optional.of(result);
	}

	// Toglie a un esercito le unità perse, tipo per tipo
	private void removeLosses(Army army, Map<UnitType, Integer> losses) {
		losses.forEach((type, amount) -> army.remove(type, amount));
	}

	// Toglie a un esercito tutte le unità: lo sconfitto perde tutto
	private void removeAll(Army army) {
		army.getCounts().forEach((type, amount) -> army.remove(type, amount));
	}
}
