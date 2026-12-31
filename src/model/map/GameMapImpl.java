package model.map;

import java.util.*;

// Implementazione di GameMap: griglia 4x3 di zone, sbloccate una alla volta in un ordine fisso
public class GameMapImpl implements GameMap {
	private final Map<Position, Zone> zones = new HashMap<>();
	private final List<Zone> unlockOrder = new ArrayList<>();
	private int nextToUnlock = 1;

	// Aggiunge una zona alla mappa e la registra nell'ordine di sblocco
	@Override
	public void addZone(Position pos, Zone z) {
		if (pos.x() < 0 || pos.x() >= COLS || pos.y() < 0 || pos.y() >= ROWS)
			throw new IllegalArgumentException("Posizione fuori dalla mappa");
		if (zones.containsKey(pos))
			throw new IllegalArgumentException("Posizione già occupata");
		if (zones.containsValue(z))
			throw new IllegalArgumentException("Zona già presente");
		zones.put(pos, z);
		unlockOrder.add(z);
	}

	// Restituisce la zona nella posizione data
	@Override
	public Zone getZone(Position pos) {
		Zone z = zones.get(pos);
		if (z == null)
			throw new IllegalArgumentException("Nessuna zona in quella posizione");
		return z;
	}

	// Sblocca la zona in Preview e mette in Preview la successiva
	@Override
	public boolean unlockNext() {
		if (nextToUnlock >= unlockOrder.size())
			return false;

		unlockOrder.get(nextToUnlock).setZoneState(ZoneState.UNLOCKED);
		nextToUnlock++;

		if (nextToUnlock < unlockOrder.size())
			unlockOrder.get(nextToUnlock).setZoneState(ZoneState.PREVIEW);
		return true;
	}

	// Stato iniziale: prima zona sbloccata, seconda in anteprima
	@Override
	public void initStates() {
		unlockOrder.get(0).setZoneState(ZoneState.UNLOCKED);
		unlockOrder.get(1).setZoneState(ZoneState.PREVIEW);
	}

	// Restituisce la zona in Preview, vuoto se sono tutte sbloccate
	@Override
	public Optional<Zone> getPreviewZone() {
		if (nextToUnlock >= unlockOrder.size())
			return Optional.empty();
		return Optional.of(unlockOrder.get(nextToUnlock));
	}
}

