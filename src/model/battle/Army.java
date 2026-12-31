package model.battle;

import java.util.Map;

// Esercito: per ogni tipo di unità tiene quantità e livello.
// Lo usano sia il giocatore sia i nemici (guarnigioni delle zone e ondate)
public interface Army {

	// Aggiunge truppe di un tipo: se il tipo c'è già mantiene il suo livello, altrimenti parte dal livello 1
	void add(UnitType type, int amount);

	// Aggiunge truppe di un tipo a un livello preciso (usato per i nemici)
	void add(UnitType type, int amount, int level);

	// Toglie truppe di un tipo, senza scendere sotto zero
	void remove(UnitType type, int amount);

	// Alza di uno il livello di tutte le unità di quel tipo
	void upgrade(UnitType type);

	// Numero di unità di quel tipo
	int count(UnitType type);

	// Numero totale di unità
	int totalUnits();

	// Livello delle unità di quel tipo (1 se il tipo non è presente)
	int getLevel(UnitType type);

	// Attacco totale delle unità di quel tipo
	int getTotalAttack(UnitType type);

	// Attacco totale dell'esercito
	int getTotalAttack();

	// Difesa totale delle unità di quel tipo
	int getTotalDefense(UnitType type);

	// Difesa totale dell'esercito
	int getTotalDefense();

	// true se l'esercito non ha più unità
	boolean isDefeated();

	// Quantità per ogni tipo presente (solo i tipi con almeno un'unità)
	Map<UnitType, Integer> getCounts();

	// Copia indipendente: modificarla non cambia l'originale
	Army copy();
}
