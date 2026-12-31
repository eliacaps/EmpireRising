package model.building;

import model.map.Position;
import model.map.Zone;

// Storage: aumenta la quantità massima di ogni risorsa
public class Storage extends BuildingImpl {

	private static final int SIZE = 3;
	private static final double GROWTH_FACTOR = 2.5;
	private static final int CAPACITY_PER_LEVEL = 500;

	public Storage(Zone zone, Position position) {
		super(SIZE, zone, position, BuildingType.STORAGE,
				BuildingType.STORAGE.getBuildCost(), GROWTH_FACTOR);
	}

	// Restituisce quanto aumenta la capacità di ogni risorsa: 500 × livello
	public int getCapacityPerResource() {
		return CAPACITY_PER_LEVEL * getLevel();
	}
}
