package mammoths.simulation;

import mammoths.world.MapLoader;
import mammoths.util.Config;
import mammoths.world.World;

/**
 * The model itself: setup and go (NetLogo: to setup / to go).
 */
public class Simulation {
    public static final int WORLD_SIZE = Config.getInt("world.size");
    private static final String MAP = Config.getString("world.map");
    private static final int HUMAN_START_MAX_X = Config.getInt("human.startMaxX");
    private static final int MONTHS_PER_YEAR = Config.getInt("months.perYear");

    private final Parameters parameters;
    private World world;
    private Population population;
    private Climate climate;
    private SpawnArea spawnArea;
    private int ticks;

    public Simulation() {
        this.parameters = new Parameters();
        this.setup();
    }

    public Parameters getParameters() {return this.parameters;}
    public World getWorld() {return this.world;}
    public Population getPopulation() {return this.population;}
    public SpawnArea getSpawnArea() {return this.spawnArea;}

    /** Takes effect at the next setup(). */
    public void setSpawnArea(SpawnArea area) {this.spawnArea = area;}

    public int getTicks() {return this.ticks;}
    public int getYears() {return this.ticks / MONTHS_PER_YEAR;}

    /** NetLogo: to setup */
    public final void setup() {
        this.world = new World(WORLD_SIZE, WORLD_SIZE);
        new MapLoader(MAP).loadInto(this.world);
        if (this.spawnArea == null) {
            this.spawnArea = SpawnArea.fromLandUpTo(this.world, HUMAN_START_MAX_X);
        }
        this.population = new Population(this.world, this.parameters);
        this.population.spawnMammoths(this.parameters.getNumberOfMammoths());
        this.population.spawnHumans(this.parameters.getNumberOfHumans(), this.spawnArea);
        this.climate = new Climate(this.world, this.parameters);
        this.ticks = 0;
    }

    /** NetLogo: to go - one tick is one month */
    public void go() {
        this.climate.degradeLand();
        this.population.stepMammoths();
        this.population.stepHumans();
        this.population.dieNaturally();
        this.population.ageAll();
        this.population.removeDead();
        this.ticks++;
    }
}
