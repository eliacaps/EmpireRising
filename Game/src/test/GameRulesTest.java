package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.battle.*;
import model.building.*;
import model.common.Resource;
import model.game.*;
import model.map.*;

// Test delle regole di gioco gestite da Game tramite ActionResult,
// della rimozione degli edifici, delle difese e dei valori iniziali della partita
class GameRulesTest {

	private static final String FOLDER = "Game/files_zones";

	private Game game;
	private Village village;
	private Zone zone; // zona di prova: gli edifici si aggiungono direttamente al villaggio

	@BeforeEach
	void setUp() throws Exception {
		this.game = GameBuilder.build(FOLDER); // 1000 di ogni risorsa e 5 soldati
		this.village = this.game.getPlayer().getVillage();
		this.zone = new ZoneImpl();
	}

	// ---------- Valori iniziali ----------
	@Test
	void gameBuilderStartValues() {
		assertEquals(5, this.game.getPlayer().getArmy().count(TroopType.SOLDIER));
		for (final Resource r : Resource.values()) {
			assertEquals(1000, this.game.getPlayer().getResource(r));
		}
		// la zona iniziale è sbloccata e c'è una zona da attaccare
		assertEquals(ZoneState.UNLOCKED, this.game.getMap().getZone(new Position(1, 1)).getZoneState());
		assertTrue(this.game.getMap().getPreviewZone().isPresent());
	}

	// ---------- Costruzione ----------
	@Test
	void buildNeedsTownHallFirst() {
		assertEquals(ActionResult.NO_TOWN_HALL, this.game.build(new ArmyCamp(this.zone, new Position(0, 0))));
	}

	// ---------- Potenziamento edifici ----------
	@Test
	void upgradeBuildingWithoutTownHall() {
		assertEquals(ActionResult.NO_TOWN_HALL,
				this.game.upgradeBuilding(new ArmyCamp(this.zone, new Position(0, 0))));
	}

	@Test
	void buildingsCannotExceedTownHallLevel() {
		final TownHall hall = new TownHall(this.zone);
		final ArmyCamp camp = new ArmyCamp(this.zone, new Position(0, 0));
		this.village.addBuilding(hall);
		this.village.addBuilding(camp);

		// Town Hall e Army Camp entrambi al livello 1
		assertEquals(ActionResult.BUILDING_MAX_LEVEL, this.game.upgradeBuilding(camp));
		// Town Hall da 1 a 2: costa 100 * 3.3 = 330 di ogni risorsa
		assertEquals(ActionResult.SUCCESS, this.game.upgradeBuilding(hall));
		assertEquals(670, this.game.getPlayer().getResource(Resource.WOOD));
		// ora l'Army Camp può salire: WOOD 375, STONE 125, ORE 625
		assertEquals(ActionResult.SUCCESS, this.game.upgradeBuilding(camp));
		assertEquals(2, camp.getLevel());
		assertEquals(295, this.game.getPlayer().getResource(Resource.WOOD));
		assertEquals(45, this.game.getPlayer().getResource(Resource.ORE));
	}

	@Test
	void townHallStopsAtMaxLevelThroughGame() {
		final TownHall hall = new TownHall(this.zone);
		this.village.addBuilding(hall);
		for (int i = 0; i < 4; i++) {
			hall.upgrade(); // fino al livello 5
		}
		assertEquals(ActionResult.TOWN_HALL_MAX_LEVEL, this.game.upgradeBuilding(hall));
	}

	@Test
	void upgradeBuildingWithoutResources() {
		final TownHall hall = new TownHall(this.zone);
		this.village.addBuilding(hall);
		this.game.getPlayer().applyDefeatPenalty(1000); // azzera tutte le risorse
		assertEquals(ActionResult.NOT_ENOUGH_RESOURCES, this.game.upgradeBuilding(hall));
		assertEquals(1, hall.getLevel());
	}

	// ---------- Addestramento ----------
	@Test
	void trainingNeedsBarracksAndSpace() {
		assertEquals(ActionResult.NO_BARRACKS, this.game.canTrain(TroopType.SOLDIER));
		this.village.addBuilding(new Barracks(this.zone, new Position(0, 0)));
		assertEquals(ActionResult.SUCCESS, this.game.canTrain(TroopType.SOLDIER));
		// 5 soldiers + 5 = capacità base 10: piena
		this.game.getPlayer().getArmy().add(TroopType.SOLDIER, 5);
		assertEquals(ActionResult.NO_TROOP_SPACE, this.game.canTrain(TroopType.SOLDIER));
		assertEquals(0, this.game.getMaxTrainable(TroopType.SOLDIER));
	}

	// ---------- Rimozione edifici ----------
	@Test
	void fixedBuildingsAreNotRemovable() {
		final TownHall hall = new TownHall(this.zone);
		final Academy academy = new Academy(this.zone);
		final Barracks barracks = new Barracks(this.zone, new Position(4, 5));
		this.village.addBuilding(hall);
		this.village.addBuilding(academy);
		this.village.addBuilding(barracks);

		for (final Building b : List.of(hall, academy, barracks)) {
			assertFalse(this.game.isRemovable(b));
			assertEquals(ActionResult.CANNOT_REMOVE, this.game.removeBuilding(b));
		}
		assertEquals(3, this.village.getBuildings().size());
	}

