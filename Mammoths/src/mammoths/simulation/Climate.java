package mammoths.simulation;

import mammoths.world.TerrainType;
import mammoths.world.Cell;
import mammoths.util.RandomUtil;
import mammoths.world.World;

/**
 * Climate change: land slowly becomes inhospitable for mammoths.
 */
public class Climate {
    private final World world;
    private final Parameters parameters;

    public Climate(World world, Parameters parameters) {
        this.world = world;
        this.parameters = parameters;
    }

    /** NetLogo: ask patches with [pcolor = green] [ if random-float 100 < chance [ set pcolor green + 3 ] ] */
    public void degradeLand() {
        for (Cell cell : this.world.getAllCells()) {
            if (cell.getTerrain() == TerrainType.LAND
                    && RandomUtil.nextFloat(100) < this.parameters.getClimateChangeDecayChance()) {
                cell.setTerrain(TerrainType.DEGRADED_LAND);
            }
        }
    }
}
