package main;

import java.io.IOException;

import controller.Controller;
import model.game.Game;
import model.game.GameBuilder;
import view.game.MainScreen;
import view.menu.TitleScreen;

// Punto di avvio del programma: crea le finestre e la prima partita
public class Main {

	private static final String MAP_FOLDER = "Game/files_zones";

	public static void main(String[] args) {
		TitleScreen menu = new TitleScreen();
		MainScreen screen = new MainScreen();
		newGame(menu, screen).start();
	}

	// Crea model e Controller nuovi, riusando le finestre. Il Controller richiama questo metodo
	// quando si torna al menu, così ogni nuova partita parte da zero
	private static Controller newGame(TitleScreen menu, MainScreen screen) {
		Game game;
		try {
			game = GameBuilder.build(MAP_FOLDER);
		} catch (IOException e) {
			throw new IllegalStateException("Errore caricamento mappa", e);
		}
		return new Controller(menu, screen, game, () -> newGame(menu, screen));
	}
}
