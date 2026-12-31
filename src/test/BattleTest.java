package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import model.common.Resource;
import model.battle.*;
import model.building.*;
import model.game.*;
import model.map.*;

class BattleTest {

	private static final String FOLDER = "Game/files_zones";

	private Game newGame(Village v, ArmyImpl a) throws Exception {
		final Player p = new PlayerImpl(v, a);
		final GameMap map = MapBuilder.build(FOLDER);
		return new GameImpl(p, new BattleManagerImpl(p, map, new WaveScheduleImpl()));
	}

	// ---------- Army ----------
	@Test
	void armyTotals() {
		final ArmyImpl a = new ArmyImpl();
		a.add(TroopType.SOLDIER, 3);
		a.add(TroopType.ARCHER, 2);
		assertEquals(5, a.totalUnits());
		assertEquals(10, a.getTotalAttack());
		assertEquals(8, a.getTotalDefense());
	}

	@Test
	void upgradeRaisesStats() {
		final Army a = new ArmyImpl();
		a.add(TroopType.SOLDIER, 3);
		a.upgrade(TroopType.SOLDIER);
		assertEquals(2, a.getLevel(TroopType.SOLDIER));
		assertEquals(9, a.getTotalAttack(TroopType.SOLDIER));
		assertEquals(9, a.getTotalDefense(TroopType.SOLDIER));
	}

	@Test
	void removeNeverGoesBelowZero() {
		final Army a = new ArmyImpl();
		a.add(TroopType.SOLDIER, 2);
		a.remove(TroopType.SOLDIER, 5);
		assertEquals(0, a.count(TroopType.SOLDIER));
		assertTrue(a.isDefeated());
		assertTrue(a.getCounts().isEmpty());
	}

	@Test
	void invalidInputsAreRejected() {
		final Army a = new ArmyImpl();
		assertThrows(IllegalArgumentException.class, () -> a.add(TroopType.SOLDIER, -1));
		assertThrows(IllegalArgumentException.class, () -> a.add(EnemyType.GOBLIN, 1, 0));
		a.add(EnemyType.GOBLIN, 2, 1);
		assertThrows(IllegalArgumentException.class, () -> a.add(EnemyType.GOBLIN, 1, 2));
	}

	@Test
	void copyIsIndependent() {
		final Army a = new ArmyImpl();
		a.add(TroopType.SOLDIER, 2);
		final Army c = a.copy();
		c.add(TroopType.SOLDIER, 5);
		assertEquals(2, a.count(TroopType.SOLDIER));
		assertEquals(7, c.count(TroopType.SOLDIER));
	}

	// ---------- TroopType ----------
	@Test
	void troopCostsScaleWithLevel() {
		// costo base SOLDIER: STONE 250, ORE 500, cresce x3 per livello
		assertEquals(250, TroopType.SOLDIER.getUpgradeCost(1).get(Resource.STONE));
		assertEquals(750, TroopType.SOLDIER.getUpgradeCost(2).get(Resource.STONE));
		assertEquals(1500, TroopType.SOLDIER.getUpgradeCost(2).get(Resource.ORE));
		// addestramento base 100, cresce x1.5 per livello
		assertEquals(100, TroopType.SOLDIER.getTrainingCost(1));
		assertEquals(150, TroopType.SOLDIER.getTrainingCost(2));
	}

	@Test
	void flyingMultipliers() {
		assertEquals(0.5, TroopType.SOLDIER.getFlyingMultiplier());
		assertEquals(1.5, TroopType.ARCHER.getFlyingMultiplier());
		assertTrue(EnemyType.DRAGON.isFlying());
		assertFalse(EnemyType.GOBLIN.isFlying());
	}

	// ---------- Battle ----------
	@Test
	void strongerAttackerWinsWithLosses() {
		final Army att = new ArmyImpl();
		att.add(TroopType.SOLDIER, 6);
		final Army def = new ArmyImpl();
		def.add(TroopType.SOLDIER, 5);
		final BattleResult r = new BattleImpl(att, def).resolve();
		assertTrue(r.attackerWon());
		assertEquals(4, r.winnerLosses().get(TroopType.SOLDIER));
	}

