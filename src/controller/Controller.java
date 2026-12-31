package controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import model.battle.BattleResult;
import model.battle.UnitType;
import model.game.Game;
import model.game.GameStatus;
import model.map.GameMap;
import model.map.Position;
import model.map.Zone;
import view.game.MainScreen;
import view.menu.TitleScreen;
import view.observer.Observer;

// Controller Principale
// Riceve gli eventi dalla view tramite l'interfaccia observer
public class Controller implements Observer {

	private final TitleScreen menu;
	private final MainScreen screen;

	private final Game game;
	private final GameMap map;

	private final Presenter presenter;
	private final BuildController buildController;
	private final TroopController troopController;
	private final BattleController battleController;
	private final Runnable reset; // ricrea model e Controller per una nuova partita

	public Controller(TitleScreen menu, MainScreen screen, Game game, Runnable reset) {
		this.menu = menu;
		this.screen = screen;
		this.game = game;
		this.map = game.getMap();
		this.reset = reset;
		this.presenter = new Presenter(game, this.map, screen);
		this.buildController = new BuildController(game, screen, this.presenter);
		this.troopController = new TroopController(game, screen, this.presenter);
		this.battleController = new BattleController(game, this.map, screen, this.presenter);
		this.menu.setObserver(this);
		this.screen.setObserver(this);
		this.screen.setTileListener((col, row) -> this.tileClicked(col, row));
	}

	public void start() {
		this.menu.start();
	}

	@Override
	public void startGame() {
		this.menu.close();
		this.presenter.refreshAll();
		this.screen.start();
		this.screen.showWelcome();
	}

	@Override
	public void backToMenu() {
		this.screen.close();
		this.menu.start();
		// ricrea model e Controller: il nuovo Controller sostituisce questo come observer
		this.reset.run();
	}

	@Override
	public void quit() {
		System.exit(0);
	}

	@Override
	public void nextDay() {
		if (!this.game.isRunning()) {
			return;
		}
		// Copia delle truppe prima del giorno: serve se l'ondata vince e le perdi tutte
		Map<UnitType, Integer> before = new HashMap<>(this.game.getPlayer().getArmy().getCounts());
		Optional<BattleResult> defense = this.game.nextDay();
		// Aggiorna la view
		this.presenter.showDay();
		this.presenter.showResources();
		this.presenter.showWave();
		// Mostra l'esito della battaglia se è arrivata un'ondata
		defense.ifPresent(r -> this.battleController.showDefense(r, before));
		// fine partita: mostra l'esito e torna al menu (che resetta tutto)
		if (!this.game.isRunning()) {
			this.screen.showGameOver(this.game.getStatus() == GameStatus.WON);
			this.backToMenu();
		}
	}

	// In base alla zona cliccata decide a che controller delegare
	@Override
	public void tileClicked(int col, int row) {
		int zx = col / Zone.WIDTH;
		int zy = row / Zone.HEIGHT;
		Zone zone = this.map.getZone(new Position(zx, zy));
		// tile dentro la zona (0..11, 0..8)
		Position local = new Position(col % Zone.WIDTH, row % Zone.HEIGHT);

		switch (zone.getZoneState()) {
			case PREVIEW -> this.battleController.attackZone();
			case UNLOCKED -> this.buildController.buildOnTile(zone, local);
			default -> { }
		}
	}

	// Delega al TroopController
	@Override
	public void openTroops() {
		this.troopController.openTroops();
	}
}
