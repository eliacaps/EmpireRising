package model.battle;

// Scontro tra un attaccante e un difensore
public interface Battle {

	// Calcola l'esito: chi ha vinto e quante truppe ha perso il vincitore
	BattleResult resolve();
}
