package model.game;

import java.util.Map;

import model.common.Resource;
import model.battle.Army;
import model.battle.TroopType;
import model.building.Building;
import model.building.Village;

// Giocatore: risorse, villaggio ed esercito, con i metodi per guadagnare e spendere risorse
public interface Player {

	// Esercito del giocatore
	Army getArmy();

	// Villaggio con tutti gli edifici costruiti
	Village getVillage();

	// Risorse possedute: quantità per ogni tipo
	Map<Resource, Integer> getResources();

	// Quantità posseduta di una singola risorsa
	int getResource(Resource r);

	// Aggiunge risorse, senza superare il tetto del villaggio
	void addResource(Resource r, int amount);

	// true se il giocatore possiede almeno le quantità richieste dal costo
	boolean canAfford(Map<Resource, Integer> cost);

	// Aggiunge le risorse prodotte in un giorno dagli estrattori
	void collectDailyProduction();

	// Produzione giornaliera totale per ogni risorsa
	Map<Resource, Integer> getDailyProduction();

	// Paga il costo di costruzione dell'edificio, false se le risorse non bastano
	boolean payBuild(Building b);

	// Paga il costo di potenziamento dell'edificio, false se le risorse non bastano
	boolean payUpgradeBuilding(Building b);

	// Paga il potenziamento di una truppa dal livello dato, false se le risorse non bastano
	boolean payUpgradeTroop(TroopType type, int level);

	// Paga l'addestramento di amount truppe di quel tipo e livello, false se le risorse non bastano
	boolean payTrainingTroop(TroopType type, int level, int amount);

	// Penalità dopo una difesa fallita: toglie la stessa quantità a ogni risorsa
	void applyDefeatPenalty(int amountPerResource);

	// Riporta ogni risorsa entro la capacità attuale del villaggio (es. dopo aver rimosso uno Storage)
	void capResources();
}