	@Test
	void tieIsWonByDefender() {
		final Army att = new ArmyImpl();
		att.add(TroopType.SOLDIER, 1);
		final Army def = new ArmyImpl();
		def.add(TroopType.SOLDIER, 1);
		assertFalse(new BattleImpl(att, def).resolve().attackerWon());
	}

	@Test
	void archersBeatDragonButSoldiersDont() {
		final Army dragon = new ArmyImpl();
		dragon.add(EnemyType.DRAGON, 1, 1);
		final Army archers = new ArmyImpl();
		archers.add(TroopType.ARCHER, 700);
		final Army soldiers = new ArmyImpl();
		soldiers.add(TroopType.SOLDIER, 700);
		assertTrue(new BattleImpl(archers, dragon).resolve().attackerWon());
		assertFalse(new BattleImpl(soldiers, dragon).resolve().attackerWon());
	}

	// ---------- WaveSchedule ----------
	@Test
	void waveScheduleReturnsCopies() {
		final WaveSchedule s = new WaveScheduleImpl();
		assertEquals(15, s.getWave(10).orElseThrow().count(EnemyType.GOBLIN));
		assertTrue(s.getWave(11).isEmpty());
		s.getWave(10).orElseThrow().add(EnemyType.GOBLIN, 5, 1);
		assertEquals(15, s.getWave(10).orElseThrow().count(EnemyType.GOBLIN)); // la copia non tocca l'originale
	}

	// ---------- BattleManager ----------
	@Test
	void winningAttackUnlocksZoneAndCostsTroops() throws Exception {
		final ArmyImpl army = new ArmyImpl();
		army.add(TroopType.SOLDIER, 10);
		final Player p = new PlayerImpl(new VillageImpl(), army);
		final GameMap map = MapBuilder.build(FOLDER);
		final BattleManager bm = new BattleManagerImpl(p, map, new WaveScheduleImpl());

		assertTrue(bm.attackNextZone().attackerWon());
		assertEquals(9, army.count(TroopType.SOLDIER));
		assertEquals(ZoneState.UNLOCKED, map.getZone(new Position(2, 1)).getZoneState());
	}

	@Test
	void losingAttackWipesArmyAndKeepsZoneLocked() throws Exception {
		final ArmyImpl army = new ArmyImpl();
		army.add(TroopType.SOLDIER, 1);
		final Player p = new PlayerImpl(new VillageImpl(), army);
		final GameMap map = MapBuilder.build(FOLDER);
		final BattleManager bm = new BattleManagerImpl(p, map, new WaveScheduleImpl());

		assertFalse(bm.attackNextZone().attackerWon());
		assertTrue(army.isDefeated());
		final Zone zone = map.getZone(new Position(2, 1));
		assertEquals(ZoneState.PREVIEW, zone.getZoneState());
		assertEquals(4, zone.getGarrison().count(EnemyType.GOBLIN));
	}

	@Test
	void attackWithoutTroopsThrows() throws Exception {
		final Player p = new PlayerImpl(new VillageImpl(), new ArmyImpl());
		final BattleManager bm = new BattleManagerImpl(p, MapBuilder.build(FOLDER), new WaveScheduleImpl());
		assertThrows(IllegalStateException.class, bm::attackNextZone);
	}

	@Test
	void defenseWaveWithoutArmyAppliesPenalty() throws Exception {
		final Player p = new PlayerImpl(new VillageImpl(), new ArmyImpl());
		p.addResource(Resource.WOOD, 1000);
		final BattleManager bm = new BattleManagerImpl(p, MapBuilder.build(FOLDER), new WaveScheduleImpl());

		assertTrue(bm.defenseWave(5).isEmpty());
		final Optional<BattleResult> r = bm.defenseWave(10);
		assertTrue(r.orElseThrow().attackerWon());
		// ondata del giorno 10: 15 goblin senza perdite (attacco 15)
		// penalità = 20 * 10 (giorno) + 10 * 15 (attacco rimasto) = 350
		assertEquals(650, p.getResource(Resource.WOOD));
	}

