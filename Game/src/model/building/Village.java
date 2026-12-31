package model.building;

import java.util.*;

import model.common.Resource;
import model.map.Position;

// Villaggio: gli edifici del giocatore e i valori che ne derivano (produzione, capacità, addestramento)
public interface Village {

	// Aggiunge un edificio alla lista degli edifici
	void addBuilding(Building b);

	// Rimuove un edificio dalla lista degli edifici
	void removeBuilding(Building b);

	// Restituisce una lista degli edifici
	List<Building> getBuildings();

	// Restituisce la lista delle difese
	List<DefenseBuilding> getDefenseBuildings();

	// Restituisce una lista di un tipo di edifici
	List<Building> getBuildings(BuildingType type);

	// Restituisce la produzione giornaliera totale per risorsa
	Map<Resource, Integer> getDailyProduction();

	// Restituisce l'edificio nella posizione passata
	Optional<Building> getBuildingAt(Position position);

	// Restituisce la quantità massima che il villaggio può contenere per ciascuna risorsa
	int getResourceCapacity();

	// Restituisce il numero di truppe che può contenere il villaggio
	int getTroopCapacity();

	// Truppe ancora addestrabili oggi
	int getRemainingTraining();

	// Registra l'addestramento distribuendolo sulle caserme
	void registerTraining(int amount);

	// Resetta tutte le caserme del villaggio
	void resetBarracks();

}
