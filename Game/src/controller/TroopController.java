package controller;

import java.util.*;

import model.common.Resource;
import model.battle.Army;
import model.battle.TroopType;
import model.building.Village;
import model.game.Game;
import model.game.Player;
import view.game.MainScreen;

// Gestisce il pulsante Truppe: addestramento e potenziamento
public class TroopController extends AbstractController {

	private static final String TRAIN = "Addestra";
	private static final String UPGRADE = "Potenzia";

	public TroopController(Game game, MainScreen screen, Presenter presenter) {
		super(game, screen, presenter);
	}

	// Punto di ingresso: scelta azione, poi tipo di truppa
	public void openTroops() {
		if (!this.game.isRunning()) {
			return;
		}
		Optional<String> action = this.screen.chooseTroopAction(this.summary(), List.of(TRAIN, UPGRADE));
		if (action.isEmpty()) {
			return;
		}
		List<TroopType> types = List.of(TroopType.values());
		boolean upgrade = action.get().equals(UPGRADE);
		List<String> names = types.stream()
				.map(t -> upgrade ? this.upgradeLabel(t) : t.name())
				.toList();
		Optional<String> choice = this.screen.chooseTroopType(names);
		if (choice.isEmpty()) {
			return;
		}
		TroopType type = types.get(names.indexOf(choice.get()));
		if (action.get().equals(TRAIN)) {
			this.train(type);
		} else if (action.get().equals(UPGRADE)) {
			this.upgrade(type);
		}
	}

	// Testo riassuntivo mostrato nel primo dialogo
	private String summary() {
		Player player = this.game.getPlayer();
		Army army = player.getArmy();
		Village village = player.getVillage();
		StringBuilder sb = new StringBuilder("<html>");
		for (TroopType t : TroopType.values()) {
			sb.append(t).append(": ").append(army.count(t))
					.append(" (livello ").append(army.getLevel(t)).append(")<br>");
		}
		sb.append("Truppe: ").append(army.totalUnits()).append("/").append(village.getTroopCapacity())
				.append(", <font color='red'>POWER: ").append(army.getTotalAttack()).append("</font>")
				.append("<br>Addestramenti rimasti oggi: ").append(village.getRemainingTraining())
				.append("<br><br>Cosa vuoi fare?</html>");
		return sb.toString();
	}

	// Testo mostrato nel menu di potenziamento: nome e costo, in rosso le risorse che non bastano
	private String upgradeLabel(TroopType t) {
		int level = this.game.getPlayer().getArmy().getLevel(t);
		return "<html>" + t.name() + " (" + this.coloredCost(t.getUpgradeCost(level)) + ")</html>";
	}

	// Addestra le truppe: controlla prima che se ne possa addestrare almeno una, poi chiede quante
	private void train(TroopType type) {
		int cost = type.getTrainingCost(this.game.getPlayer().getArmy().getLevel(type));
		if (!this.report(this.game.canTrain(type), Map.of(Resource.FOOD, cost))) {
			return;
		}
		int max = this.game.getMaxTrainable(type);
		Optional<Integer> amount = this.screen.askTroopAmount(
				type + ": " + cost + " FOOD ciascuna.\nQuante ne vuoi? (da 1 a " + max + ")");
		if (amount.isEmpty()) {
			return;
		}
		// controllo sull'input dell'utente, non una regola di gioco
		if (amount.get() < 1 || amount.get() > max) {
			this.screen.showMessage("Quantità non valida: scegli un numero da 1 a " + max + ".");
			return;
		}
		if (this.report(this.game.trainTroops(type, amount.get()), Map.of(Resource.FOOD, cost * amount.get()))) {
			this.presenter.showResources();
		}
	}

	// Potenzia la truppa: parte subito, senza conferma
	private void upgrade(TroopType type) {
		int level = this.game.getPlayer().getArmy().getLevel(type);
		if (this.report(this.game.upgradeTroop(type), type.getUpgradeCost(level))) {
			this.presenter.showResources();
		}
	}
}
