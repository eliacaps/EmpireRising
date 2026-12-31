package model.map;

// Tipo di cella: solo le celle PLOT sono edificabili
public enum TileType {
	OTHER(false), PLOT(true);

	private final boolean buildable;

	TileType(boolean buildable) {
		this.buildable = buildable;
	}

	public boolean isBuildable() {
		return buildable;
	}
}
