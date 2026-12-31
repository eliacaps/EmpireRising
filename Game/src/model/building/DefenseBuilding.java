package model.building;

import java.util.Set;

import model.battle.Defense;
import model.map.Position;
import model.map.Zone;

// Edificio difensivo (Cannon o Archer Tower): aggiunge danno alle truppe del villaggio durante le ondate
public class DefenseBuilding extends BuildingImpl implements Defense {

	private static final int SIZE = 1;
	private static final double GROWTH_FACTOR = 2.0;
	private static final Set<BuildingType> VALID_TYPES =
			Set.of(BuildingType.CANNON, BuildingType.ARCHER_TOWER);

	public DefenseBuilding(BuildingType type, Zone zone, Position position) {
		super(SIZE, zone, position, type, type.getBuildCost(), GROWTH_FACTOR);
		if (!VALID_TYPES.contains(type)) {
			throw new IllegalArgumentException("Non è una difesa: " + type);
		}
	}

	// Restituisce il danno alle truppe di terra della difesa corrente
	@Override
	public int getGroundDamage() {
		return baseGroundDamage() * getLevel();
	}

	// Restituisce il danno alle truppe volanti della difesa corrente
	@Override
	public int getAirDamage() {
		return baseAirDamage() * getLevel();
	}

	// Restituisce il danno base alle truppe di terra della difesa corrente
	private int baseGroundDamage() {
		return switch (getType()) {
			case CANNON -> 20;
			case ARCHER_TOWER -> 10;
			default -> throw new IllegalStateException();
		};
	}

	// Restituisce il danno base alle truppe volanti della difesa corrente
	private int baseAirDamage() {
		return switch (getType()) {
			case CANNON -> 0;
			case ARCHER_TOWER -> 10;
			default -> throw new IllegalStateException();
		};
	}
}
