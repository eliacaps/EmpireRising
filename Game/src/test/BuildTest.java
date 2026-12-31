package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.common.Resource;
import model.battle.ArmyImpl;
import model.building.*;
import model.game.*;
import model.map.*;

class BuildTest {

	private static final String FOLDER = "Game/files_zones";
	private Zone zone;

	@BeforeEach
	void setUp() {
		zone = new ZoneImpl();
	}

	// ---------- Edifici ----------
	@Test
	void occupiedPositionsMatchSize() {
		assertEquals(9, new ArmyCamp(zone, new Position(0, 0)).getOccupiedPositions().size());
		assertEquals(16, new TownHall(zone).getOccupiedPositions().size());
	}

	@Test
	void upgradeRaisesLevelAndCost() {
		final ArmyCamp camp = new ArmyCamp(zone, new Position(0, 0));
		assertEquals(1, camp.getLevel());
		// costo base WOOD 150, fattore 2.5 elevato al livello attuale
		assertEquals(375, camp.getUpgradeCost().get(Resource.WOOD));
		camp.upgrade();
		assertEquals(2, camp.getLevel());
		assertEquals(938, camp.getUpgradeCost().get(Resource.WOOD)); // 150 * 6.25 = 937.5
	}

	@Test
	void townHallStopsAtMaxLevel() {
		final TownHall hall = new TownHall(zone);
		for (int i = 0; i < 4; i++)
			hall.upgrade();
		assertTrue(hall.isMaxLevel());
		assertThrows(IllegalStateException.class, hall::upgrade);
	}