	@Test
	void defenseWaveWonByPlayerKeepsResources() throws Exception {
		final ArmyImpl army = new ArmyImpl();
		army.add(TroopType.SOLDIER, 10);
		final Player p = new PlayerImpl(new VillageImpl(), army);
		p.addResource(Resource.WOOD, 100);
		final BattleManager bm = new BattleManagerImpl(p, MapBuilder.build(FOLDER), new WaveScheduleImpl());

		assertFalse(bm.defenseWave(10).orElseThrow().attackerWon());
		// forza giocatore 20 * 20 = 400, ondata 15 * 15 = 225: perde 225/400 delle truppe, cioè 6 su 10
		assertEquals(4, army.count(TroopType.SOLDIER));
		assertEquals(100, p.getResource(Resource.WOOD));
	}

	// ---------- Game ----------
	@Test
	void nextDayCollectsProductionAndAdvances() throws Exception {
		final Village v = new VillageImpl();
		v.addBuilding(new ResourceExtractor(BuildingType.FARM, new ZoneImpl(), new Position(0, 0)));
		final Game game = newGame(v, new ArmyImpl());
		game.nextDay();
		assertEquals(1, game.getCurrentDay());
		assertEquals(150, game.getPlayer().getResource(Resource.FOOD)); // Farm livello 1
	}

	@Test
	void gameKeepsRunningThroughWaves() throws Exception {
		final Game game = newGame(new VillageImpl(), new ArmyImpl());
		for (int i = 0; i < 10; i++)
			game.nextDay();
		assertEquals(10, game.getCurrentDay());
		assertTrue(game.isRunning());
	}

	@Test
	void trainTroopsRespectsDailyLimitAndFood() throws Exception {
		final Village v = new VillageImpl();
		v.addBuilding(new Barracks(new ZoneImpl(), new Position(0, 0)));
		final ArmyImpl army = new ArmyImpl();
		final Game game = newGame(v, army);

		assertEquals(ActionResult.NOT_ENOUGH_RESOURCES, game.trainTroops(TroopType.SOLDIER, 1)); // niente cibo
		game.getPlayer().addResource(Resource.FOOD, 300);
		assertEquals(ActionResult.INVALID_AMOUNT, game.trainTroops(TroopType.SOLDIER, 0));
		// Barracks livello 1: 2 truppe al giorno, 100 FOOD ciascuna
		assertEquals(2, game.getMaxTrainable(TroopType.SOLDIER));
		assertEquals(ActionResult.SUCCESS, game.trainTroops(TroopType.SOLDIER, 2));
		assertEquals(2, army.count(TroopType.SOLDIER));
		assertEquals(100, game.getPlayer().getResource(Resource.FOOD));
		assertEquals(ActionResult.NO_TRAINING_LEFT, game.trainTroops(TroopType.SOLDIER, 1)); // quota finita
	}

	@Test
	void upgradeTroopNeedsAcademyLevel() throws Exception {
		final Village v = new VillageImpl();
		final ArmyImpl army = new ArmyImpl();
		army.add(TroopType.SOLDIER, 1);
		final Game game = newGame(v, army);
		game.getPlayer().addResource(Resource.STONE, 300);
		game.getPlayer().addResource(Resource.ORE, 600);

		assertEquals(ActionResult.NO_ACADEMY, game.upgradeTroop(TroopType.SOLDIER));
		final Academy academy = new Academy(new ZoneImpl());
		v.addBuilding(academy);
		assertEquals(ActionResult.TROOP_MAX_LEVEL, game.upgradeTroop(TroopType.SOLDIER)); // Academy livello 1
		academy.upgrade();
		assertEquals(ActionResult.SUCCESS, game.upgradeTroop(TroopType.SOLDIER));
		assertEquals(2, army.getLevel(TroopType.SOLDIER));
		// costo dal livello 1: STONE 250, ORE 500
		assertEquals(50, game.getPlayer().getResource(Resource.STONE));
		assertEquals(100, game.getPlayer().getResource(Resource.ORE));
	}

	@Test
	void attackThroughGame() throws Exception {
		final ArmyImpl army = new ArmyImpl();
		final Game game = newGame(new VillageImpl(), army);
		assertTrue(game.attack().isEmpty()); // nessuna truppa
		army.add(TroopType.SOLDIER, 10);
		assertTrue(game.attack().orElseThrow().attackerWon());
	}
}
