package view.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.BiConsumer;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import model.map.Zone;
import model.map.ZoneState;

// MAPPA
public class MapPanel extends JPanel {

	private static final String ZONE_FOLDER = "Game/files_zones/"; // file zone
	private static final String BUILDINGS_FOLDER = "Game/images/buildings/"; // file edifici

	private final BufferedImage background; // sfondo
	private final BufferedImage swords; // overlay Preview Zone
	private final List<TileSet> tilesets = new ArrayList<>(); // lista tileset
	private List<BuildingData> buildings = new ArrayList<>(); // lista edifici
	private final Map<String, BufferedImage> buildingsSprites = new HashMap<>(); // Associa a ogni edificio il suo sprite

	private List<int[]> plots = new ArrayList<>(); // Lista di plot: int[col, row, larghezza, altezza]
	private List<int[][]> layers = new ArrayList<>(); // Lista livelli mappa: int[righe][colonne]
	private int[][] gids; // primo livello mappa: serve per le dimensioni della mappa e per i click
	private ZoneState[][] states; // griglia stati
	private int tile; // lato in pixel di un tile
	private int offX; // spazio vuoto ai lati della mappa
	private int offY; // spazio vuoto sopra e sotto la mappa
	private BiConsumer<Integer, Integer> tileListener; // ascoltatore che riceve la posizione del tile cliccato

	private int zoneW; // larghezza di una zona in pixel
	private int zoneH; // altezza di una zona in pixel
	private int hoverCol = -1; // tile sotto il mouse, -1 se nessun tile selezionato
	private int hoverRow = -1;

	// Aggiungiamo alla lista i tileset
	public MapPanel() {
		this.addTileset("farm.png", 1);
		this.addTileset("town.png", 133);
		this.addTileset("dungeon.png", 265);
		this.addTileset("lake.png", 397);

		this.addMouseListener(new MouseAdapter() {
			@Override
			// Converte un click del mouse in coordinate di tile e le passa al controller.
			public void mousePressed(MouseEvent e) {
				// solo tasto sinistro
				if (!SwingUtilities.isLeftMouseButton(e) || tile <= 0 || gids == null) {
					return;
				}
				int col = (e.getX() - offX) / tile;
				int row = (e.getY() - offY) / tile;
				// il click non deve essere esterno alla mappa
				if (e.getX() < offX || e.getY() < offY || col >= gids[0].length || row >= gids.length) {
					return;
				}
				// se un controller è registrato lo avvisa
				if (tileListener != null) {
					tileListener.accept(col, row);
				}
			}
		});
		this.background = this.load("Game/images/sfondo.jpg");
		this.swords = this.load("Game/icons/swords.png");

		MouseAdapter hover = new MouseAdapter() {
			@Override
			// Mouse che si muove sopra la mappa
			public void mouseMoved(MouseEvent e) {
				updateHover(e.getX(), e.getY());
			}
			@Override
			// Mouse che esce dalla mappa
			public void mouseExited(MouseEvent e) {
				updateHover(-1, -1);
			}
		};
		this.addMouseListener(hover);
		this.addMouseMotionListener(hover);
	}

	// ===== AGGIORNAMENTO DATI =====

	// Aggiorna la mappa
	public void setMap(List<int[][]> layers, ZoneState[][] states) {
		this.layers = layers;
		this.gids = layers.get(0);
		this.states = states;
		this.repaint();
	}

	// Registra l'ascoltatore dei click sui tile
	public void setTileListener(BiConsumer<Integer, Integer> l) {
		this.tileListener = l;
	}

	// Riceve la lista aggiornata degli edifici, si assicura che ogni immagine sia caricata e ridisegna il pannello
	public void setBuildings(List<BuildingData> buildings) {
		this.buildings = buildings;
		for (BuildingData s : buildings) {
			this.addBuildingSprite(s.name());
		}
		this.repaint();
	}

