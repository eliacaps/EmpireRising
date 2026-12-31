package model.game;

// Esito di un'azione del giocatore: SUCCESS oppure il motivo per cui l'azione non è stata eseguita.
// Le regole stanno solo nel model (GameImpl); il controller traduce l'esito in un messaggio per l'utente
public enum ActionResult {
	SUCCESS,
	GAME_NOT_RUNNING,
	NO_TOWN_HALL,
	NO_ACADEMY,
	NO_BARRACKS,
	TOWN_HALL_MAX_LEVEL,   // il Town Hall è al suo livello massimo
	BUILDING_MAX_LEVEL,    // l'edificio ha raggiunto il livello del Town Hall
	TROOP_MAX_LEVEL,       // la truppa ha raggiunto il livello dell'Academy
	NOT_ENOUGH_RESOURCES,
	INVALID_PLACEMENT,
	NO_TRAINING_LEFT,
	NO_TROOP_SPACE,
	INVALID_AMOUNT,
	CANNOT_REMOVE,         // Town Hall, Academy e Barracks non si possono rimuovere
	TROOP_SPACE_NEEDED;    // togliendo l'Army Camp le truppe non avrebbero più spazio

	// true solo se l'azione è stata eseguita
	public boolean isSuccess() {
		return this == SUCCESS;
	}
}
