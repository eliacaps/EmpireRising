package model.building;

import java.util.Map;
import model.common.Resource;

// Tipi di edificio, ciascuno con il suo costo di costruzione
public enum BuildingType {
	TOWN_HALL(Map.of(Resource.WOOD, 100, Resource.STONE, 100, Resource.ORE, 100)),
	ACADEMY(Map.of(Resource.WOOD, 300, Resource.STONE, 300, Resource.ORE, 300)),
	BARRACKS(Map.of(Resource.WOOD, 200, Resource.STONE, 200, Resource.ORE,200)),

	ARMY_CAMP(Map.of(Resource.WOOD, 150, Resource.STONE, 50, Resource.ORE, 250)),
	STORAGE(Map.of(Resource.WOOD, 150, Resource.STONE, 250, Resource.ORE, 50)),

	CANNON(Map.of(Resource.WOOD, 250, Resource.STONE, 500, Resource.ORE, 750)),
	ARCHER_TOWER(Map.of(Resource.WOOD, 750, Resource.STONE, 500, Resource.ORE, 250)),

	FARM(Map.of(Resource.WOOD, 150, Resource.STONE, 150, Resource.ORE, 150)),
	LUMBERMILL(Map.of(Resource.WOOD, 0, Resource.STONE, 200, Resource.ORE, 200)),
	QUARRY(Map.of(Resource.WOOD, 200, Resource.STONE, 0, Resource.ORE, 200)),
	MINE(Map.of(Resource.WOOD, 200, Resource.STONE, 200, Resource.ORE, 0));

	private final Map<Resource, Integer> buildCost; // costo di costruzione dell'edificio

	BuildingType(Map<Resource, Integer> buildCost) {
		this.buildCost = Map.copyOf(buildCost);
	}

	// Restituisce il costo di costruzione del tipo di edificio corrente
	public Map<Resource, Integer> getBuildCost() {
		return this.buildCost;
	}
}
