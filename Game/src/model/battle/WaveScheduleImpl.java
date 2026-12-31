package model.battle;

import java.util.*;
// Calendario delle ondate: una ogni 10 giorni, dal giorno 10 al giorno 100
public class WaveScheduleImpl implements WaveSchedule {

	private final Map<Integer, Army> waves = new HashMap<>();

	public WaveScheduleImpl() {
		// tot = attacco totale dell'ondata
		final Army armyDay10 = new ArmyImpl();
		armyDay10.add(EnemyType.GOBLIN, 15, 1);
		this.addWave(10, armyDay10); // tot: 15

		final Army armyDay20 = new ArmyImpl();
		armyDay20.add(EnemyType.GOBLIN, 10, 1);
		armyDay20.add(EnemyType.HERETIC, 20, 1);
		this.addWave(20, armyDay20); // tot: 45

		final Army armyDay30 = new ArmyImpl();
		armyDay30.add(EnemyType.HERETIC, 30, 1);
		armyDay30.add(EnemyType.HARPY, 10, 1);
		this.addWave(30, armyDay30); // tot: 90

		final Army armyDay40 = new ArmyImpl();
		armyDay40.add(EnemyType.HARPY, 50, 1);
		this.addWave(40, armyDay40); // tot: 150

		final Army armyDay50 = new ArmyImpl();
		armyDay50.add(EnemyType.ORC, 45, 1);
		this.addWave(50, armyDay50); // tot: 225

		final Army armyDay60 = new ArmyImpl();
		armyDay60.add(EnemyType.STIRGE, 10, 1);
		armyDay60.add(EnemyType.TROLL, 10, 1);
		this.addWave(60, armyDay60); // tot: 300

		final Army armyDay70 = new ArmyImpl();
		armyDay70.add(EnemyType.TROLL, 20, 1);
		this.addWave(70, armyDay70); // tot: 400

		final Army armyDay80 = new ArmyImpl();
		armyDay80.add(EnemyType.GOLEM, 5, 1);
		armyDay80.add(EnemyType.WYVERN, 3, 1);
		this.addWave(80, armyDay80); // tot: 550

		final Army armyDay90 = new ArmyImpl();
		armyDay90.add(EnemyType.STIRGE, 5, 1);
		armyDay90.add(EnemyType.WYVERN, 2, 1);
		armyDay90.add(EnemyType.HYDRA, 1, 1);
		this.addWave(90, armyDay90); // tot: 750

		final Army armyDay100 = new ArmyImpl();
		armyDay100.add(EnemyType.DRAGON, 1, 1);
		this.addWave(100, armyDay100); // tot: 1000

	}

	// Restituisce una copia dell'ondata del giorno dato, così chi la riceve non modifica il calendario
	@Override
	public Optional<Army> getWave(int day) {
		final Army army = this.waves.get(day);
		if (army == null) {
			return Optional.empty();
		}
		return Optional.of(army.copy());
	}

	// Restituisce il primo giorno con un'ondata dopo il giorno dato, vuoto se non ce ne sono più
	@Override
	public Optional<Integer> getNextWaveDay(int day) {
		return this.waves.keySet().stream()
				.filter(d -> d > day)
				.min(Integer::compare);
	}

	// Aggiunge l'esercito all'ondata di quel giorno
	private void addWave(int day, Army army) {
		if (day < 1)
			throw new IllegalArgumentException("Il giorno non può essere minore di 1");
		if (this.waves.containsKey(day))
			throw new IllegalArgumentException("C'è già un'ondata in quel giorno");
		if (army.isDefeated())
			throw new IllegalArgumentException("L'esercito non ha truppe");
		this.waves.put(day, army.copy());
	}
}
