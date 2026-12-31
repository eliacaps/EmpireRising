package model.building;

import model.map.Position;
import model.map.Zone;

// Barracks: permette di addestrare truppe, con un limite giornaliero che cresce con il livello
public class Barracks extends BuildingImpl {
	private static final int SIZE = 4;
	private static final double GROWTH_FACTOR = 2.5;
	private static final int BASE_CAPACITY = 1; // truppe addestrabili al giorno oltre al livello
	private int trainedToday;

	public Barracks(Zone zone, Position position) {
		super(SIZE, zone, position, BuildingType.BARRACKS, BuildingType.BARRACKS.getBuildCost(), GROWTH_FACTOR);
	}

	// Truppe addestrabili al giorno: 1 + livello
	public int getDailyCapacity() {
		return BASE_CAPACITY + this.getLevel();
	}

	// Truppe ancora addestrabili oggi
	public int getRemainingToday() {
		return this.getDailyCapacity() - this.trainedToday;
	}

	// Aumenta il contatore delle truppe addestrate oggi solo se è possibile addestrarne ancora
	public void train(int amount) {
		if (amount < 0 || amount > getRemainingToday()) {
			throw new IllegalArgumentException("Limite giornaliero superato");
		}
		trainedToday += amount;
	}

	// Azzera il contatore: viene chiamato a ogni nuovo giorno
	public void resetDaily() {
		trainedToday = 0;
	}

}