	@Test
	void invalidTypesAreRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> new ResourceExtractor(BuildingType.CANNON, zone, new Position(0, 0)));
		assertThrows(IllegalArgumentException.class,
				() -> new DefenseBuilding(BuildingType.FARM, zone, new Position(0, 0)));
	}

	@Test
	void extractorProduction() {
		final ResourceExtractor farm = new ResourceExtractor(BuildingType.FARM, zone, new Position(0, 0));
		assertEquals(Resource.FOOD, farm.getProducedResource());
		assertEquals(150, farm.getDailyProduction());
		farm.upgrade();
		assertEquals(300, farm.getDailyProduction());
	}

	@Test
	void defenseDamageScalesWithLevel() {
		final DefenseBuilding cannon = new DefenseBuilding(BuildingType.CANNON, zone, new Position(0, 0));
		assertEquals(20, cannon.getGroundDamage());
		assertEquals(0, cannon.getAirDamage());
		cannon.upgrade();
		assertEquals(40, cannon.getGroundDamage());
	}

	@Test
	void barracksDailyLimit() {
		final Barracks b = new Barracks(zone, new Position(0, 0));
		assertEquals(2, b.getRemainingToday()); // 1 + livello
		b.train(1);
		assertEquals(1, b.getRemainingToday());
		assertThrows(IllegalArgumentException.class, () -> b.train(2));
		b.resetDaily();
		assertEquals(2, b.getRemainingToday());
	}

	// ---------- Village ----------
	@Test
	void villageRejectsOverlap() {
		final Village v = new VillageImpl();
		v.addBuilding(new ArmyCamp(zone, new Position(0, 0)));
		assertThrows(IllegalArgumentException.class,
				() -> v.addBuilding(new ArmyCamp(zone, new Position(1, 1))));
		v.addBuilding(new ArmyCamp(zone, new Position(5, 0)));
		assertEquals(2, v.getBuildings().size());
	}

	@Test
	void villageAllowsOnlyOneTownHallAndAcademy() {
		final Village v = new VillageImpl();
		v.addBuilding(new TownHall(zone));
		assertThrows(IllegalArgumentException.class, () -> v.addBuilding(new TownHall(new ZoneImpl())));
		v.addBuilding(new Academy(zone));
		assertThrows(IllegalArgumentException.class, () -> v.addBuilding(new Academy(new ZoneImpl())));
	}

	@Test
	void townHallAndAcademyCannotBeRemoved() {
		final Village v = new VillageImpl();
		final TownHall hall = new TownHall(zone);
		v.addBuilding(hall);
		assertThrows(IllegalArgumentException.class, () -> v.removeBuilding(hall));
	}

	@Test
	void villageRemoveAndGetBuildingAt() {
		final Village v = new VillageImpl();
		final ArmyCamp camp = new ArmyCamp(zone, new Position(0, 0));
		v.addBuilding(camp);
		assertEquals(camp, v.getBuildingAt(new Position(2, 2)).orElseThrow());
		assertTrue(v.getBuildingAt(new Position(5, 5)).isEmpty());
		v.removeBuilding(camp);
		assertTrue(v.getBuildings().isEmpty());
	}

	@Test
	void villageDailyProductionSumsByResource() {
		final Village v = new VillageImpl();
		v.addBuilding(new ResourceExtractor(BuildingType.FARM, zone, new Position(0, 0)));
		v.addBuilding(new ResourceExtractor(BuildingType.FARM, zone, new Position(3, 0)));
		v.addBuilding(new ResourceExtractor(BuildingType.LUMBERMILL, zone, new Position(6, 0)));
		final Map<Resource, Integer> p = v.getDailyProduction();
		assertEquals(300, p.get(Resource.FOOD));
		assertEquals(150, p.get(Resource.WOOD));
	}

	@Test
	void villageCapacities() {
		final Village v = new VillageImpl();
		assertEquals(1000, v.getResourceCapacity());
		assertEquals(10, v.getTroopCapacity());
		v.addBuilding(new Storage(zone, new Position(0, 0)));
		v.addBuilding(new ArmyCamp(zone, new Position(4, 0)));
		assertEquals(1500, v.getResourceCapacity());
		assertEquals(15, v.getTroopCapacity());
	}

	@Test
	void trainingIsDistributedOnBarracks() {
		final Village v = new VillageImpl();
		v.addBuilding(new Barracks(zone, new Position(0, 0)));
		v.addBuilding(new Barracks(zone, new Position(4, 0)));
		assertEquals(4, v.getRemainingTraining()); // 2 caserme da 2
		v.registerTraining(3);
		assertEquals(1, v.getRemainingTraining());
		v.resetBarracks();
		assertEquals(4, v.getRemainingTraining());
	}

	// ---------- Player ----------
	private Player newPlayer() {
		return new PlayerImpl(new VillageImpl(), new ArmyImpl());
	}

	@Test
	void resourcesAreCappedByCapacity() {
		final Player p = newPlayer();
		p.addResource(Resource.WOOD, 1500);
		assertEquals(1000, p.getResource(Resource.WOOD));
	}

	@Test
	void canAffordAndPayBuild() {
		final Player p = newPlayer();
		final TownHall hall = new TownHall(zone);
		assertFalse(p.canAfford(hall.getType().getBuildCost()));
		assertFalse(p.payBuild(hall));
		// il Town Hall costa 100 di WOOD, STONE e ORE
		p.addResource(Resource.WOOD, 200);
		p.addResource(Resource.STONE, 200);
		p.addResource(Resource.ORE, 200);
		assertTrue(p.payBuild(hall));
		assertEquals(100, p.getResource(Resource.WOOD));
		assertEquals(100, p.getResource(Resource.STONE));
		assertEquals(100, p.getResource(Resource.ORE));
	}

	@Test
	void defeatPenaltyNeverGoesBelowZero() {
		final Player p = newPlayer();
		p.addResource(Resource.WOOD, 100);
		p.addResource(Resource.FOOD, 200);
		p.applyDefeatPenalty(150);
		assertEquals(0, p.getResource(Resource.WOOD));
		assertEquals(50, p.getResource(Resource.FOOD));
	}

	@Test
	void collectDailyProductionAddsResources() {
		final Player p = newPlayer();
		p.getVillage().addBuilding(new ResourceExtractor(BuildingType.FARM, zone, new Position(0, 0)));
		p.collectDailyProduction();
		assertEquals(150, p.getResource(Resource.FOOD));
	}

	// ---------- Game ----------
	@Test
	void gameBuildsTownHallOnlyOnce() throws Exception {
		final Game game = GameBuilder.build(FOLDER);
		final Zone start = MapBuilder.build(FOLDER).getZone(new Position(1, 1));
		assertTrue(game.build(new TownHall(start)).isSuccess());
		assertFalse(game.build(new TownHall(start)).isSuccess());
	}

	@Test
	void gameRejectsBuildOutsidePlot() throws Exception {
		final Game game = GameBuilder.build(FOLDER);
		final Zone start = MapBuilder.build(FOLDER).getZone(new Position(1, 1));
		assertFalse(game.build(new ArmyCamp(start, new Position(0, 0))).isSuccess()); // tile non PLOT o senza Town Hall
	}

	@Test
	void gameStartsRunningOnDayZero() throws Exception {
		final Game game = GameBuilder.build(FOLDER);
		assertTrue(game.isRunning());
		assertEquals(0, game.getCurrentDay());
	}

	@Test
	void upgradeFailsWithoutTownHallOrResources() throws Exception {
		final Game game = GameBuilder.build(FOLDER);
		assertFalse(game.upgradeBuilding(new ArmyCamp(zone, new Position(0, 0))).isSuccess());
	}
}
