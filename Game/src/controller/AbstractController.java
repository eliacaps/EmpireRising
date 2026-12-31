package controller;

import java.util.Map;
import java.util.stream.Collectors;

import model.common.Resource;
import model.game.ActionResult;
import model.game.Game;
import view.game.MainScreen;

// Base dei controller di gioco: campi comuni, formattazione dei costi e messaggi degli esiti
public abstract class AbstractController {

	protected final Game game;
	protected final MainScreen screen;
	protected final Presenter presenter;

	protected AbstractController(Game game, MainScreen screen, Presenter presenter) {
		this.game = game;
		this.screen = screen;
		this.presenter = presenter;
	}

	// Trasforma la mappa dei costi (risorsa → quantità) in una sola stringa leggibile
	public String plainCost(Map<Resource, Integer> cost) {
		return cost.entrySet().stream()
				.filter(e -> e.getValue() > 0) // non prende le risorse con costo 0
				.map(e -> e.getKey() + " " + e.getValue())
				.collect(Collectors.joining(", ")); // stringa con valori separati da ","
	}

	// Metodo che fa la stessa cosa del precedente ma colora di rosso le risorse mancanti
	public String coloredCost(Map<Resource, Integer> cost) {
		return cost.entrySet().stream()
				.filter(e -> e.getValue() > 0)
				.map(e -> {
			String part = e.getKey() + " " + e.getValue();
			return this.game.getPlayer().getResource(e.getKey()) >= e.getValue() // confronto
					? part // normale
					: "<font color='red'>" + part + "</font>"; // colora di rosso
		})
				.collect(Collectors.joining(", "));
	}

	// Mostra il messaggio legato all'esito di un'azione del model e restituisce true se è riuscita.
	// cost serve solo per il messaggio di risorse insufficienti
	protected boolean report(ActionResult result, Map<Resource, Integer> cost) {
		final String message = switch (result) {
			case SUCCESS, GAME_NOT_RUNNING -> null; // nessun messaggio
			case NO_TOWN_HALL -> "Costruisci prima il Town Hall.";
			case NO_ACADEMY -> "Costruisci prima l'Academy.";
			case NO_BARRACKS -> "Non hai una Barracks: costruiscila per poter addestrare le truppe.";
			case TOWN_HALL_MAX_LEVEL -> "Il Town Hall è già al livello massimo.";
			case BUILDING_MAX_LEVEL -> "Livello massimo raggiunto: potenzia prima il Town Hall.";
			case TROOP_MAX_LEVEL -> "Livello massimo raggiunto: potenzia prima l'Academy.";
			case NOT_ENOUGH_RESOURCES -> "Risorse insufficienti. Costo: " + this.plainCost(cost);
			case INVALID_PLACEMENT -> "Impossibile costruire qui.";
			case NO_TRAINING_LEFT -> "Hai già addestrato il massimo di truppe per oggi: riprova dal prossimo giorno.";
			case NO_TROOP_SPACE -> "Non hai spazio negli accampamenti: costruisci o potenzia un Army Camp.";
			case INVALID_AMOUNT -> "Quantità non valida.";
			case CANNOT_REMOVE -> "Questo edificio non può essere rimosso.";
			case TROOP_SPACE_NEEDED -> "Non puoi rimuovere questo Army Camp: le tue truppe non avrebbero più spazio.";
		};
		if (message != null) {
			this.screen.showMessage(message);
		}
		return result.isSuccess();
	}
}
