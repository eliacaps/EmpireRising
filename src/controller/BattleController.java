package controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import model.battle.Army;
import model.battle.BattleResult;
import model.battle.UnitType;
import model.game.Game;
import model.map.GameMap;
import model.map.Zone;
import view.game.MainScreen;

// Gestisce l'attacco alla zona in preview
public class BattleController extends AbstractController {

	private final GameMap map;

	public BattleController(Game game, GameMap map, MainScreen screen, Presenter presenter) {
		super(game, screen, presenter);
		this.map = map;
	}

	// Mostra le truppe nemiche, chiede conferma, combatte e mostra le perdite
	public void attackZone() {
		Optional<Zone> target = this.map.getPreviewZone();
		if (target.isEmpty()) {
			return;
		}
		if (!this.screen.confirmAttack(this.enemySummary(target.get()))) {
			return;
		}
		// copia delle truppe prima dello scontro: serve se perdi, perché le perdi tutte
		Map<UnitType, Integer> before = new HashMap<>(this.game.getPlayer().getArmy().getCounts());

		Optional<BattleResult> result = this.game.attack();
		if (result.isEmpty()) {
			this.screen.showMessage("Impossibile attaccare: servono truppe addestrate.");
			return;
		}
		boolean won = result.get().attackerWon();
		// vittoria: perdi solo la parte indicata dal risultato; sconfitta: perdi tutto
		Map<UnitType, Integer> lost = won ? result.get().winnerLosses() : before;
		this.screen.showBattleResult(won, this.lossesText(lost));
		this.presenter.refreshAll();
	}

	// Mostra l'esito di un'ondata nemica; before = truppe del giocatore prima dello scontro
	public void showDefense(BattleResult result, Map<UnitType, Integer> before) {
		boolean defended = !result.attackerWon();
		String details;
		if (defended) {
			// il giocatore ha vinto: perde solo la parte indicata dal risultato
			details = this.lossesText(result.winnerLosses());
		} else {
			// l'ondata ha vinto: il giocatore perde tutte le truppe che aveva
			details = this.lossesText(before) + "\nHai subito anche una penalità sulle risorse.";
		}
		this.screen.showDefenseResult(defended, details);
	}

	// Testo con il power e le truppe nemiche della zona, seguito dalla domanda di conferma
	private String enemySummary(Zone zone) {
		Army garrison = zone.getGarrison();
		StringBuilder sb = new StringBuilder("<html><font color='red'>POWER: ")
				.append(garrison.getTotalAttack()).append("</font><br>Truppe nemiche:<br>");
		garrison.getCounts().forEach((type, amount) -> {
			if (amount > 0) {
				sb.append(type).append(" (livello ").append(garrison.getLevel(type)).append("): ")
						.append(amount).append("<br>");
			}
		});
		sb.append("<br>Attaccare questa zona?</html>");
		return sb.toString();
	}

	// Testo con le truppe perse, una riga per tipo
	private String lossesText(Map<UnitType, Integer> losses) {
		StringBuilder sb = new StringBuilder("Truppe perse:\n");
		boolean any = false;
		for (Map.Entry<UnitType, Integer> e : losses.entrySet()) {
			if (e.getValue() > 0) {
				sb.append(e.getKey()).append(": ").append(e.getValue()).append("\n");
				any = true;
			}
		}
		return any ? sb.toString() : "Nessuna truppa persa.";
	}
}
