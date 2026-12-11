package mammoths.creatures;

import mammoths.world.TerrainType;
import mammoths.simulation.Population;
import mammoths.simulation.Parameters;
import mammoths.util.Config;
import mammoths.world.Cell;
import mammoths.util.RandomUtil;

import java.awt.Color;

public class Mammoth extends Creature {
    private static final Color COLOR = new Color(150, 75, 0); // brown
    private static final int ADULT_AGE = Config.getInt("mammoth.adultAgeMonths");
    private static final int MAX_AGE = Config.getInt("mammoth.maxAgeMonths");
    private static final double OLD_AGE_DEATH = Config.getDouble("mammoth.oldAgeDeathChance");
    private static final double CROWD_DENSITY = Config.getDouble("mammoth.crowdDensity");
    private static final double CROWD_DEATH = Config.getDouble("mammoth.crowdDeathChance");
    private static final double CLIMATE_DEATH = Config.getDouble("mammoth.climateDeathChance");
    private static final double RANDOM_DEATH = Config.getDouble("mammoth.randomDeathChance");

    public Mammoth(Population population, double x, double y, double heading, int age) {
        super(population, x, y, heading, age);
    }

    @Override
    public Color getColor() {return COLOR;}

    /** NetLogo: ask mammoths [ move mammoth-speed  reproduce (3 * 12) mammoth-birth-rate ] */
    @Override
    public void step() {
        Parameters p = this.getPopulation().getParameters();
        this.move(p.getMammothSpeed());
        this.reproduce(ADULT_AGE, p.getMammothBirthRate());
    }

    /** NetLogo: mammoth part of die-naturally. */
    @Override
    public void dieNaturally() {
        if (this.getAge() > MAX_AGE && RandomUtil.nextFloat(100) < OLD_AGE_DEATH) {this.die(); return;}
        if (this.density() > CROWD_DENSITY && RandomUtil.nextFloat(100) < CROWD_DEATH) {this.die(); return;}
        Cell here = this.getWorld().getCellAt(this.getX(), this.getY());
        if (here.getTerrain() == TerrainType.DEGRADED_LAND && RandomUtil.nextFloat(100) < CLIMATE_DEATH) {
            this.getPopulation().addKilledByClimateChange();
            this.die();
            return;
        }
        if (RandomUtil.nextFloat(100) < RANDOM_DEATH) {this.die();}
    }

    @Override
    protected Creature hatch() {
        return new Mammoth(this.getPopulation(), this.getX(), this.getY(), this.getHeading(), 0);
    }
}
