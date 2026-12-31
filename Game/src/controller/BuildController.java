package controller;

import java.util.*;

import model.building.*;
import model.game.Game;
import model.map.*;
import view.game.MainScreen;

// Classe che gestisce cosa succede quando si clicca su un tile di una zona sbloccata
public class BuildController extends AbstractController {

	private static final String UPGRADE = "Potenzia";
	private static final String REMOVE = "Rimuovi";

	public BuildController(Game game, MainScreen screen, Presenter presenter) {
		super(game, screen, presenter);
	}

	// Click su un tile di una zona sbloccata: se il plot è libero costruisce, altrimenti apre le azioni sull'edificio
	public void buildOnTile(Zone zone, Position local) {
		if (!zone.getTile(local).isBuildable()) {
			return;
		}
		Village village = this.game.getPlayer().getVillage();

		// se il plot è occupato, l'edificio presente può essere potenziato o rimosso
		Optional<Building> existing = this.findBuildingAt(village, zone, local);
		if (existing.isPresent()) {
			this.chooseAction(existing.get());
			return;
		}

		List<Building> options = this.buildOptions(village, zone, local);
		if (options.isEmpty()) {
			this.screen.showMessage("Nessun edificio costruibile qui.");
			return;
		}
		List<String> names = options.stream().map(b -> this.optionLabel(b.getType())).toList();
		Optional<String> choice = this.screen.chooseBuilding(names);
		if (choice.isEmpty()) {
			return;
		}
		this.tryBuild(options.get(names.indexOf(choice.get())));
	}

	// Edificio che occupa il tile dato in quella zona, se c'è
	private Optional<Building> findBuildingAt(Village village, Zone zone, Position local) {
		return village.getBuildings().stream()
				.filter(b -> b.getZone() == zone && b.getOccupiedPositions().contains(local))
				.findFirst();
	}

	// Edifici costruibili sul plot cliccato; Town Hall e Academy, se ancora da costruire, sono l'unica opzione
	private List<Building> buildOptions(Village village, Zone zone, Position local) {
		Position corner = this.plotCorner(zone, local);
		List<Building> options = new ArrayList<>();
		for (BuildingType t : BuildingType.values()) {
			boolean unique = t == BuildingType.TOWN_HALL || t == BuildingType.ACADEMY;
			if (unique && !village.getBuildings(t).isEmpty()) {
				continue;
			}
			Building b = BuildingFactory.create(t, zone, corner);
			if (b.getOccupiedPositions().contains(local) && zone.canPlace(b.getOccupiedPositions())) {
				if (unique) {
					return List.of(b); // plot riservato a un edificio unico
				}
				options.add(b);
			}
		}
		return options;
	}

	// Prova a costruire: le regole le controlla il model, qui si mostra solo l'esito
	private void tryBuild(Building chosen) {
		if (this.report(this.game.build(chosen), chosen.getType().getBuildCost())) {
			this.presenter.showBuildings();
			this.presenter.showResources();
		}
	}

	// Testo mostrato nel menu di costruzione: nome e costo, in rosso le risorse che non bastano
	private String optionLabel(BuildingType t) {
		return "<html>" + t.name() + " (" + this.coloredCost(t.getBuildCost()) + ")</html>";
	}

	// Testo dell'azione Potenzia: costo di fianco, in rosso le risorse che non bastano
	private String upgradeLabel(Building b) {
		return "<html>" + UPGRADE + " (" + this.coloredCost(b.getUpgradeCost()) + ")</html>";
	}

	// Click su un edificio: sceglie se potenziarlo o rimuoverlo
	private void chooseAction(Building b) {
		if (!this.game.isRunning()) {
			return;
		}
		String upgrade = this.upgradeLabel(b);
		// quali edifici si possono rimuovere lo decide il model
		List<String> actions = this.game.isRemovable(b) ? List.of(upgrade, REMOVE) : List.of(upgrade);
		Optional<String> choice = this.screen.chooseBuildingAction(
				b.getType() + " livello " + b.getLevel(), actions);
		if (choice.isEmpty()) {
			return;
		}
		if (choice.get().equals(upgrade)) {
			this.upgradeBuilding(b);
		} else {
			this.removeBuilding(b);
		}
	}

	// Rimuove un edificio dopo la conferma: le regole le controlla il model
	private void removeBuilding(Building b) {
		if (!this.screen.confirmRemove("Rimuovere " + b.getType() + " livello " + b.getLevel()
				+ "? Non ci sarà nessun rimborso e perderai i suoi bonus"
				+ " (rimuovendo uno Storage perdi le risorse oltre la nuova capacità).")) {
			return;
		}
		if (this.report(this.game.removeBuilding(b), Map.of())) {
			this.presenter.refreshAll(); // cambiano edifici, risorse e produzione
		}
	}

	// Gestisce l'upgrade di un edificio: le regole le controlla il model
	private void upgradeBuilding(Building b) {
		if (this.report(this.game.upgradeBuilding(b), b.getUpgradeCost())) {
			this.presenter.showBuildings();
			this.presenter.showResources();
		}
	}

	// Restituisce l'angolo in alto a sinistra del plot che contiene il tile cliccato
	private Position plotCorner(Zone zone, Position local) {
		for (Set<Position> plot : zone.getPlots()) {
			if (plot.contains(local)) {
				int minX = plot.stream().mapToInt(Position::x).min().getAsInt();
				int minY = plot.stream().mapToInt(Position::y).min().getAsInt();
				return new Position(minX, minY);
			}
		}
		return local; // non dovrebbe succedere: il click è già stato verificato come costruibile
	}
}
