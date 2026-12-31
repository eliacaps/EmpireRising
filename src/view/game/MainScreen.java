package view.game;

import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.*;
import java.util.function.BiConsumer;

import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;

import model.common.Resource;
import model.map.ZoneState;
import view.observer.Observer;

// FINESTRA PRINCIPALE
public class MainScreen {

	private JFrame frame;
	private JLayeredPane layers; // contenitore che permette di sovrapporre elementi
	private MapPanel mapPanel; // mappa come sfondo
	private Hud hud; // pannello bottoni
	private final ResourceBar resourceBar;

	private Observer observer;

	public MainScreen() {
		this.frame = new JFrame("Game Screen");
		this.layers = new JLayeredPane();
		this.mapPanel = new MapPanel();
		this.hud = new Hud();
		this.resourceBar = new ResourceBar();

		// Aggiungo a layer i componenti nei rispettivi livelli
		this.layers.add(this.mapPanel, JLayeredPane.DEFAULT_LAYER); // lv 0
		this.layers.add(this.hud, JLayeredPane.PALETTE_LAYER); // lv 1
		this.layers.add(this.resourceBar, JLayeredPane.MODAL_LAYER); // lv 2

		// Ogni volta che layers cambia dimensione vengono aggiornate le dimensioni dei componenti
		this.layers.addComponentListener(new ComponentAdapter() {
			@Override
			// Scatta ogni volta che il pannello cambia dimensione
			public void componentResized(ComponentEvent e) {
				mapPanel.setBounds(0, 0, layers.getWidth(), layers.getHeight()); // La mappa occupa tutto lo spazio del layers
				hud.setBounds(0, 0, layers.getWidth(), layers.getHeight()); // L'Hud occupa tutto lo spazio del layers
				hud.placeAll(mapPanel.getMapBounds()); // Viene restituito il rettangolo che la mappa occupa realmente e grazie a questo l'Hud piazza i suoi componenti
				resourceBar.reposition();
			}
		});

		// Colleghiamo il Controller all'Hud
		this.hud.addMenuListener(e -> {
			if (this.confirmDialog("Tornare al menu?", "Menu")) {
				this.observer.backToMenu();
			}
		});
		this.hud.addNextDayListener(e -> this.observer.nextDay());
		this.hud.addTroopsListener(e -> this.observer.openTroops());

		// Configurazione di frame
		this.frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		this.frame.setContentPane(this.layers);
		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	}

	// ===== CICLO DI VITA =====
	public void start() {
		this.frame.setVisible(true);
	}

	public void close() {
		this.frame.dispose();
	}

	public void setObserver(Observer observer) {
		this.observer = observer;
	}

	// Registrazione degli ascoltatori degli eventi dell'utente sulla mappa
	public void setTileListener(BiConsumer<Integer, Integer> l) {
		this.mapPanel.setTileListener(l);
	}

	// ===== AGGIORNAMENTO DELLA VIEW =====

	public void setBuildings(List<BuildingData> buildings) {
		this.mapPanel.setBuildings(buildings);
	}

	public void setMap(List<int[][]> layers, ZoneState[][] states) {
		this.mapPanel.setMap(layers, states);
	}

	public void setDay(int day) {
		this.hud.setDay(day);
	}

	public void setNextWave(Optional<Integer> day, int power, Map<String, Integer> troops) {
		this.hud.setNextWave(day, power, troops);
	}

	public void setDailyGain(Map<String, Integer> gains) {
		this.hud.setDailyGain(gains);
	}

	public void setResources(Map<Resource, Integer> resources, int capacity) {
		this.resourceBar.updateResources(resources, capacity);
	}

	public void setPlots(List<int[]> plots) {
		this.mapPanel.setPlots(plots);
	}

	// ===== DIALOGHI DI SCELTA =====

	// Chiede quale edificio costruire
	public Optional<String> chooseBuilding(List<String> names) {
		return GameDialog.choose(this.frame, "Cosa vuoi costruire?", "Costruzione", names);
	}

