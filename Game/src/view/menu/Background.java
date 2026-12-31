
package view.menu;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

// Sfondo animato del menu: 5 livelli che scorrono a velocità diverse (effetto parallasse)
public class Background extends JPanel {

	// Array di immagini caricate in memoria
	private BufferedImage[] layers = new BufferedImage[5];

	// Array che indica la velocità dei 5 livelli, preimpostata dal creatore dello sfondo
	private final double[] speeds = {
		0.1, 0.25, 0.5, 1.0, 1.6
	};

	// Array che memorizza lo spostamento verso sinistra di ogni layer/immagine
	private double[] offsets = new double[5];

	private final Timer timer;

	// Istante dell'ultimo aggiornamento salvato in nanosecondi
	private long lastTime = System.nanoTime();

	public Background() {

		// non fa vedere ciò che c'è dietro
		this.setOpaque(true);

		// Mette tutti i livelli (immagini) in un array
		String[] files = {
			"Game/images/day/Layer1.png",
			"Game/images/day/Layer2.png",
			"Game/images/day/Layer3.png",
			"Game/images/day/Layer4.png",
			"Game/images/day/Layer5.png"
		};

		/*Ciclo che carica tutte le immagini e per ogni immagine: ImageIO trasforma l'immagine in una
		BufferedImage*/

		for (int i = 0; i < files.length; i++) {
			try {
				this.layers[i] = ImageIO.read( // Converte l'immagine trovata a tale percorso come una BufferedImage
						new File(files[i])); // Percorso del file dell'immagine
			} catch (IOException e) { // Gestisce eventuali errori nel rintracciamento dei file
				System.err.println("Errore caricamento: " + files[i]);
			}
		}

		/* Animazione: crea un timer, ogni 16 millisecondi aggiorna la posizione dei livelli
		e ridisegna il pannello*/
		this.timer = new Timer(16, e -> {
			this.updateBackground();
			this.repaint();
		});

		// Parte il timer
		this.timer.start();
	}

	private void updateBackground() {

		// legge il tempo attuale
		long now = System.nanoTime();

		// differenza tra il tempo attuale e quello precedente e la converte in secondi
		double deltaTime = (now - this.lastTime) / 1_000_000_000.0;

		// salva il tempo attuale per il prossimo aggiornamento
		this.lastTime = now;

		// Limita eventuali salti dopo blocchi della finestra impostando a 0,05 il salto di tempo massimo
		deltaTime = Math.min(deltaTime, 0.05);

		// Rapporto altezza tra schermo e layer
		double scale = getHeight() / 360.0;

		// Velocità base : molto lenta
		double baseSpeed = 12.0;

		for (int i = 0; i < this.layers.length; i++) {

			// controllo in caso di errore nel caricamento e in caso passa al giro successivo
			if (this.layers[i] == null)
				continue;

			// Ingrandisce i layer in modo da adattarsi allo schermo
			double layerWidth = this.layers[i].getWidth() * scale;

			// Spostamento effettivo di ogni livello
			this.offsets[i] += baseSpeed * this.speeds[i]
					* scale * deltaTime;

					if (layerWidth > 0) {
				// Quando lo spostamento supera la larghezza del livello, riparte da zero
				this.offsets[i] %= layerWidth;
			}
		}
	}

	@Override
	protected void paintComponent(Graphics g) {

		super.paintComponent(g);

		Graphics2D g2 = (Graphics2D) g.create();

		double scale = this.getHeight() / 360.0;

		// Disegna i livelli dal più lontano al più vicino
		for (int i = 0; i < this.layers.length; i++) {

			BufferedImage layer = this.layers[i];

			if (layer == null)
				continue;

			int layerWidth = (int) Math.round(layer.getWidth() * scale);
			int layerHeight = this.getHeight();

			if (layerWidth <= 0)
				continue;

			int offset = (int) this.offsets[i];
			// Ripetizione orizzontale continua
			int startX = -(offset % layerWidth);

			for (int x = startX;  x < this.getWidth(); x += layerWidth)
			// disegna un livello sullo schermo
				g2.drawImage(layer, x, 0, layerWidth, layerHeight, null);
		}
		g2.dispose();
	}
}

