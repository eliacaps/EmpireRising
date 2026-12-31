package view.game;

import java.awt.Image;
import javax.swing.ImageIcon;
import model.common.Resource;

// Carica le icone delle risorse
public class ResourceIcons {

	// Icona della risorsa scalata a size x size, oppure null se il file manca
	public static ImageIcon load(Resource r, int size) {
		ImageIcon icon = new ImageIcon("Game/icons/" + r.name() + ".png");
		if (icon.getIconWidth() <= 0) {
			return null;
		}
		return new ImageIcon(icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
	}
}