	@Test
	void removeBuildingNotInVillage() {
		final Storage storage = new Storage(this.zone, new Position(0, 0));
		assertTrue(this.game.isRemovable(storage));
		assertEquals(ActionResult.CANNOT_REMOVE, this.game.removeBuilding(storage));
	}

	@Test
	void removingStorageLosesExtraResources() {
		final Storage storage = new Storage(this.zone, new Position(0, 0));
		this.village.addBuilding(storage);
		// capacità 1000 + 500: si arriva a 1500
		this.game.getPlayer().addResource(Resource.WOOD, 500);
		assertEquals(1500, this.game.getPlayer().getResource(Resource.WOOD));

		assertEquals(ActionResult.SUCCESS, this.game.removeBuilding(storage));
		assertTrue(this.village.getBuildings().isEmpty());
		assertEquals(1000, this.game.getPlayer().getResource(Resource.WOOD)); // le eccedenze vanno perse
	}

	@Test
	void armyCampCannotBeRemovedIfTroopsWouldNotFit() {
		final ArmyCamp camp = new ArmyCamp(this.zone, new Position(0, 0));
		this.village.addBuilding(camp);
		// capacità 10 + 5 = 15; con 12 truppe togliere il camp lascerebbe 12 > 10
		this.game.getPlayer().getArmy().add(TroopType.SOLDIER, 7);
		assertEquals(ActionResult.TROOP_SPACE_NEEDED, this.game.removeBuilding(camp));
		assertEquals(1, this.village.getBuildings().size());

		// con 10 truppe ci stanno ancora tutte
		this.game.getPlayer().getArmy().remove(TroopType.SOLDIER, 2);
		assertEquals(ActionResult.SUCCESS, this.game.removeBuilding(camp));
	}

	@Test
	void capResourcesKeepsValuesUnderCapacity() {
		final Player p = new PlayerImpl(new VillageImpl(), new ArmyImpl());
		p.addResource(Resource.FOOD, 300);
		p.capResources();
		assertEquals(300, p.getResource(Resource.FOOD)); // sotto la capacità non cambia nulla
	}

	// ---------- Difese ----------
	@Test
	void defenseBuildingsHelpTheDefender() {
		final Army att = new ArmyImpl();
		att.add(TroopType.SOLDIER, 6);
		final Army def = new ArmyImpl();
		def.add(TroopType.SOLDIER, 5);
		// senza difese vince l'attaccante: 12 * 12 = 144 contro 10 * 10 = 100
		assertTrue(new BattleImpl(att, def).resolve().attackerWon());
		// con un cannone: (10 + 20) * 10 = 300 contro 144
		final DefenseBuilding cannon = new DefenseBuilding(BuildingType.CANNON, this.zone, new Position(0, 0));
		assertFalse(new BattleImpl(att, def, List.of(cannon)).resolve().attackerWon());
	}

	@Test
	void battleAcceptsAnyDefense() {
		// Defense è un'interfaccia: la battaglia non dipende dagli edifici
		final Defense wall = new Defense() {
			@Override
			public int getGroundDamage() { return 100; }
			@Override
			public int getAirDamage() { return 0; }
		};
		final Army att = new ArmyImpl();
		att.add(TroopType.SOLDIER, 6);
		final Army def = new ArmyImpl();
		def.add(TroopType.SOLDIER, 5);
		assertFalse(new BattleImpl(att, def, List.of(wall)).resolve().attackerWon());
	}

	@Test
	void defensesAloneDoNotDefend() {
		// scelta di design: senza truppe la difesa totale è 0, quindi anche la forza
		final Army att = new ArmyImpl();
		att.add(TroopType.SOLDIER, 1);
		final DefenseBuilding cannon = new DefenseBuilding(BuildingType.CANNON, this.zone, new Position(0, 0));
		assertTrue(new BattleImpl(att, new ArmyImpl(), List.of(cannon)).resolve().attackerWon());
	}

	// ---------- Record ----------
	@Test
	void positionIsAValueObject() {
		assertEquals(new Position(3, 4), new Position(3, 4));
		assertEquals(new Position(3, 4).hashCode(), new Position(3, 4).hashCode());
		assertNotEquals(new Position(3, 4), new Position(4, 3));
		assertEquals("Position[x=3, y=4]", new Position(3, 4).toString());
	}

	@Test
	void battleResultIsImmutable() {
		final Map<UnitType, Integer> losses = new HashMap<>(Map.of(TroopType.SOLDIER, 2));
		final BattleResult r = new BattleResult(true, losses);
		losses.put(TroopType.SOLDIER, 99); // modificare la mappa originale non cambia il risultato
		assertEquals(2, r.winnerLosses().get(TroopType.SOLDIER));
		assertThrows(UnsupportedOperationException.class,
				() -> r.winnerLosses().put(TroopType.ARCHER, 1));
	}
}
