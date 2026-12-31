package model.building;

import model.map.Position;
import model.map.Zone;

// Town Hall: primo edificio da costruire, unico e in posizione fissa.
// Il suo livello è il livello massimo di tutti gli altri edifici
public class TownHall extends BuildingImpl {
	private static final int MAX_LEVEL = 5;
	private static final int SIZE = 4;
	private static final double GROWTH_FACTOR = 3.3;
	private static final Position POSITION = new Position(8, 2); // Posizione fissa

	public TownHall(Zone zone) {
		super(SIZE, zone, POSITION, BuildingType.TOWN_HALL, BuildingType.TOWN_HALL.getBuildCost(), GROWTH_FACTOR);
	}

	// Ogni edificio può arrivare al massimo allo stesso livello del Town Hall
	public int getMaxBuildingLevel() {
		return this.getLevel();
	}

	// Restituisce true se il Town Hall è al livello massimo
	public boolean isMaxLevel() {
		return this.getLevel() >= MAX_LEVEL;
	}

	// Lancia un'eccezione se è già al livello massimo
	@Override
	public void upgrade() {
		if (isMaxLevel()) {
			throw new IllegalStateException("Livello massimo raggiunto");
		}
		super.upgrade();
	}

}
