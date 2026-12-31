package view.observer;

// Eventi che la view manda al controller: la view conosce solo questa interfaccia, non il Controller
public interface Observer {

	// ===== Menu =====
	// Pulsante per iniziare a giocare
	void startGame();
	// Pulsante per uscire dal gioco
	void quit();

	// ===== Partita =====
	// Torna al menu (la partita in corso viene persa)
	void backToMenu();
	// Passa al giorno successivo
	void nextDay();
	// Click su un tile della mappa, in coordinate globali
	void tileClicked(int col, int row);
	// Apre il menu delle truppe
	void openTroops();
}
