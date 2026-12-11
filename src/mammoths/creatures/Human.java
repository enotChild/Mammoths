package mammoths.creatures;

import mammoths.simulation.Population;
import mammoths.simulation.Parameters;
import mammoths.util.Config;
import mammoths.util.RandomUtil;

import java.awt.Color;
import java.util.List;

public class Human extends Creature {
    private static final Color COLOR = Color.YELLOW;
    private static final int ADULT_AGE = Config.getInt("human.adultAgeMonths");
    private static final int MAX_AGE = Config.getInt("human.maxAgeMonths");
    private static final double VISION = Config.getDouble("human.vision");
    private static final double OLD_AGE_DEATH = Config.getDouble("human.oldAgeDeathChance");
    private static final double CROWD_DENSITY = Config.getDouble("human.crowdDensity");
    private static final double CROWD_DEATH = Config.getDouble("human.crowdDeathChance");
    private static final double RANDOM_DEATH = Config.getDouble("human.randomDeathChance");
    private static final int KILLED_BY_MAMMOTH = Config.getInt("human.killedByMammothChance");

    private boolean settled;

    public Human(Population population, double x, double y, double heading, int age) {
        super(population, x, y, heading, age);
        this.settled = false;
    }

    public boolean isSettled() {return this.settled;}

    @Override
    public Color getColor() {return COLOR;}

    /** NetLogo: ask humans [ settle or move, hunt, reproduce ] */
    @Override
    public void step() {
        Parameters p = this.getPopulation().getParameters();
        List<Mammoth> nearby = this.getWorld().getCreaturesInRadius(this.getX(), this.getY(), VISION, Mammoth.class);

        // chance of settling is proportional to the number of mammoths around
        if (!this.settled && RandomUtil.nextInt(100) < nearby.size()) {this.settled = true;}
        if (!this.settled) {
            if (!nearby.isEmpty()) {this.face(this.closest(nearby));}
            this.move(p.getHumanSpeed());
        }

        this.hunt(p.getOddsOfKilling());
        if (!this.isAlive()) {return;}
        this.reproduce(ADULT_AGE, p.getHumanBirthRate());
    }

    /** NetLogo: if any? mammoths-here [ ... ] */
    private void hunt(double oddsOfKilling) {
        List<Mammoth> here = this.getWorld().getCreaturesHere(this.getX(), this.getY(), Mammoth.class);
        if (here.isEmpty()) {return;}
        int r = RandomUtil.nextInt(100);
        if (r < KILLED_BY_MAMMOTH) {this.die(); return;} // mammoth kills the human
        if (r < KILLED_BY_MAMMOTH + oddsOfKilling) {
            RandomUtil.oneOf(here).die();
            this.getPopulation().addKilledByHumans();
        }
    }

    private Mammoth closest(List<Mammoth> mammoths) {
        Mammoth best = mammoths.get(0);
        for (Mammoth m : mammoths) {
            if (this.distanceTo(m) < this.distanceTo(best)) {best = m;}
        }
        return best;
    }

    /** NetLogo: human part of die-naturally. */
    @Override
    public void dieNaturally() {
        if (this.getAge() > MAX_AGE && RandomUtil.nextFloat(100) < OLD_AGE_DEATH) {this.die(); return;}
        if (this.density() > CROWD_DENSITY && RandomUtil.nextFloat(100) < CROWD_DEATH) {this.die(); return;}
        if (RandomUtil.nextFloat(100) < RANDOM_DEATH) {this.die();}
    }

    @Override
    protected Creature hatch() {
        return new Human(this.getPopulation(), this.getX(), this.getY(), this.getHeading(), 0);
    }
}
