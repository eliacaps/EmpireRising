package view.menu;

import java.awt.*;
import javax.swing.*;

import view.observer.Observer;

// Finestra del menu iniziale: titolo e pulsanti
public class TitleScreen {

	private JFrame frame;
	private JPanel panel;
	private JLabel gameTitle;
	private JButton playButton;
	private JButton exitButton;

	private Observer observer;

	public TitleScreen() {
		this.frame = new JFrame("Finestra di avvio");
		this.panel = new Background();
		this.playButton = new Button("Start");
		this.exitButton = new Button("Exit");

		this.playButton.addActionListener(e -> this.observer.startGame());
		this.exitButton.addActionListener(e -> {
			if (this.confirmDialog("Vuoi davvero uscire?", "Exit")) {
				this.observer.quit();
			}
		});

		this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		// massimizza lo spazio della finestra
		this.frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

		// Pannello di sfondo: titolo in alto (NORTH), box pulsanti al centro (CENTER)
		this.panel.setLayout(new BorderLayout());

		// Carico un'immagine e ne creo una copia ridimensionata
		ImageIcon titleIcon = new ImageIcon("Game/images/Titolo.png");
		Image scaledTitle = titleIcon.getImage().getScaledInstance(900, -1, Image.SCALE_SMOOTH);
		this.gameTitle = new JLabel(new ImageIcon(scaledTitle));

		// box è un pannello semi-trasparente con layout a tabella e bordo vuoto
		JPanel box = new ButtonPanel();
		box.setLayout(new GridBagLayout());
		box.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

		// Regole per il box pulsanti
		GridBagConstraints inner = new GridBagConstraints();
		// margini tra gli elementi del box
		inner.insets = new Insets(15, 0, 15, 0);
		// Colonna 0
		inner.gridx = 0;
		// Riga 0
		inner.gridy = 0;
		box.add(playButton, inner);
		// Riga 1
		inner.gridy = 1;
		box.add(exitButton, inner);

		// Zona del titolo, in alto: il 40 è il margine verticale dal bordo
		JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
		// trasparente, altrimenti copre lo sfondo
		titlePanel.setOpaque(false);
		titlePanel.add(gameTitle);

		// Zona dei pulsanti, al centro: GridBagLayout senza vincoli centra il box
		JPanel centerPanel = new JPanel(new GridBagLayout());
		centerPanel.setOpaque(false);
		// compensa lo spazio occupato dal titolo, così il box risulta più centrato
		centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, 0));
		centerPanel.add(box);

		this.panel.add(titlePanel, BorderLayout.NORTH);
		this.panel.add(centerPanel, BorderLayout.CENTER);

		this.frame.add(panel);

	}

	public void setObserver(Observer observer) {
		this.observer = observer;
	}

	public void start() {
		this.frame.setVisible(true);
	}

	public void close() {
		this.frame.dispose();
	}

	private boolean confirmDialog(String question, String name) {
		return JOptionPane.showConfirmDialog(frame,question,name,JOptionPane.YES_NO_OPTION)
				== JOptionPane.YES_OPTION;
	}

}
