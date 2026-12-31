package model.map;

import java.util.List;
import java.util.Set;

import model.battle.Army;

// Zona della mappa: una griglia di celle con uno stato (nascosta, in anteprima, sbloccata)
// e una guarnigione nemica da sconfiggere per sbloccarla
public interface Zone {

	// Dimensioni di ogni zona, in tile
	int WIDTH = 12;
	int HEIGHT = 9;

	// true se la posizione (locale) è dentro la zona
	boolean isInside(Position p);

	// Imposta il tipo della cella
	void setTile(Position p, TileType type);

	// Tipo della cella
	TileType getTile(Position p);

	// Imposta lo stato della zona
	void setZoneState(ZoneState visibility);

	// Stato della zona
	ZoneState getZoneState();

	// Guarnigione nemica della zona
	Army getGarrison();

	// true se un edificio può occupare esattamente queste celle: devono formare un plot intero
	boolean canPlace(List<Position> cells);

	// Numero di livelli grafici letti dal file .tmx
	int getLayerCount();

	// Imposta il gid (numero del tile di Tiled) di una cella in un livello grafico
	void setGid(int layer, Position p, int gid);

	// Gid di una cella in un livello grafico
	int getGid(int layer, Position p);

	// Plot della zona: ogni plot è un gruppo di celle PLOT collegate
	List<Set<Position>> getPlots();
}
