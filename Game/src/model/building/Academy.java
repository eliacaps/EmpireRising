package model.building;

import model.map.*;

// Academy: edificio unico in posizione fissa; il suo livello è il livello massimo delle truppe
public class Academy extends BuildingImpl {
	private static final int SIZE = 4;
	private static final double GROWTH_FACTOR = 2.4;

	private static final Position POSITION = new Position(0, 5); // Posizione fissa

	public Academy(Zone zone) {
		super(SIZE, zone, POSITION, BuildingType.ACADEMY, BuildingType.ACADEMY.getBuildCost(), GROWTH_FACTOR);
	}

	// Le truppe non possono superare di livello l'accademia
	public int getMaxTroopLevel() {
		return this.getLevel();
	}

}
