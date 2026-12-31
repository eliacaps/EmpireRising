package model.building;

import java.util.Set;
import model.common.Resource;
import model.map.Position;
import model.map.Zone;

// Estrattore (Farm, Lumbermill, Quarry, Mine): produce ogni giorno una risorsa
public class ResourceExtractor extends BuildingImpl {

	private static final int SIZE = 2;
	private static final double GROWTH_FACTOR = 2.0;
	private static final int BASE_RATE = 150;

	private static final Set<BuildingType> VALID_TYPES =
			Set.of(BuildingType.FARM, BuildingType.LUMBERMILL,
			BuildingType.QUARRY, BuildingType.MINE);

	public ResourceExtractor(BuildingType type, Zone zone, Position position) {
		super(SIZE, zone, position, type, type.getBuildCost(), GROWTH_FACTOR);
		if (!VALID_TYPES.contains(type)) {
			throw new IllegalArgumentException(type + ": Non è un estrattore" );
		}
	}
	// Restituisce il tipo di risorsa estratta dall'estrattore corrente
	public Resource getProducedResource() {
		return switch (this.getType()) {
			case FARM -> Resource.FOOD;
			case LUMBERMILL -> Resource.WOOD;
			case QUARRY -> Resource.STONE;
			case MINE -> Resource.ORE;
			default -> throw new IllegalStateException(); // non ci arrivi mai, è solo un requisito del compilatore
		};
	}

	// Restituisce la quantità prodotta al giorno: 150 × livello
	public int getDailyProduction() {
		return BASE_RATE * this.getLevel();
	}
}
