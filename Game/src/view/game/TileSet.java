package view.game;

import java.awt.image.BufferedImage;

// Un tileset di Tiled: l'immagine con i tile e il numero (gid) del suo primo tile
public class TileSet {

	public static final int TILE_SIZE = 16; // un tile è 16px

	private final BufferedImage image; // immagine caricata
	private final int tileID; // id del suo primo tile nella mappa
	private final int cols; // quante colonne di tile possiede

	public TileSet(BufferedImage image, int tileID) {
		this.image = image;
		this.tileID = tileID;
		this.cols = image.getWidth() / TILE_SIZE;
	}

	public BufferedImage getImage() {
		return this.image;
	}

	public int getFirstGid() {
		return this.tileID;
	}

	public int getCols() {
		return this.cols;
	}
}
