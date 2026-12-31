package view.game;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.Optional;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// GESTIONE PULSANTI E BANNER
public class Hud extends JPanel {

	private JButton menuButton;
	private JLabel currentDay;
	private JButton nextDayButton;
	private JButton troopsButton;
	private JLabel gainBanner;
	private JLabel waveBanner;

	private static final Color GOLD = new Color(252, 210, 127);
	private static final Font UI_FONT = new Font("Serif", Font.BOLD, 16);

	private final ImageIcon menuIcon = new ImageIcon("Game/icons/menu_banner.png");
	private final ImageIcon dayIcon = new ImageIcon("Game/icons/currentday_banner.png");
	private final ImageIcon nextDayIcon = new ImageIcon("Game/icons/nextday_banner.png");
	private final ImageIcon troopsIcon = new ImageIcon("Game/icons/troops_banner.png");
	private final ImageIcon sideIcon = new ImageIcon("Game/icons/dailygain_banner.png");
	private final ImageIcon waveIcon = new ImageIcon("Game/icons/nextwave_banner.png");

	public Hud() {
		this.setLayout(new BorderLayout());
		this.setOpaque(false); // Per far vedere la mappa dietro
		this.menuButton = new JButton("Menu");
		this.nextDayButton = new JButton();
		this.troopsButton = new JButton();
		this.currentDay = new JLabel("<html><center>Day<br>0</center></html>", this.dayIcon, SwingConstants.CENTER);
		this.gainBanner = new JLabel("<html><center>Daily<br>Gain:</center></html>", this.waveIcon, SwingConstants.CENTER);
		this.waveBanner = new JLabel("<html><center>Next<br>Wave:</center></html>", this.waveIcon, SwingConstants.CENTER);

		this.configureButton(this.menuButton);
		this.configureButton(this.nextDayButton);
		this.configureButton(this.troopsButton);
		this.configureText(this.menuButton);
		this.configureText(this.currentDay);
		this.configureText(this.troopsButton);
		this.configureText(this.gainBanner);
		this.configureText(this.waveBanner);

		// riga in alto: il Menu nell'angolo a sinistra
		JPanel north = new JPanel(new BorderLayout());
		JPanel south = new JPanel(new BorderLayout());
		JPanel west = new JPanel(new GridBagLayout());
		JPanel east = new JPanel(new GridBagLayout());

		north.setOpaque(false);
		south.setOpaque(false);
		west.setOpaque(false);
		east.setOpaque(false);

		north.add(this.menuButton, BorderLayout.WEST);
		north.add(this.currentDay, BorderLayout.EAST);
		south.add(this.nextDayButton, BorderLayout.EAST);
		south.add(this.troopsButton, BorderLayout.WEST);
		west.add(this.gainBanner);
		east.add(this.waveBanner);

		this.add(north, BorderLayout.NORTH);
		this.add(south, BorderLayout.SOUTH);
		this.add(west, BorderLayout.WEST);
		this.add(east, BorderLayout.EAST);
	}

	// ===== LISTENER =====

	public void addMenuListener(ActionListener l) {
		this.menuButton.addActionListener(l);
	}

	public void addNextDayListener(ActionListener l) {
		this.nextDayButton.addActionListener(l);
	}

	public void addTroopsListener(ActionListener l) {
		this.troopsButton.addActionListener(l);
	}

	// ===== AGGIORNAMENTO DATI =====

	// Mostra il giorno corrente
	public void setDay(int day) {
		this.currentDay.setText("<html><center>Day<br>" + day + "</center></html>");
	}

	// Mostra i dettagli della prossima ondata
	public void setNextWave(Optional<Integer> day, int power, Map<String, Integer> troops) {
		StringBuilder sb = new StringBuilder("<html><center>Next<br>Wave:<br><br>Day<br>")
				.append(day.map(String::valueOf).orElse("-"))
				.append("<br><br>Power:<br>").append(power)
				.append("<br>");
		troops.forEach((name, amount) -> {
			if (amount > 0) {
				sb.append("<br>").append(name).append("<br>x").append(amount);
			}
		});
		this.waveBanner.setText(sb.append("</center></html>").toString());
	}

