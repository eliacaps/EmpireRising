package view.game;

import java.awt.Component;
import java.util.List;
import java.util.Optional;

import javax.swing.JOptionPane;

// DIALOGHI
public class GameDialog {

	// Mostra una tendina con le opzioni e restituisce quella scelta, vuoto se l'utente annulla
	// - parent: la finestra sopra cui compare (in MainScreen è this.frame)
	// - message: testo mostrato sopra la tendina
	// - title: titolo della finestra
	// - options: lista di stringhe tra cui scegliere
	public static Optional<String> choose(Component parent, String message, String title, List<String> options) {
		Object choice = JOptionPane.showInputDialog(parent, message, title,
				JOptionPane.PLAIN_MESSAGE, null, options.toArray(), options.get(0));
		return Optional.ofNullable((String) choice);
	}

	// Chiede un numero intero, vuoto se l'utente annulla o scrive qualcosa che non è un numero
	public static Optional<Integer> askAmount(Component parent, String message) {
		String text = JOptionPane.showInputDialog(parent, message, "Addestramento", JOptionPane.PLAIN_MESSAGE);
		if (text == null) {
			return Optional.empty();
		}
		try {
			return Optional.of(Integer.parseInt(text.trim()));
		} catch (NumberFormatException e) {
			return Optional.empty();
		}
	}
}
