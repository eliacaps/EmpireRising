package model.game;

import java.util.*;

import model.common.Resource;
import model.battle.*;
import model.building.*;
import model.map.GameMap;

// Implementazione di Game: qui stanno tutte le regole di gioco; ogni azione restituisce un ActionResult
public class GameImpl implements Game {

	private static final int LAST_DAY = 100;   // giorno dell'ultima ondata
	private static final Set<BuildingType> NOT_REMOVABLE =
			Set.of(BuildingType.TOWN_HALL, BuildingType.ACADEMY, BuildingType.BARRACKS);

	private final Player player;
	private final BattleManager battleManager;
	private int currentDay;
	private GameStatus status;

	public GameImpl(Player player, BattleManager battleManager) {
		this.player = player;
		this.battleManager = battleManager;
		this.status = GameStatus.RUNNING;
		this.currentDay = 0;
	}

	@Override
	public int getCurrentDay() {
		return this.currentDay;
	}

	// Passa al giorno successivo e restituisce l'esito dell'eventuale ondata nemica
	@Override
	public Optional<BattleResult> nextDay() {
		if (!this.isRunning())
			throw new IllegalStateException("La partita non è in corso");
		this.currentDay++;
		this.player.collectDailyProduction();
		this.player.getVillage().resetBarracks();
		final Optional<BattleResult> defense = this.battleManager.defenseWave(this.currentDay);
		this.updateStatus(defense);
		return defense;
	}

	@Override
	public GameStatus getStatus() {
		return this.status;
	}

	@Override
	public boolean isRunning() {
		return this.status == GameStatus.RUNNING;
	}
	@Override
	public Player getPlayer() {
		return this.player;
	}

	@Override
	public GameMap getMap() {
		return this.battleManager.getMap();
	}

	// Costruisce l'edificio
	@Override
	public ActionResult build(Building b) {
		if (!this.isRunning())
			return ActionResult.GAME_NOT_RUNNING;
		// senza Town Hall si può costruire solo il Town Hall
		if (this.townHall().isEmpty() && b.getType() != BuildingType.TOWN_HALL)
			return ActionResult.NO_TOWN_HALL;
		if (!this.player.canAfford(b.getType().getBuildCost()))
			return ActionResult.NOT_ENOUGH_RESOURCES;
		if (!b.getZone().canPlace(b.getOccupiedPositions()))
			return ActionResult.INVALID_PLACEMENT;
		try {
			this.player.getVillage().addBuilding(b);
		} catch (IllegalArgumentException e) {
			return ActionResult.INVALID_PLACEMENT; // sovrapposizione o edificio unico già presente
		}
		this.player.payBuild(b);
		return ActionResult.SUCCESS;
	}

	// Potenzia l'edificio
	@Override
	public ActionResult upgradeBuilding(Building b) {
		if (!this.isRunning())
			return ActionResult.GAME_NOT_RUNNING;
		final Optional<TownHall> hall = this.townHall();
		if (hall.isEmpty())
			return ActionResult.NO_TOWN_HALL;
		// il Town Hall si ferma al suo MAX_LEVEL, gli altri edifici al livello del Town Hall
		if (b == hall.get() && hall.get().isMaxLevel())
			return ActionResult.TOWN_HALL_MAX_LEVEL;
		if (b != hall.get() && b.getLevel() >= hall.get().getMaxBuildingLevel())
			return ActionResult.BUILDING_MAX_LEVEL;
		if (!this.player.canAfford(b.getUpgradeCost()))
			return ActionResult.NOT_ENOUGH_RESOURCES;
		this.player.payUpgradeBuilding(b);
		b.upgrade();
		return ActionResult.SUCCESS;
	}

	// Potenzia la truppa
	@Override
	public ActionResult upgradeTroop(TroopType type) {
		if (!this.isRunning())
			return ActionResult.GAME_NOT_RUNNING;
		// serve l'Academy, e le truppe non possono superarne il livello
		final List<Building> academies = this.player.getVillage().getBuildings(BuildingType.ACADEMY);
		if (academies.isEmpty())
			return ActionResult.NO_ACADEMY;
		final Academy academy = (Academy) academies.getFirst();
		final int level = this.player.getArmy().getLevel(type);
		if (level >= academy.getMaxTroopLevel())
			return ActionResult.TROOP_MAX_LEVEL;
		if (!this.player.payUpgradeTroop(type, level))
			return ActionResult.NOT_ENOUGH_RESOURCES;
		this.player.getArmy().upgrade(type);
		return ActionResult.SUCCESS;
	}

