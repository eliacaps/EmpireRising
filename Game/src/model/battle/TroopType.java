package model.battle;

import java.util.HashMap;
import java.util.Map;
import model.common.Resource;

// Tipi di truppe del giocatore: statistiche, costo di addestramento (in FOOD) e costo di potenziamento
public enum TroopType implements UnitType {
	SOLDIER(2, 2, 100, AttackType.MELEE, Map.of(Resource.WOOD, 0,Resource.STONE,250, Resource.ORE, 500)),
	ARCHER(2, 1, 100, AttackType.RANGED, Map.of(Resource.WOOD, 500,Resource.STONE, 250, Resource.ORE, 0));

	private static final double COST_GROWTH = 3.0;    // a ogni livello il costo di potenziamento si triplica
	private static final double RANGED_VS_FLYING = 1.5; // danno dei RANGED contro i volanti
	private static final double MELEE_VS_FLYING = 0.5; // danno dei MELEE contro i volanti

	private final int attack;
	private final int defense;
	private final int trainingCost;
	private final AttackType attackType;
	private final Map<Resource, Integer> baseUpgradeCost;

	TroopType(int attack, int defense, int trainingCost,
			AttackType attackType, Map<Resource, Integer> baseUpgradeCost) {
		this.attack = attack;
		this.defense = defense;
		this.trainingCost = trainingCost;
		this.attackType = attackType;
		this.baseUpgradeCost = Map.copyOf(baseUpgradeCost);
	}

	// Restituisce l'attacco della truppa al livello dato
	@Override
	public int getAttack(int level) {
		return UnitType.scale(this.attack, level);
	}

	// Restituisce la difesa della truppa al livello dato
	@Override
	public int getDefense(int level) {
		return UnitType.scale(this.defense, level);
	}

	// Restituisce il costo di addestramento (in FOOD) di una truppa al livello dato
	public int getTrainingCost(int level) {
		return UnitType.scale(this.trainingCost, level);
	}

	// Restituisce il tipo di attacco della truppa
	public AttackType getAttackType() {
		return this.attackType;
	}

	// Restituisce il costo per passare dal livello dato al successivo
	public Map<Resource, Integer> getUpgradeCost(int level) {
		final Map<Resource, Integer> cost = new HashMap<>();
		for (final Map.Entry<Resource, Integer> e : baseUpgradeCost.entrySet()) {
			cost.put(e.getKey(),
					(int) Math.round(e.getValue() * Math.pow(COST_GROWTH, level - 1)));
		}
		return cost;
	}

	// Moltiplicatore del danno contro i volanti: i RANGED ne fanno di più, i MELEE di meno
	@Override
	public double getFlyingMultiplier() {
		return attackType == AttackType.RANGED ? RANGED_VS_FLYING : MELEE_VS_FLYING;
	}
}