	// Salva la lista dei plot ricevuta dal Presenter
	public void setPlots(List<int[]> plots) {
		this.plots = plots;
	}

	// ===== GEOMETRIA =====

	// Restituisce i confini della mappa
	public Rectangle getMapBounds() {
		if (this.gids == null) {
			return new Rectangle();
		}
		int rows = this.gids.length;
		int cols = this.gids[0].length;
		int tile = Math.min(this.getWidth() / cols, this.getHeight() / rows);
		int offX = (this.getWidth() - cols * tile) / 2;
		int offY = (this.getHeight() - rows * tile) / 2;
		return new Rectangle(offX, offY, cols * tile, rows * tile);
	}

	// Calcola lato del tile, margini e dimensione delle zone; restituisce false se il pannello è troppo piccolo
	private boolean computeGeometry() {
		Rectangle bounds = this.getMapBounds();
		this.tile = bounds.width / this.gids[0].length;
		if (this.tile <= 0) {
			return false;
		}
		this.offX = bounds.x; // spazio vuoto ai lati: la mappa è centrata
		this.offY = bounds.y; // spazio vuoto sopra e sotto
		this.zoneW = Zone.WIDTH * this.tile;
		this.zoneH = Zone.HEIGHT * this.tile;
		return true;
	}

	// ===== DISEGNO =====

	// paintComponent elenca solo l'ordine di disegno
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		// sfondo su tutto il pannello
		g.drawImage(this.background, 0, 0, this.getWidth(), this.getHeight(), null);

		// la mappa deve essere stata impostata prima di disegnare
		if (this.gids == null || this.states == null) {
			throw new IllegalStateException("Map not set");
		}
		// se il pannello è troppo piccolo (come all'avvio) non c'è nulla da disegnare
		if (!this.computeGeometry()) {
			return;
		}

