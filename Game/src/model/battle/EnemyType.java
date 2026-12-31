package model.battle;

// Tipi di nemici: attacco, difesa e se volano. Compaiono nelle guarnigioni delle zone e nelle ondate
public enum EnemyType implements UnitType {

	GOBLIN(1, 1, MovementType.GROUND),
	HERETIC(2, 2, MovementType.GROUND),
	HARPY(3, 3, MovementType.FLYING),
	ORC(5, 5, MovementType.GROUND),
	STIRGE(10, 10, MovementType.FLYING),
	TROLL(20, 20, MovementType.GROUND),
	GOLEM(50, 50, MovementType.GROUND),
	WYVERN(100, 100, MovementType.FLYING),
	HYDRA(500, 500, MovementType.GROUND),
	DRAGON(1000, 1000, MovementType.FLYING );

	private final int attack;
	private final int defense;
	private final MovementType movementType;

	EnemyType(int attack, int defense, MovementType movementType) {
		this.attack = attack;
		this.defense = defense;

		this.movementType = movementType;
	}

	@Override
	public int getAttack(int level) {
		return UnitType.scale(this.attack, level);
	}

	@Override
	public int getDefense(int level) {
		return UnitType.scale(this.defense, level);
	}

	public MovementType getMovementType() {
		return movementType;
	}

	@Override
	public boolean isFlying() {
		return movementType == MovementType.FLYING;
	}
}
