package model.building;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import model.common.Resource;
import model.map.Position;
import model.map.Zone;

// Base comune di tutti gli edifici: livello, posizione, celle occupate e costo di potenziamento
public abstract class BuildingImpl implements Building {
	private int level;
	private final int size;
	private final BuildingType type;
	private final Zone zone;
	private final Position position; // cella in alto a sinistra dell'edificio
	private final Map<Resource, Integer> baseUpgradeCost; // costo base per il potenziamento dell'edificio
	private final double growthFactor; // moltiplicatore costo upgrade

	public BuildingImpl(int size, Zone zone, Position position, BuildingType type,
			Map<Resource, Integer> baseUpgradeCost, double growthFactor) {
		this.level = 1;
		this.size = size;
		this.type = type;
		this.zone = zone;
		this.position = position;
		this.baseUpgradeCost = Map.copyOf(baseUpgradeCost);
		this.growthFactor = growthFactor;
	}

	@Override
	public int getLevel() {
		return this.level;
	}

	@Override
	public void upgrade() {
		this.level++;
	}

	@Override
	public int getSize() {
		return this.size;
	}

	@Override
	public BuildingType getType() {
		return this.type;
	}

	@Override
	public Zone getZone() {
		return this.zone;
	}

	@Override
	public Position getPosition() {
		return this.position;
	}

	@Override
	public List<Position> getOccupiedPositions() {
		final List<Position> positions = new ArrayList<>();
		for (int dx = 0; dx < size; dx++) {
			for (int dy = 0; dy < size; dy++) {
				positions.add(new Position(position.x() + dx, position.y() + dy));
			}
		}
		return positions;
	}

	// Costo base × fattore^livello: più l'edificio è alto, più costa salire
	@Override
	public Map<Resource, Integer> getUpgradeCost() {
		final Map<Resource, Integer> cost = new HashMap<>();
		for (final Map.Entry<Resource, Integer> e : this.baseUpgradeCost.entrySet()) {
			cost.put(e.getKey(),
					(int) Math.round(e.getValue() * Math.pow(this.growthFactor, this.level)));
		}
		return cost;
	}
}
