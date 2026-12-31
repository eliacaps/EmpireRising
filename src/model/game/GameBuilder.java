package model.game;

import java.io.IOException;

import model.common.Resource;
import model.battle.*;
import model.building.*;
import model.map.*;

// Unico punto in cui si crea una partita: usato dal Main e dai test
public class GameBuilder {

	private static final int START_RESOURCES = 1000; // quantità iniziale di ogni risorsa
	private static final int START_SOLDIERS = 5;     // soldati con cui si inizia

	private GameBuilder() { }

	// Costruisce una nuova partita leggendo le zone dalla cartella data
	public static Game build(String mapFolder) throws IOException {
		final Village village = new VillageImpl();
		final Army army = new ArmyImpl();
		army.add(TroopType.SOLDIER, START_SOLDIERS);
		final Player player = new PlayerImpl(village, army);

		for (final Resource r : Resource.values()) {
			player.addResource(r, START_RESOURCES);
		}

		final GameMap map = MapBuilder.build(mapFolder);
		final WaveSchedule schedule = new WaveScheduleImpl();
		final BattleManager battleManager = new BattleManagerImpl(player, map, schedule);

		return new GameImpl(player, battleManager);
	}
}
