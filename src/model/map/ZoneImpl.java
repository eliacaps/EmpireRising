package model.map;

import java.util.*;

import model.battle.Army;
import model.battle.ArmyImpl;

// Implementazione di Zone: tipi delle celle, livelli grafici del file .tmx, stato e guarnigione
public class ZoneImpl implements Zone {
	private final List<int[][]> layers = new ArrayList<>(); // un int[HEIGHT][WIDTH] per ogni livello del .tmx
	private final TileType[][] tiles = new TileType[HEIGHT][WIDTH];
	private ZoneState visibility;
	// guarnigione nemica della zona
	private final Army garrison = new ArmyImpl();

	public ZoneImpl() {
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				tiles[y][x] = TileType.OTHER;
			}
		}
		this.visibility = ZoneState.HIDDEN;
	}

	// Controlla se la posizione è dentro la zona
	@Override
	public boolean isInside(Position p) {
		return p.x() >= 0 && p.x() < WIDTH
				&& p.y() >= 0 && p.y() < HEIGHT;
	}

	// Cambia il tipo di tile
	@Override
	public void setTile(Position p, TileType type) {
		if (!isInside(p)) {
			throw new IllegalArgumentException(p + ": Posizione fuori dalla zona");
		}
		this.tiles[p.y()][p.x()] = type;
	}

	// Restituisce il tipo di Tile nella posizione data
	@Override
	public TileType getTile(Position p) {
		if (!isInside(p)) {
			throw new IllegalArgumentException(p + ": Posizione fuori dalla zona");
		}
		return this.tiles[p.y()][p.x()];
	}

	// Imposta la nuova visibilità della zona
	@Override
	public void setZoneState(ZoneState visibility) {
		this.visibility = visibility;
	}

	// Restituisce la visibilità della zona
	@Override
	public ZoneState getZoneState() {
		return this.visibility;
	}

	// Restituisce la guarnigione nemica della zona
	@Override
	public Army getGarrison() {
		return this.garrison;
	}

	// Un edificio si può piazzare solo se le sue celle sono edificabili e coprono un plot intero
	@Override
	public boolean canPlace(List<Position> cells) {
		if (!cells.stream().allMatch(p -> isInside(p) && getTile(p).isBuildable()))
			return false;
		return plotAt(cells.get(0)).equals(new HashSet<>(cells));
	}

	// Numero di livelli di tile della zona
	@Override
	public int getLayerCount() {
		return this.layers.size();
	}

	// Imposta il gid di una cella (serve alla view per disegnare la mappa); il livello viene creato alla prima scrittura
	@Override
	public void setGid(int layer, Position p, int gid) {
		if (!isInside(p)) {
			throw new IllegalArgumentException(p + ": Posizione fuori dalla zona");
		}
		while (this.layers.size() <= layer) {
			this.layers.add(new int[HEIGHT][WIDTH]);
		}
		this.layers.get(layer)[p.y()][p.x()] = gid;
	}
	// Restituisce il gid del tile (in posizione locale) nel livello della zona
	@Override
	public int getGid(int layer, Position p) {
		if (!isInside(p)) {
			throw new IllegalArgumentException(p + ": Posizione fuori dalla zona");
		}
		return this.layers.get(layer)[p.y()][p.x()];
	}

	// Restituisce i plot della zona: ogni plot è un insieme di celle PLOT collegate
	@Override
	public List<Set<Position>> getPlots() {
		final List<Set<Position>> plots = new ArrayList<>();
		final Set<Position> seen = new HashSet<>();
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				final Position p = new Position(x, y);
				if (getTile(p).isBuildable() && !seen.contains(p)) {
					final Set<Position> plot = plotAt(p);
					seen.addAll(plot);
					plots.add(plot);
				}
			}
		}
		return plots;
	}

	// celle PLOT collegate a start (flood fill)
	private Set<Position> plotAt(Position start) {
		final Set<Position> plot = new HashSet<>();
		final Deque<Position> todo = new ArrayDeque<>(List.of(start));
		while (!todo.isEmpty()) {
			final Position p = todo.pop();
			if (isInside(p) && getTile(p).isBuildable() && plot.add(p)) {
				todo.push(new Position(p.x() + 1, p.y()));
				todo.push(new Position(p.x() - 1, p.y()));
				todo.push(new Position(p.x(), p.y() + 1));
				todo.push(new Position(p.x(), p.y() - 1));
			}
		}
		return plot;
	}
}
