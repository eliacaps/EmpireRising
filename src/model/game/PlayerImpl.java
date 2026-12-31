package model.game;

import java.util.*;

import model.common.Resource;
import model.battle.Army;
import model.battle.TroopType;
import model.building.Building;
import model.building.Village;

// Implementazione di Player: le risorse non superano mai la capacità del villaggio e non scendono sotto zero
public class PlayerImpl implements Player {
	private final Map<Resource, Integer> resources = new HashMap<>();
	private final Army army;
	private final Village village;

	public PlayerImpl(Village village, Army army) {
		this.village = village;
		this.army = army;
		for (final Resource r : Resource.values())
			this.resources.put(r, 0);
	}

	@Override
	public Map<Resource, Integer> getResources() {
		return Collections.unmodifiableMap(this.resources);
	}

	@Override
	public Army getArmy() {
		return this.army;
	}

	@Override
	public Village getVillage() {
		return this.village;
	}

	@Override
	public int getResource(Resource r) {
		return this.resources.get(r);
	}

	// Aggiunge risorse fermandosi senza superare la capacità dei magazzini
	@Override
	public void addResource(Resource r, int amount) {
		final int cap = this.village.getResourceCapacity();
		this.resources.put(r, Math.min(cap, this.resources.get(r) + amount));
	}

	// Rimuove risorse senza scendere sotto zero
	private void removeResource(Resource r, int amount) {
		this.resources.put(r, Math.max(0, this.resources.get(r) - amount));
	}

	// Aggiunge al totale delle risorse la produzione giornaliera degli estrattori
	@Override
	public void collectDailyProduction() {
		this.village.getDailyProduction().forEach((r, amount) -> addResource(r, amount));
	}
	// Restituisce la produzione giornaliera delle varie risorse
	@Override
	public Map<Resource, Integer> getDailyProduction() {
		return this.village.getDailyProduction();
	}

	// Restituisce true se hai abbastanza di ogni risorsa
	@Override
	public boolean canAfford(Map<Resource, Integer> cost) {
		return cost.entrySet().stream()
				.allMatch(e -> this.resources.get(e.getKey()) >= e.getValue());
	}

	// Restituisce false se non si hanno abbastanza risorse, altrimenti restituisce true e rimuove le risorse
	private boolean spend(Map<Resource, Integer> cost) {
		if (!this.canAfford(cost)) {
			return false;
		}
		cost.forEach((r, amount) -> this.removeResource(r, amount));
		return true;
	}
	// Rimuove il costo di un edificio dal totale delle risorse
	@Override
	public boolean payBuild(Building b) {
		return this.spend(b.getType().getBuildCost());
	}
	// Rimuove il costo del potenziamento di un edificio dal totale delle risorse
	@Override
	public boolean payUpgradeBuilding(Building b) {
		return this.spend(b.getUpgradeCost());
	}

	// Rimuove il costo del potenziamento di una truppa dal totale delle risorse
	@Override
	public boolean payUpgradeTroop(TroopType type, int level) {
		return this.spend(type.getUpgradeCost(level));
	}
	// Rimuove il costo (in FOOD) dell'addestramento; se il cibo non basta restituisce false
	@Override
	public boolean payTrainingTroop(TroopType type, int level, int amount) {
		final int total = type.getTrainingCost(level) * amount;
		if (amount <= 0 || this.resources.get(Resource.FOOD) < total) {
			return false;
		}
		this.removeResource(Resource.FOOD, total);
		return true;
	}

	// Applica la penalità in seguito a una difesa fallita
	@Override
	public void applyDefeatPenalty(int amountPerResource) {
		for (final Resource r : Resource.values())
			this.removeResource(r, amountPerResource);
	}

	// Le risorse oltre la capacità dei magazzini vanno perse
	@Override
	public void capResources() {
		final int cap = this.village.getResourceCapacity();
		this.resources.replaceAll((r, amount) -> Math.min(cap, amount));
	}

}