	// Addestra le truppe
	@Override
	public ActionResult trainTroops(TroopType type, int amount) {
		final ActionResult check = this.checkTraining(type, amount);
		if (!check.isSuccess())
			return check;
		final Army army = this.player.getArmy();
		this.player.payTrainingTroop(type, army.getLevel(type), amount);
		this.player.getVillage().registerTraining(amount);
		army.add(type, amount);
		return ActionResult.SUCCESS;
	}

	// Controlla se si può addestrare almeno una truppa
	@Override
	public ActionResult canTrain(TroopType type) {
		return this.checkTraining(type, 1);
	}

	// Massimo addestrabile adesso: il minimo tra quota giornaliera, spazio negli accampamenti e cibo
	@Override
	public int getMaxTrainable(TroopType type) {
		final Village village = this.player.getVillage();
		final Army army = this.player.getArmy();
		final int space = village.getTroopCapacity() - army.totalUnits();
		final int affordable = this.player.getResource(Resource.FOOD) / type.getTrainingCost(army.getLevel(type));
		return Math.max(0, Math.min(village.getRemainingTraining(), Math.min(space, affordable)));
	}

	// Town Hall, Academy e Barracks sono edifici fissi: si possono solo potenziare
	@Override
	public boolean isRemovable(Building b) {
		return !NOT_REMOVABLE.contains(b.getType());
	}

	// Rimuove un edificio. Le risorse oltre la nuova capacità vanno perse;
	// un Army Camp non si può togliere se le truppe non ci starebbero più
	@Override
	public ActionResult removeBuilding(Building b) {
		if (!this.isRunning())
			return ActionResult.GAME_NOT_RUNNING;
		final Village village = this.player.getVillage();
		if (!this.isRemovable(b) || !village.getBuildings().contains(b))
			return ActionResult.CANNOT_REMOVE;
		if (b instanceof ArmyCamp camp
				&& this.player.getArmy().totalUnits() > village.getTroopCapacity() - camp.getCapacity())
			return ActionResult.TROOP_SPACE_NEEDED;
		village.removeBuilding(b);
		this.player.capResources();
		return ActionResult.SUCCESS;
	}

	// Attacco alla prossima zona
	@Override
	public Optional<BattleResult> attack() {
		if (!this.isRunning())
			return Optional.empty();
		try {
			return Optional.of(this.battleManager.attackNextZone());
		} catch (IllegalStateException e) {
			return Optional.empty();
		}
	}
	// Restituisce il giorno della prossima ondata
	@Override
	public Optional<Integer> getNextWaveDay() {
		return this.battleManager.getSchedule().getNextWaveDay(this.currentDay);
	}
	// Composizione dell'ondata del giorno dato, vuota se non c'è
	@Override
	public Map<UnitType, Integer> getWaveComposition(int day) {
		return this.battleManager.getSchedule().getWave(day)
				.map(Army::getCounts)
				.orElse(Map.of());
	}

	// Power dell'ondata del giorno dato, 0 se non c'è
	@Override
	public int getWavePower(int day) {
		return this.battleManager.getSchedule().getWave(day)
				.map(Army::getTotalAttack)
				.orElse(0);
	}

	// Se è l'ultimo giorno, decide se la partita è vinta o persa
	private void updateStatus(Optional<BattleResult> defense) {
		if (this.currentDay != LAST_DAY)
			return;
		final boolean lost = defense.isPresent() && defense.get().attackerWon();
		this.status = lost ? GameStatus.LOST : GameStatus.WON;
	}

	// Tutte le regole dell'addestramento, nell'ordine in cui vengono mostrate al giocatore
	private ActionResult checkTraining(TroopType type, int amount) {
		if (!this.isRunning())
			return ActionResult.GAME_NOT_RUNNING;
		if (amount <= 0)
			return ActionResult.INVALID_AMOUNT;
		final Village village = this.player.getVillage();
		final Army army = this.player.getArmy();
		if (village.getBuildings(BuildingType.BARRACKS).isEmpty())
			return ActionResult.NO_BARRACKS;
		if (amount > village.getRemainingTraining())
			return ActionResult.NO_TRAINING_LEFT;
		if (army.totalUnits() + amount > village.getTroopCapacity())
			return ActionResult.NO_TROOP_SPACE;
		final int cost = type.getTrainingCost(army.getLevel(type)) * amount;
		if (!this.player.canAfford(Map.of(Resource.FOOD, cost)))
			return ActionResult.NOT_ENOUGH_RESOURCES;
		return ActionResult.SUCCESS;
	}

	// Town Hall del villaggio, vuoto se non è ancora stato costruito
	private Optional<TownHall> townHall() {
		return this.player.getVillage().getBuildings(BuildingType.TOWN_HALL).stream()
				.map(b -> (TownHall) b)
				.findFirst();
	}
}
