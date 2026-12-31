package view.menu;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

// Pannello semitrasparente con i bordi arrotondati che contiene i pulsanti del menu
public class ButtonPanel extends JPanel {

	public ButtonPanel() {
		// Rende il pannello NON opaco, ovvero fa vedere ciò che c'è dietro
		this.setOpaque(false);
	}

	@Override
	protected void paintComponent(Graphics g) {
		// Esegue il disegno standard di JPanel
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		/* Attiva l'antialiasing per rendere i bordi delle figure più lisci,
		evitando l'effetto seghettato dei pixel. */
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Imposta il colore che verrà usato per lo sfondo
		g2.setColor(new Color(0, 0, 0, 180));
		// Disegna un rettangolo pieno con i bordi arrotondati
		g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
		// Reimposta il colore per il bordo
		g2.setColor(new Color(184, 150, 70, 255));
		// Spessore bordo
		g2.setStroke(new BasicStroke(2));
		// Disegna il bordo
		g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 30, 30);
		g2.dispose();

	}
}
