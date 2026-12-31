package model.building;

import java.util.Map;
import java.util.List;
import model.common.Resource;
import model.map.Position;
import model.map.Zone;

// Edificio del villaggio: occupa un quadrato size x size di una zona e si può potenziare
public interface Building {

	// Restituisce la dimensione dell'edificio (es. se occupa una griglia 3x3 allora size = 3)
	int getSize();

	// Restituisce il livello dell'edificio
	int getLevel();

	// Aumenta di livello l'edificio
	void upgrade();

	// Restituisce la zona in cui si trova l'edificio
	Zone getZone();

	// Restituisce il tipo dell'edificio
	BuildingType getType();

	// Restituisce la posizione della cella in alto a sinistra dell'edificio
	Position getPosition();

	// Restituisce le celle occupate dall'edificio
	List<Position> getOccupiedPositions();

	// Restituisce il costo per passare al livello successivo
	Map<Resource, Integer> getUpgradeCost();

}
