package view.game;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.common.Resource;

// BARRA DELLE RISORSE A COMPARSA
public class ResourceBar extends JPanel {

	private static final Font BAR_FONT = new Font("SansSerif", Font.BOLD, 20);
	private static final int ARROW_SIZE = 18;

	private final Map<Resource, JLabel> labels = new EnumMap<>(Resource.class);
	private final JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
	private final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 100, 5));

	public ResourceBar() {
		this.setLayout(new BorderLayout());
		this.setOpaque(false);

		// freccia
		JLabel arrow = new JLabel("▼", SwingConstants.CENTER);
		arrow.setForeground(Color.WHITE);
		arrow.setFont(BAR_FONT);
		arrow.setPreferredSize(new Dimension(ARROW_SIZE, ARROW_SIZE));
		this.top.setOpaque(false);
		this.top.add(arrow);

		// riga delle risorse, nascosta finché non passi sopra
		this.row.setOpaque(false);
		for (Resource r : Resource.values()) {
			JLabel label = new JLabel();
			label.setForeground(Color.WHITE);
			label.setFont(BAR_FONT);
			label.setIconTextGap(12);

			// Icone delle risorse
			ImageIcon icon = ResourceIcons.load(r, 60);
			if (icon != null) {
				label.setIcon(icon);
			} else {
				label.setText(r.name());
			}
			this.labels.put(r, label);
			this.row.add(label);
		}
		this.row.setVisible(false);

		// Aggiunta pannelli a resourcebar
		this.add(this.top, BorderLayout.NORTH);
		this.add(this.row, BorderLayout.CENTER);

		// Eventi mouse
		this.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				setOpen(true);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				// se il mouse è ancora dentro (sopra una label) non chiudere
				if (!ResourceBar.this.contains(e.getPoint())) {
					setOpen(false);
				}
			}
		});
	}

	// Aggiorna le quantità mostrate
	public void updateResources(Map<Resource, Integer> resources, int capacity) {
		for (Map.Entry<Resource, Integer> e : resources.entrySet()) {
			this.labels.get(e.getKey()).setText(e.getValue() + "/" + capacity);
		}
		this.reposition();
	}

	// Ricalcola la dimensione e la posizione della barra
	public void reposition() {
		// controllo che la bar sia presente
		if (this.getParent() == null) {
			return;
		}
		Dimension d = this.getPreferredSize();
		// applica la dimensione e centra la barra in alto
		this.setBounds((this.getParent().getWidth() - d.width) / 2, 0, d.width, d.height);
		this.revalidate();
		this.repaint();
	}

	// Aperta: risorse al posto della freccia; Chiusa: solo la freccia
	private void setOpen(boolean open) {
		this.top.setVisible(!open);
		this.row.setVisible(open);
		this.reposition();
	}
}
