package controller;

import model.building.*;
import model.map.Position;
import model.map.Zone;

// Crea l'edificio giusto a partire dal suo tipo
public class BuildingFactory {

	private BuildingFactory() { } // classe di utilità: non si istanzia

	// Crea l'edificio del tipo scelto, con il costruttore giusto per ogni tipo
	public static Building create(BuildingType type, Zone zone, Position pos) {
		return switch (type) {
			case TOWN_HALL -> new TownHall(zone);
			case ACADEMY -> new Academy(zone);
			case BARRACKS -> new Barracks(zone, pos);
			case ARMY_CAMP -> new ArmyCamp(zone, pos);
			case STORAGE -> new Storage(zone, pos);
			case CANNON, ARCHER_TOWER -> new DefenseBuilding(type, zone, pos);
			case FARM, LUMBERMILL, QUARRY, MINE -> new ResourceExtractor(type, zone, pos);
		};
	}
}
