package model.battle;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

// Implementazione di Army: un gruppo (quantità + livello) per ogni tipo di unità
public class ArmyImpl implements Army {
	private static final int START_LEVEL = 1;

	// quantità e livello di un tipo di unità
	private static class Group {
		private int quantity;
		private int level;

		Group(int quantity, int level) {
			this.quantity = quantity;
			this.level = level;
		}
	}

	private final Map<UnitType, Group> groups = new HashMap<>();

	// Giocatore: se il tipo c'è mantiene il suo livello, altrimenti parte da START_LEVEL
	// Aggiunge un certo numero di truppe di un certo tipo all'esercito
	@Override
	public void add(UnitType type, int amount) {
		this.checkAmount(amount);
		this.groups.computeIfAbsent(type, t -> new Group(0, START_LEVEL)).quantity += amount;
	}

	// Nemici: il livello deve coincidere con quello già presente, se c'è
	// Aggiunge un certo numero di truppe di un certo tipo alla guarnigione nemica
	@Override
	public void add(UnitType type, int amount, int level) {
		this.checkAmount(amount);
		if (level < START_LEVEL) {
			throw new IllegalArgumentException("Livello non valido");
		}
		final Group g = groups.computeIfAbsent(type, t -> new Group(0, level));
		if (g.level != level) {
			throw new IllegalArgumentException("Questo tipo è già presente con un altro livello");
		}
		g.quantity += amount;
	}

	// Rimuove unità senza scendere sotto zero
	@Override
	public void remove(UnitType type, int amount) {
		this.checkAmount(amount);
		final Group g = groups.get(type);
		if (g != null) {
			g.quantity = Math.max(0, g.quantity - amount);
		}
	}

	// Alza di uno il livello dell'unità di quel tipo
	@Override
	public void upgrade(UnitType type) {
		this.groups.computeIfAbsent(type, t -> new Group(0, START_LEVEL)).level++;
	}

	// Restituisce il numero di unità di quel tipo
	@Override
	public int count(UnitType type) {
		final Group g = this.groups.get(type);
		return g == null ? 0 : g.quantity;
	}

	// Restituisce il numero di unità totali
	@Override
	public int totalUnits() {
		return this.groups.values().stream().mapToInt(g -> g.quantity).sum();
	}

	// Restituisce il livello delle unità di quel tipo
	@Override
	public int getLevel(UnitType type) {
		final Group g = this.groups.get(type);
		return g == null ? START_LEVEL : g.level;
	}

	// Restituisce l'attacco totale di un tipo: unità × attacco di una singola unità al suo livello
	@Override
	public int getTotalAttack(UnitType type) {
		return this.count(type) * type.getAttack(this.getLevel(type));
	}

	// Restituisce l'attacco totale dell'intero esercito
	@Override
	public int getTotalAttack() {
		return groups.keySet().stream()
				.mapToInt(type -> this.getTotalAttack(type))
				.sum();
	}

	// Restituisce la difesa totale di un tipo: unità × difesa di una singola unità al suo livello
	@Override
	public int getTotalDefense(UnitType type) {
		return this.count(type) * type.getDefense(this.getLevel(type));
	}

	// Restituisce la difesa totale dell'intero esercito
	@Override
	public int getTotalDefense() {
		return this.groups.keySet().stream()
				.mapToInt(type -> this.getTotalDefense(type))
				.sum();
	}
	// L'esercito è sconfitto quando non ha più truppe
	@Override
	public boolean isDefeated() {
		return this.totalUnits() == 0;
	}

	// Restituisce la quantità di truppe per ogni tipo
	@Override
	public Map<UnitType, Integer> getCounts() {
		return this.groups.entrySet().stream()
				.filter(e -> e.getValue().quantity > 0)
				.collect(Collectors.toUnmodifiableMap(e -> e.getKey(), e -> e.getValue().quantity));
	}

	// Restituisce una copia dell'esercito con gruppi nuovi, così modificarla non tocca l'originale
	@Override
	public Army copy() {
		final Army c = new ArmyImpl();
		this.groups.forEach((type, g) -> c.add(type, g.quantity, g.level));
		return c;
	}

	// Controlla se si è inserito un numero minore di 0 e in caso lancia eccezione
	private void checkAmount(int amount) {
		if (amount < 0) {
			throw new IllegalArgumentException("Quantità non valida");
		}
	}
}