	// Chiede cosa fare con un edificio tra le azioni date
	public Optional<String> chooseBuildingAction(String text, List<String> actions) {
		return GameDialog.choose(this.frame, text, "Edificio", actions);
	}

	// Mostra il riassunto delle truppe e chiede quale azione fare tra quelle date
	public Optional<String> chooseTroopAction(String summary, List<String> actions) {
		return GameDialog.choose(this.frame, summary, "Truppe", actions);
	}

	// Chiede quale tipo di truppa
	public Optional<String> chooseTroopType(List<String> names) {
		return GameDialog.choose(this.frame, "Quale truppa?", "Truppe", names);
	}

	// Chiede la quantità di truppe da addestrare, vuoto se annulla o input non valido
	public Optional<Integer> askTroopAmount(String text) {
		return GameDialog.askAmount(this.frame, text);
	}

	// ===== MESSAGGI E RISULTATI =====

	// Finestra di benvenuto con le istruzioni, mostrata all'inizio della partita
	public void showWelcome() {
		String message = """
				Benvenuto! Difendi il tuo villaggio fino al giorno 100.

				COME SI GIOCA
				- Clicca su un plot libero di una zona sbloccata per costruire.
				  Parti dal Town Hall: senza non puoi costruire altro.
				- Clicca su un tuo edificio per potenziarlo.
				  Nessun edificio supera il livello del Town Hall.
				- Gli estrattori (Farm, Lumbermill, Quarry, Mine) producono
				  risorse ogni giorno. Passa il mouse sulla freccia in alto
				  per vedere le tue risorse.
				- Dal pulsante Truppe addestri soldati e arcieri (serve una
				  Barracks, costano FOOD) e li potenzi (serve l'Academy).
				  L'Army Camp aumenta lo spazio per le truppe.
				- Clicca su una zona in preview, quella con le spade, per
				  attaccarla e sbloccarla.
				- Con la freccia in basso a destra passi al giorno successivo: le risorse
				  aumentano e arrivano le ondate nemiche.

				COME SI VINCE
				Sopravvivi fino al giorno 100 e respingi l'ultima ondata.
				Se l'ultima ondata ti sconfigge, perdi la partita.

				Buona fortuna!
				""";
		JOptionPane.showMessageDialog(this.frame, message, "Benvenuto", JOptionPane.INFORMATION_MESSAGE);
	}

	// Mostra l'esito della battaglia
	public void showBattleResult(boolean won, String details) {
		String message = (won ? "Vittoria!" : "Sconfitta...") + "\n\n" + details;
		JOptionPane.showMessageDialog(this.frame, message, "Battaglia", JOptionPane.INFORMATION_MESSAGE);
	}

	// Mostra l'esito di un'ondata nemica
	public void showDefenseResult(boolean defended, String details) {
		String message = (defended ? "Hai respinto l'attacco!" : "Il villaggio è stato attaccato!") + "\n\n" + details;
		JOptionPane.showMessageDialog(this.frame, message, "Attacco nemico", JOptionPane.WARNING_MESSAGE);
	}

	// Mostra l'esito finale della partita
	public void showGameOver(boolean won) {
		String message = won
				? "Hai difeso il villaggio fino al giorno 100: hai vinto!"
				: "L'ultima ondata ha distrutto le tue difese: hai perso.";
		JOptionPane.showMessageDialog(this.frame, message, "Fine partita", JOptionPane.INFORMATION_MESSAGE);
	}

	// Mostra un messaggio di avviso
	public void showMessage(String message) {
		JOptionPane.showMessageDialog(this.frame, message, "Attenzione", JOptionPane.WARNING_MESSAGE);
	}

	// ===== CONFERME =====

	// Dialogo per rimuovere l'edificio
	public boolean confirmRemove(String text) {
		return this.confirmDialog(text, "Rimozione");
	}

	// Dialogo per attaccare la zona
	public boolean confirmAttack(String text) {
		return this.confirmDialog(text, "Attacco");
	}

	private boolean confirmDialog(String question, String name) {
		return JOptionPane.showConfirmDialog(this.frame, question, name, JOptionPane.YES_NO_OPTION)
				== JOptionPane.YES_OPTION;
	}
}
