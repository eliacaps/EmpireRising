package model.building;

import model.map.Position;
import model.map.Zone;

// Army Camp: aumenta il numero di truppe che il villaggio può ospitare
public class ArmyCamp extends BuildingImpl {
	private static final int SIZE = 3;
	private static final double GROWTH_FACTOR = 2.5;
	private static final int BASE_CAPACITY = 5;

	public ArmyCamp(Zone zone, Position position) {
		super(SIZE, zone,  position, BuildingType.ARMY_CAMP, BuildingType.ARMY_CAMP.getBuildCost(), GROWTH_FACTOR);
	}

	// Numero di truppe che l'accampamento può ospitare
	public int getCapacity() {
		return BASE_CAPACITY * getLevel();
	}
}
