package model.battle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Battaglia risolta in un colpo solo: vince chi ha la forza (attacco effettivo × difesa) maggiore.
// Il vincitore perde una frazione delle truppe pari a forza dello sconfitto / forza del vincitore
public class BattleImpl implements Battle {

	private final Army attacker;
	private final Army defender;
	private final List<Defense> defenderBuildings;

	// Battaglia senza difese (es. attacco a una zona)
	public BattleImpl(Army attacker, Army defender) {
		this(attacker, defender, List.of());
	}

	// Battaglia in cui il difensore ha anche delle difese (es. ondata contro il villaggio)
	public BattleImpl(Army attacker, Army defender, List<? extends Defense> defenderBuildings) {
		this.attacker = attacker;
		this.defender = defender;
		this.defenderBuildings = defenderBuildings == null ? List.of() : List.copyOf(defenderBuildings);
	}

	// Risolve lo scontro: restituisce chi ha vinto e le truppe perse dal vincitore
	@Override
	public BattleResult resolve() {
		final double attackerPower = this.strength(attacker, defender, List.of());
		final double defenderPower = this.strength(defender, attacker, defenderBuildings);

		final boolean attackerWon = attackerPower > defenderPower;   // In caso di parità vince il difensore
		final Army winner = attackerWon ? attacker : defender;
		final double winnerPower = attackerWon ? attackerPower : defenderPower;
		final double loserPower = attackerWon ? defenderPower : attackerPower;

		final double lostFraction = winnerPower == 0 ? 0 : loserPower / winnerPower;
		return new BattleResult(attackerWon, this.losses(winner, lostFraction));
	}

	// Restituisce la forza (attacco effettivo x difesa) del primo esercito passato
	private double strength(Army own, Army enemy, List<Defense> buildings) {
		return this.effectiveAttack(own, enemy, buildings) * own.getTotalDefense();
	}

	// Restituisce l'attacco effettivo dell'esercito sommato al danno delle difese
	private double effectiveAttack(Army own, Army enemy, List<Defense> buildings) {
		final double flyingCount = this.flyingCount(enemy);
		double total = 0;
		for (final UnitType type : own.getCounts().keySet()) {
			// attacco del tipo, pesato sui nemici: contro la parte volante vale il moltiplicatore, contro quella di terra vale 1
			total += own.getTotalAttack(type)
					* (flyingCount * type.getFlyingMultiplier() + (1 - flyingCount));
		}
		total += this.defenseBuildingsDamage(buildings, flyingCount);
		return total;
	}

	// Restituisce il danno delle difese ponderato su nemici di terra e volanti
	private double defenseBuildingsDamage(List<Defense> buildings, double flyingCount) {
		if (buildings.isEmpty()) {
			return 0;
		}
		final int groundDamage = buildings.stream()
				.mapToInt(Defense::getGroundDamage)
				.sum();
		final int airDamage = buildings.stream()
				.mapToInt(Defense::getAirDamage)
				.sum();
		return groundDamage * (1.0 - flyingCount) + airDamage * flyingCount;
	}

	// Restituisce la frazione (valore tra 0 e 1) di truppe volanti dell'esercito
	private double flyingCount(Army army) {
		final int total = army.totalUnits();
		if (total == 0) {
			return 0;
		}
		final int flying = army.getCounts().entrySet().stream()
				.filter(e -> e.getKey().isFlying())
				.mapToInt(Map.Entry::getValue)
				.sum();
		return (double) flying / total;
	}

	// Restituisce le truppe perse dal vincitore: la stessa frazione per ogni tipo, arrotondata
	private Map<UnitType, Integer> losses(Army winner, double fraction) {
		final Map<UnitType, Integer> lost = new HashMap<>();
		winner.getCounts().forEach((type, n) -> {
			final int l = (int) Math.round(n * fraction);
			if (l > 0) {
				lost.put(type, l);
			}
		});
		return lost;
	}
}
