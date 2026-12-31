package model.map;

import java.io.File;
import java.io.IOException;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import model.battle.Army;
import model.battle.EnemyType;

// Costruisce la mappa leggendo le zone dai file .tmx di Tiled e dando a ogni zona la sua guarnigione
public class MapBuilder {

	private MapBuilder() { } // classe di utilità: non si istanzia

	private static final Position[] ORDER = {
		new Position(1, 1),   // Zona iniziale
		new Position(2, 1),
		new Position(1, 0),
		new Position(1, 2),
		new Position(0, 1),
		new Position(2, 0),
		new Position(2, 2),
		new Position(0, 0),
		new Position(0, 2),
		new Position(3, 1),
		new Position(3, 0),
		new Position(3, 2)
	};

	// Costruisce la mappa completa con le rispettive guarnigioni usando il percorso dei file
	public static GameMap build(String folder) throws IOException {
		GameMap map = new GameMapImpl();
		for (int i = 0; i < ORDER.length; i++) {
			// Costruisce il percorso del file: cartella + nome, dove il nome è “Zone_” + numero + “.tmx”
			ZoneImpl z = loadZone(new File(folder, "Zone_" + (i + 1) + ".tmx"));

			if (i > 0)
				addGarrison(z, i);

			map.addZone(ORDER[i], z);
		}
		map.initStates();
		return map;
	}

	// Riempie la guarnigione della zona, in base al suo ordine di sblocco
	private static void addGarrison(Zone z, int index) {
		final Army g = z.getGarrison();
		// tot = attacco totale della guarnigione
		switch (index) {
			case 1 -> g.add(EnemyType.GOBLIN, 5, 1); // tot: 5
			case 2 -> {
				g.add(EnemyType.GOBLIN, 8, 1);
				g.add(EnemyType.HERETIC, 1, 1); // tot:10
			}
			case 3 -> {
				g.add(EnemyType.GOBLIN, 10, 1);
				g.add(EnemyType.HERETIC, 5, 1); // tot:20
			}
			case 4 -> {
				g.add(EnemyType.HERETIC, 14, 1);
				g.add(EnemyType.HARPY, 4, 1); // tot: 40
			}
			case 5 -> {
				g.add(EnemyType.HARPY, 20, 1);
				g.add(EnemyType.ORC, 1, 1); // tot: 65
			}
			case 6 -> {
				g.add(EnemyType.ORC, 14, 1);
				g.add(EnemyType.STIRGE, 3, 1); // tot: 100
			}
			case 7 -> {
				g.add(EnemyType.GOBLIN, 	10, 1);
				g.add(EnemyType.STIRGE, 10, 1);
				g.add(EnemyType.TROLL, 2, 1); // tot: 150
			}
			case 8 -> {
				g.add(EnemyType.ORC, 3, 1);
				g.add(EnemyType.TROLL, 8, 1);
				g.add(EnemyType.GOLEM, 1, 1); // tot: 225
			}
			case 9 -> {
				g.add(EnemyType.GOLEM, 4, 1);
				g.add(EnemyType.WYVERN, 1, 1); // tot: 300
			}
			case 10 -> g.add(EnemyType.WYVERN, 4, 1); // tot: 400
			case 11 -> g.add(EnemyType.HYDRA, 1, 1); // tot: 500

			default -> throw new IllegalArgumentException(index + ": Nessuna guarnigione definita");
		}
	}

	// Legge tutti i livelli del file .tmx e li salva nella zona
	private static ZoneImpl loadZone(File f) throws IOException {
		Document doc;
		try {
			doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
		} catch (ParserConfigurationException | SAXException e) {
			// file illeggibile o non valido: lo segnaliamo come errore di lettura
			throw new IOException("File di zona non valido: " + f, e);
		}
		// un <layer> per ogni livello di Tiled, nell'ordine del file (il primo è il sotto)
		NodeList layers = doc.getElementsByTagName("layer");

		ZoneImpl z = new ZoneImpl();
		for (int l = 0; l < layers.getLength(); l++) {
			Element data = (Element) ((Element) layers.item(l)).getElementsByTagName("data").item(0);
			String[] ids = data.getTextContent().trim().split("\\s*,\\s*");
			for (int i = 0; i < ids.length; i++) {
				int gid = (int) Long.parseLong(ids[i]); // long: con i flip Tiled supera il limite di int
				Position p = new Position(i % Zone.WIDTH, i / Zone.WIDTH);
				if (l == 0) {
					z.setTile(p, toType(gid)); // i tipi (PLOT, OTHER) vengono solo dal primo livello
				}
				z.setGid(l, p, gid);
			}
		}
		return z;
	}
	// Converte il numero di un tile letto dal file .tmx nel TileType usato nel model
	private static TileType toType(int gid) {
		switch (gid) {
			case 145: case 146: case 147:
			case 157: case 158: case 159:
			case 169: case 170: case 171:
				return TileType.PLOT;
			default:
				return TileType.OTHER;
		}
	}
}
