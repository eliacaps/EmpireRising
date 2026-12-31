package view.menu;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// Pulsante del menu con stile personalizzato ed effetto al passaggio del mouse
public class Button extends JButton {

	private static final Color NORMAL_BG = new Color(140, 20, 20, 225); // Colore rosso di sfondo
	private static final Color HOVER_BG = new Color(180, 35, 35, 235);  // Colore rosso di sfondo per l'hover
	private static final Color GOLD = new Color(184, 150, 70);          // Colore per il testo

	public Button(String text) {
		super(text);
		// disattiva l'hover di default
		this.setContentAreaFilled(false);
		// Rende visibile ciò che c'è dietro
		this.setOpaque(false);
		// toglie il rettangolo tratteggiato del focus
		this.setFocusPainted(false);

		this.setFont(new Font("Old English Text MT", Font.BOLD, 32));
		this.setPreferredSize(new Dimension(300, 65));
		this.setForeground(GOLD);
		this.setBackground(NORMAL_BG);
		// spessore e colore del bordo
		this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

		// effetto al passaggio del mouse
		this.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				setBackground(HOVER_BG);
				setBorder(BorderFactory.createLineBorder(GOLD, 2));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				setBackground(NORMAL_BG);
				setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
			}
		});
	}

	@Override
	protected void paintComponent(Graphics g) {
		// Usa come colore quello dello sfondo del pulsante
		g.setColor(getBackground());
		// Disegna un rettangolo pieno che parte dall'angolo in alto a sinistra (0, 0) e copre tutto il pulsante
		g.fillRect(0, 0, getWidth(), getHeight());
		// Disegna il testo del pulsante sopra lo sfondo
		super.paintComponent(g);
	}
}