		// ordine di disegno: ciò che viene dopo copre ciò che viene prima
		this.drawTiles(g);
		this.drawBuildings(g);
		this.drawHiddenZones(g);
		this.drawSwords(g);
		this.drawZoneBorders(g);
		this.drawHover(g);
		this.drawLevelBadges(g);
	}

	// Disegna i livelli di tile uno sopra l'altro, dal primo all'ultimo
	private void drawTiles(Graphics g) {
		int rows = this.gids.length;
		int cols = this.gids[0].length;
		for (int[][] layer : this.layers) {
			for (int y = 0; y < rows; y++) {
				for (int x = 0; x < cols; x++) {
					int gid = layer[y][x] & 0x1FFFFFFF; // toglie i flag di flip di Tiled
					if (gid == 0) { // 0 = nessun tile in questa cella
						continue;
					}
					TileSet ts = this.findTileset(gid);
					if (ts == null) {
						continue;
					}
					// posizione del tile dentro l'immagine del tileset
					int idx = gid - ts.getFirstGid();
					int sx = (idx % ts.getCols()) * TileSet.TILE_SIZE;
					int sy = (idx / ts.getCols()) * TileSet.TILE_SIZE;
					// posizione sullo schermo
					int dx = this.offX + x * this.tile;
					int dy = this.offY + y * this.tile;
					g.drawImage(ts.getImage(), dx, dy, dx + this.tile, dy + this.tile,
							sx, sy, sx + TileSet.TILE_SIZE, sy + TileSet.TILE_SIZE, null);
				}
			}
		}
	}

	// Disegna gli edifici; se manca l'immagine compare un rettangolo grigio
	private void drawBuildings(Graphics g) {
		for (BuildingData s : this.buildings) {
			int dx = this.offX + s.col() * this.tile;
			int dy = this.offY + s.row() * this.tile;
			int side = s.size() * this.tile;
			BufferedImage img = this.buildingsSprites.get(s.name());
			if (img != null) {
				g.drawImage(img, dx, dy, side, side, null);
			} else {
				g.setColor(Color.GRAY);
				g.fillRect(dx, dy, side, side);
			}
		}
	}

	// Scurisce le zone nascoste e quelle in preview
	private void drawHiddenZones(Graphics g) {
		g.setColor(new Color(0, 0, 0, 150));
		for (int zy = 0; zy < this.states.length; zy++) {
			for (int zx = 0; zx < this.states[0].length; zx++) {
				ZoneState state = this.states[zy][zx];
				if (state == ZoneState.HIDDEN || state == ZoneState.PREVIEW) {
					g.fillRect(this.offX + zx * this.zoneW, this.offY + zy * this.zoneH,
							this.zoneW, this.zoneH);
				}
			}
		}
	}

	// Disegna le spade al centro della zona in preview
	private void drawSwords(Graphics g) {
		int size = this.zoneH / 2 * 5 / 3;
		for (int zy = 0; zy < this.states.length; zy++) {
			for (int zx = 0; zx < this.states[0].length; zx++) {
				if (this.states[zy][zx] == ZoneState.PREVIEW) {
					int x = this.offX + zx * this.zoneW + (this.zoneW - size) / 2;
					int y = this.offY + zy * this.zoneH + (this.zoneH - size) / 2;
					g.drawImage(this.swords, x, y, size, size, null);
				}
			}
		}
	}

	// Disegna i bordi tratteggiati: rosso per la zona in preview, nero attorno all'area sbloccata
	private void drawZoneBorders(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {10, 6}, 0));
		this.drawPreviewBorder(g2);
		this.drawUnlockedBorder(g2);
		g2.dispose();
	}

	// PREVIEW: rettangolo rosso tratteggiato attorno alla zona
	private void drawPreviewBorder(Graphics2D g2) {
		g2.setColor(Color.RED);
		for (int zy = 0; zy < this.states.length; zy++) {
			for (int zx = 0; zx < this.states[0].length; zx++) {
				if (this.states[zy][zx] == ZoneState.PREVIEW) {
					g2.drawRect(this.offX + zx * this.zoneW, this.offY + zy * this.zoneH,
							this.zoneW, this.zoneH);
				}
			}
		}
	}

	// UNLOCKED: bordo nero solo sul perimetro esterno
	private void drawUnlockedBorder(Graphics2D g2) {
		int zRows = this.states.length;
		int zCols = this.states[0].length;
		g2.setColor(Color.BLACK);
		for (int zy = 0; zy < zRows; zy++) {
			for (int zx = 0; zx < zCols; zx++) {
				if (this.states[zy][zx] != ZoneState.UNLOCKED) {
					continue;
				}
				int x = this.offX + zx * this.zoneW;
				int y = this.offY + zy * this.zoneH;
				// un lato si disegna solo se la zona adiacente non è sbloccata (o è il bordo della mappa)
				if (zy == 0 || this.states[zy - 1][zx] != ZoneState.UNLOCKED) {
					g2.drawLine(x, y, x + this.zoneW, y); // lato alto
				}
				if (zy == zRows - 1 || this.states[zy + 1][zx] != ZoneState.UNLOCKED) {
					g2.drawLine(x, y + this.zoneH, x + this.zoneW, y + this.zoneH); // lato basso
				}
				if (zx == 0 || this.states[zy][zx - 1] != ZoneState.UNLOCKED) {
					g2.drawLine(x, y, x, y + this.zoneH); // lato sinistro
				}
				if (zx == zCols - 1 || this.states[zy][zx + 1] != ZoneState.UNLOCKED) {
					g2.drawLine(x + this.zoneW, y, x + this.zoneW, y + this.zoneH); // lato destro
				}
			}
		}
	}

	// Evidenzia il plot libero sotto il mouse
	private void drawHover(Graphics g) {
		int[] plot = this.plotAt(this.hoverCol, this.hoverRow);
		if (plot == null) {
			return;
		}
		int hx = this.offX + plot[0] * this.tile;
		int hy = this.offY + plot[1] * this.tile;
		g.setColor(new Color(255, 255, 255, 90));
		g.fillRect(hx, hy, plot[2] * this.tile, plot[3] * this.tile);
		g.setColor(Color.WHITE);
		g.drawRect(hx, hy, plot[2] * this.tile, plot[3] * this.tile);
	}

	// Disegna su ogni edificio il quadratino con il livello, nell'angolo in alto a destra
	private void drawLevelBadges(Graphics g) {
		g.setFont(new Font("SansSerif", Font.BOLD, this.tile / 3));
		FontMetrics fm = g.getFontMetrics();
		int badge = this.tile / 2;
		for (BuildingData s : this.buildings) {
			int bx = this.offX + (s.col() + s.size()) * this.tile - badge;
			int by = this.offY + s.row() * this.tile;
			g.setColor(levelColor(s.level()));
			g.fillRect(bx, by, badge, badge);
			g.setColor(Color.WHITE);
			String text = String.valueOf(s.level());
			g.drawString(text, bx + (badge - fm.stringWidth(text)) / 2,
					by + (badge + fm.getAscent()) / 2 - 1);
		}
	}

	// ===== HOVER E PLOT =====

	// Traduce la posizione del mouse in pixel nel tile sotto il cursore e ridisegna solo se è cambiato
	private void updateHover(int px, int py) {
		int col = -1;
		int row = -1;
		if (this.tile > 0 && this.gids != null && px >= this.offX && py >= this.offY) {
			int c = (px - this.offX) / this.tile;
			int r = (py - this.offY) / this.tile;
			if (c < this.gids[0].length && r < this.gids.length) {
				col = c;
				row = r;
			}
		}
		if (col != this.hoverCol || row != this.hoverRow) {
			this.hoverCol = col;
			this.hoverRow = row;
			this.repaint();
		}
	}

	// Restituisce il plot sotto il tile dato, null se non c'è o non è in una zona sbloccata
	private int[] plotAt(int col, int row) {
		if (col < 0 || this.states[row / Zone.HEIGHT][col / Zone.WIDTH] != ZoneState.UNLOCKED) {
			return null;
		}
		for (int[] p : this.plots) {
			if (col >= p[0] && col < p[0] + p[2] && row >= p[1] && row < p[1] + p[3]) {
				return p;
			}
		}
		return null;
	}

	// ===== CARICAMENTO RISORSE =====

	// Sceglie il tileset con il firstGid più alto <= gid, null se non ce n'è nessuno
	private TileSet findTileset(int gid) {
		TileSet found = null;
		for (TileSet t : this.tilesets) {
			if (t.getFirstGid() <= gid) {
				found = t;
			}
		}
		return found;
	}

	// Aggiunge un TileSet alla lista
	private void addTileset(String file, int firstGid) {
		BufferedImage img = this.load(ZONE_FOLDER + file);
		this.tilesets.add(new TileSet(img, firstGid));
	}

	// Carica l'immagine di un edificio; se manca, al suo posto compare un rettangolo grigio
	private void addBuildingSprite(String name) {
		if (this.buildingsSprites.containsKey(name)) {
			return;
		}
		try {
			this.buildingsSprites.put(name, this.load(BUILDINGS_FOLDER + name + ".png"));
		} catch (IllegalStateException e) {
			this.buildingsSprites.put(name, null);
		}
	}

	// Carica un'immagine; se il file manca lancia un'eccezione
	private BufferedImage load(String path) {
		try {
			return ImageIO.read(new File(path));
		} catch (IOException e) {
			throw new IllegalStateException("Errore caricamento: " + path, e);
		}
	}

	// Colore del quadratino in base al livello
	private static Color levelColor(int level) {
		return switch (level) {
			case 1 -> new Color(46, 160, 67);   // verde
			case 2 -> new Color(41, 98, 215);   // blu
			case 3 -> new Color(200, 40, 40);   // rosso
			case 4 -> new Color(240, 200, 30);  // giallo
			default -> new Color(240, 130, 20); // arancione (livello 5)
		};
	}
}