	// Mostra il guadagno giornaliero di ogni risorsa
	public void setDailyGain(Map<String, Integer> gains) {
		StringBuilder sb = new StringBuilder("<html><center>Daily<br>Gain:<br><br>");
		gains.forEach((name, amount) ->
				sb.append("<br>").append(name).append(":<br>x").append(amount).append("<br>"));
		this.gainBanner.setText(sb.append("</center></html>").toString());
	}

	// ===== POSIZIONAMENTO COMPONENTI =====

	public void placeAll(Rectangle map) {
		this.placeMenu(map);
		this.placeDay(map);
		this.placeNextDay(map);
		this.placeTroops(map);
		this.placeDailyGain(map);
		this.placeNextWave(map);
	}

	private void placeMenu(Rectangle map) {
		this.resizeComponent(this.menuButton, this.menuIcon, this.leftStrip(map), false);
	}

	private void placeDay(Rectangle map) {
		this.resizeComponent(this.currentDay, this.dayIcon, this.rightStrip(map), false);
	}

	private void placeNextDay(Rectangle map) {
		this.resizeComponent(this.nextDayButton, this.nextDayIcon, this.rightStrip(map), true);
	}

	private void placeTroops(Rectangle map) {
		this.resizeComponent(this.troopsButton, this.troopsIcon, this.leftStrip(map), true);
	}

	private void placeDailyGain(Rectangle map) {
		this.resizeComponent(this.gainBanner, this.sideIcon, this.leftStrip(map), false);
	}

	private void placeNextWave(Rectangle map) {
		this.resizeComponent(this.waveBanner, this.waveIcon, this.rightStrip(map), false);
	}

	// Scala l'icona alla larghezza della striscia libera accanto alla mappa
	private void resizeComponent(JComponent component, ImageIcon originalIcon, int width, boolean square) {
		if (width <= 0) {
			return;
		}
		int height;
		if (square) {
			height = width;
		} else {
			height = width * originalIcon.getIconHeight()/ originalIcon.getIconWidth();
		}
		if (component.getPreferredSize().width == width &&
				component.getPreferredSize().height == height) {
			return;
		}
		Image resized = originalIcon.getImage()
				.getScaledInstance(width, height, Image.SCALE_SMOOTH);

		if (component instanceof JButton button) {
			button.setIcon(new ImageIcon(resized));
		} else if (component instanceof JLabel label) {
			label.setIcon(new ImageIcon(resized));
		}
		component.setPreferredSize(new Dimension(width, height));
		component.revalidate();
	}

	// Restituisce la larghezza dello spazio libero a sinistra della mappa
	private int leftStrip(Rectangle map) {
		return map.x - this.getInsets().left;
	}

	// Restituisce la larghezza dello spazio libero a destra della mappa
	private int rightStrip(Rectangle map) {
		return this.getWidth() - (map.x + map.width);
	}

	// ===== CONFIGURAZIONI =====

	// Configura lo stile dei pulsanti
	private void configureButton(JButton button) {
		button.setContentAreaFilled(false);
		button.setBorderPainted(false);
		button.setFocusPainted(false);
	}

	// Configura il testo dei pulsanti o label
	private void configureText(JComponent component) {
		component.setForeground(GOLD);
		component.setFont(UI_FONT);

		if (component instanceof JLabel label) {
			label.setHorizontalTextPosition(SwingConstants.CENTER);
			label.setVerticalTextPosition(SwingConstants.CENTER);
		}
		else if (component instanceof JButton button) {
			button.setHorizontalTextPosition(SwingConstants.CENTER);
			button.setVerticalTextPosition(SwingConstants.CENTER);
		}
	}
}
