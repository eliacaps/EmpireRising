package controller;

import java.util.*;

import model.building.Building;
import model.game.Game;
import model.map.GameMap;
import model.map.Position;
import model.map.Zone;
import model.map.ZoneState;
import view.game.BuildingData;
import view.game.MainScreen;

// Classe che legge i dati del model e li passa alla view
public class Presenter {

	private static final int LAYERS = 2; // Ogni zona ha 2 livelli di tiles

	private final Game game;
	private final GameMap map;
	private final MainScreen screen;

	public Presenter(Game game, GameMap map, MainScreen screen) {
		this.game = game;
		this.map = map;
		this.screen = screen;
	}

	// Aggiorna tutta la view
	public void refreshAll() {
		this.showMap();
		this.showBuildings();
		this.showDay();
		this.showResources();
		this.showWave();
		this.showGain();
	}

	// Traduce la mappa del model in griglie semplici per la view (una per livello)
	public void showMap() {
		List<int[][]> layers = new ArrayList<>();
		for (int l = 0; l < LAYERS; l++) {
			layers.add(new int[GameMap.ROWS * Zone.HEIGHT][GameMap.COLS * Zone.WIDTH]);
		}
		ZoneState[][] states = new ZoneState[GameMap.ROWS][GameMap.COLS];
		// Ciclo le zone
		for (int zy = 0; zy < GameMap.ROWS; zy++) {
			for (int zx = 0; zx < GameMap.COLS; zx++) {
				Zone z = this.map.getZone(new Position(zx, zy));
				states[zy][zx] = z.getZoneState();
				// Ciclo i livelli di una zona
				for (int l = 0; l < z.getLayerCount(); l++) {
					// Scorre i tile della zona nel livello corrente
					for (int y = 0; y < Zone.HEIGHT; y++) {
						for (int x = 0; x < Zone.WIDTH; x++) {
							// Copia il gid del tile (x, y) della zona nella cella corrispondente della griglia globale
							layers.get(l)[zy * Zone.HEIGHT + y][zx * Zone.WIDTH + x] = z.getGid(l, new Position(x, y));
						}
					}
				}
			}
		}
		this.screen.setMap(layers, states);
		this.showPlots();
	}

	// Traduce gli edifici del villaggio in sprite con coordinate globali
	public void showBuildings() {
		List<BuildingData> sprites = new ArrayList<>();
		for (int zy = 0; zy < GameMap.ROWS; zy++) {
			for (int zx = 0; zx < GameMap.COLS; zx++) {
				Zone z = this.map.getZone(new Position(zx, zy));
				for (Building b : this.game.getPlayer().getVillage().getBuildings()) {
					if (b.getZone() == z) {
						sprites.add(new BuildingData(b.getType().name(),
								zx * Zone.WIDTH + b.getPosition().x(),
								zy * Zone.HEIGHT + b.getPosition().y(),
								b.getSize(),
								b.getLevel()));
					}
				}
			}
		}
		this.screen.setBuildings(sprites);
		this.showGain();
	}
	// Legge il giorno corrente e lo manda all'Hud
	public void showDay() {
		this.screen.setDay(this.game.getCurrentDay());
	}

	// Legge le risorse e le manda nella ResourceBar
	public void showResources() {
		this.screen.setResources(
				this.game.getPlayer().getResources(),
				this.game.getPlayer().getVillage().getResourceCapacity());
	}

	// Legge i dati della prossima ondata e li manda all'Hud
	public void showWave() {
		Optional<Integer> day = this.game.getNextWaveDay();
		Map<String, Integer> troops = new LinkedHashMap<>();
		int power = 0;
		if (day.isPresent()) {
			this.game.getWaveComposition(day.get())
					.forEach((type, amount) -> troops.put(this.capitalize(type.toString()), amount));
			power = this.game.getWavePower(day.get());
		}
		this.screen.setNextWave(day, power, troops);
	}

	// Legge quanto produce ogni risorsa al giorno e lo manda all'Hud
	public void showGain() {
		Map<String, Integer> gains = new LinkedHashMap<>();
		this.game.getPlayer().getVillage().getDailyProduction()
				.forEach((res, amount) -> gains.put(this.capitalize(res.toString()), amount));
		this.screen.setDailyGain(gains);
	}

	// Manda alla view i plot come {col, row, larghezza, altezza} in coordinate globali
	private void showPlots() {
		List<int[]> plots = new ArrayList<>();
		for (int zy = 0; zy < GameMap.ROWS; zy++) {
			for (int zx = 0; zx < GameMap.COLS; zx++) {
				for (Set<Position> plot : this.map.getZone(new Position(zx, zy)).getPlots()) {
					int minX = plot.stream().mapToInt(Position::x).min().getAsInt();
					int maxX = plot.stream().mapToInt(Position::x).max().getAsInt();
					int minY = plot.stream().mapToInt(Position::y).min().getAsInt();
					int maxY = plot.stream().mapToInt(Position::y).max().getAsInt();
					plots.add(new int[] {zx * Zone.WIDTH + minX, zy * Zone.HEIGHT + minY,
						maxX - minX + 1, maxY - minY + 1});
				}
			}
		}
		this.screen.setPlots(plots);
	}

	// Trasforma un nome in maiuscolo in uno con solo l'iniziale maiuscola
	private String capitalize(String name) {
		return name.charAt(0) + name.substring(1).toLowerCase();
	}
}
