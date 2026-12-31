package model.building;

import java.util.*;

import model.common.Resource;
import model.map.Position;

// Implementazione di Village: una lista di edifici, con i controlli su sovrapposizioni ed edifici unici
public class VillageImpl implements Village {
	private static final int BASE_RESOURCE_CAP = 1000;
	private static final int BASE_TROOPS_CAP = 10;
	private final List<Building> buildings = new ArrayList<>();

	@Override
	public void addBuilding(Building b) {
		if (this.buildings.stream().anyMatch(o -> o.getZone().equals(b.getZone())
				&& o.getOccupiedPositions().stream().anyMatch(b.getOccupiedPositions()::contains)))
			throw new IllegalArgumentException("L'edificio si sovrappone a un altro");
		if (this.buildings.contains(b))
			throw new IllegalArgumentException("Edificio già presente");
		if (b.getType() == BuildingType.TOWN_HALL && !getBuildings(BuildingType.TOWN_HALL).isEmpty())
			throw new IllegalArgumentException("Town Hall già presente");
		if (b.getType() == BuildingType.ACADEMY && !getBuildings(BuildingType.ACADEMY).isEmpty())
			throw new IllegalArgumentException("Academy già presente");
		this.buildings.add(b);
	}

	@Override
	public void removeBuilding(Building b) {
		if (!this.buildings.contains(b))
			throw new IllegalArgumentException("Edificio non presente");
		if (b.getType() == BuildingType.TOWN_HALL)
			throw new IllegalArgumentException("Il Town Hall non può essere rimosso");
		if (b.getType() == BuildingType.ACADEMY)
			throw new IllegalArgumentException("L'Academy non può essere rimossa");
		if (b.getType() == BuildingType.BARRACKS)
			throw new IllegalArgumentException("La Barracks non può essere rimossa");
		this.buildings.remove(b);
	}

	@Override
	public Optional<Building> getBuildingAt(Position position) {
		return buildings.stream()
				.filter(b -> b.getOccupiedPositions().contains(position))
				.findFirst();
	}

	@Override
	public List<Building> getBuildings() {
		return Collections.unmodifiableList(this.buildings);
	}

	@Override
	public List<Building> getBuildings(BuildingType type) {
		return this.buildings.stream()
				.filter(p -> p.getType() == type)
				.toList();
	}

	@Override
	public List<DefenseBuilding> getDefenseBuildings() {
		return this.buildings.stream()
				.filter(b -> b instanceof DefenseBuilding)
				.map(b -> (DefenseBuilding) b)
				.toList();
	}

	@Override
	public Map<Resource, Integer> getDailyProduction() {
		final Map<Resource, Integer> total = new EnumMap<>(Resource.class);
		for (final Resource r : Resource.values()) {
			total.put(r, 0);
		}
		for (final Building b : this.buildings) {
			if (b instanceof ResourceExtractor e) {
				total.merge(e.getProducedResource(), e.getDailyProduction(), Integer::sum);
			}
		}
		return total;
	}

	@Override
	public int getResourceCapacity() {
		return BASE_RESOURCE_CAP + this.buildings.stream()
				.filter(b -> b instanceof Storage)
				.map(b -> (Storage) b)
				.mapToInt(s -> s.getCapacityPerResource())
				.sum();
	}

	@Override
	public int getTroopCapacity() {
		return BASE_TROOPS_CAP + this.buildings.stream()
				.filter(b -> b instanceof ArmyCamp)
				.map(b -> (ArmyCamp) b)
				.mapToInt(s -> s.getCapacity())
				.sum();
	}

	@Override
	public int getRemainingTraining() {
		return this.buildings.stream()
				.filter(b -> b instanceof Barracks)
				.map(b -> (Barracks) b)
				.mapToInt(b -> b.getRemainingToday())
				.sum();
	}

	@Override
	public void registerTraining(int amount) {
		int troopLeft = amount;
		for (final Building b : this.buildings) {
			if (b instanceof Barracks barracks) {
				// Prende il minimo tra le truppe che si vogliono addestrare e il numero di truppe addestrabili
				final int n = Math.min(troopLeft, barracks.getRemainingToday());
				barracks.train(n);
				// Aggiorno il numero di truppe che rimangono da addestrare
				troopLeft -= n;
			}
		}
	}

	@Override
	public void resetBarracks() {
		this.buildings.stream()
				.filter(b -> b instanceof Barracks)
				.map(b -> (Barracks) b)
				.forEach(barracks -> barracks.resetDaily());
	}

}
