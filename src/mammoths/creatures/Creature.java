package mammoths.creatures;

import mammoths.simulation.Population;
import mammoths.util.Config;
import mammoths.world.Cell;
import mammoths.util.RandomUtil;
import mammoths.world.World;

import java.awt.Color;
import java.util.List;

/**
 * Common part of humans and mammoths (NetLogo: turtles-own [age]).
 * Heading follows NetLogo: 0 = north, 90 = east, clockwise.
 */
public abstract class Creature {
    private static final double SIZE = Config.getDouble("creature.size");
    private static final int WIGGLE = Config.getInt("move.wiggle");
    private static final int TURN = Config.getInt("move.turnAwayFromOcean");
    private static final int MAX_TURNS = Config.getInt("move.maxTurns");

    private final Population population;
    private final World world;
    private double x;
    private double y;
    private double heading;
    private int age;
    private boolean alive;

    protected Creature(Population population, double x, double y, double heading, int age) {
        this.population = population;
        this.world = population.getWorld();
        this.x = x;
        this.y = y;
        this.heading = normalize(heading);
        this.age = age;
        this.alive = true;
    }

    // ----- what every kind has to define -----

    /** Whole turn of this creature inside "go" (NetLogo: its part of the ask block). */
    public abstract void step();

    /** NetLogo: its part of die-naturally. */
    public abstract void dieNaturally();

    /** NetLogo: hatch 1 - new creature of the same kind at the same place with age 0. */
    protected abstract Creature hatch();

    public abstract Color getColor();

    // ----- getters -----

    public double getX() {return this.x;}
    public double getY() {return this.y;}
    public double getHeading() {return this.heading;}
    public int getAge() {return this.age;}
    public boolean isAlive() {return this.alive;}
    public double getSize() {return SIZE;}
    protected Population getPopulation() {return this.population;}
    protected World getWorld() {return this.world;}

    // ----- behaviour -----

    public void ageOneMonth() {this.age++;}

    /** NetLogo: die. Creature disappears from its cell immediately. */
    public void die() {
        if (!this.alive) {return;}
        this.alive = false;
        this.world.removeCreature(this);
    }

    public double distanceTo(Creature other) {
        return Math.hypot(other.x - this.x, other.y - this.y);
    }

    /** NetLogo: face. Heading is unchanged if both are on the same spot. */
    public void face(Creature other) {
        double dx = other.x - this.x;
        double dy = other.y - this.y;
        if (dx == 0 && dy == 0) {return;}
        this.heading = normalize(Math.toDegrees(Math.atan2(dx, dy)));
    }

    /**
     * NetLogo: to move [ dist ] - wiggle a little, turn away from the ocean, go forward.
     */
    protected void move(double dist) {
        this.heading = normalize(this.heading + RandomUtil.nextInt(WIGGLE) - RandomUtil.nextInt(WIGGLE));
        int turn = RandomUtil.nextInt(2) == 0 ? -TURN : TURN;
        for (int i = 0; i < MAX_TURNS && !this.isLandAhead(dist); i++) {
            this.heading = normalize(this.heading + turn);
        }
        if (this.isLandAhead(dist)) {this.forward(dist);}
    }

    /** NetLogo: to-report land-ahead [ dist ] */
    private boolean isLandAhead(double dist) {
        return this.world.isLandAt(this.x + dist * Math.sin(Math.toRadians(this.heading)),
                this.y + dist * Math.cos(Math.toRadians(this.heading)));
    }

    private void forward(double dist) {
        this.world.removeCreature(this);
        this.x += dist * Math.sin(Math.toRadians(this.heading));
        this.y += dist * Math.cos(Math.toRadians(this.heading));
        this.world.placeCreature(this);
    }

    /** NetLogo: to reproduce [ min-age birth-rate ] */
    protected void reproduce(int minAge, double birthRate) {
        if (this.age >= minAge && RandomUtil.nextInt(100) < birthRate) {
            this.population.add(this.hatch());
        }
    }

    /**
     * NetLogo: to-report density - creatures of my own kind on my cell and its 8 neighbours / 9.
     */
    public double density() {
        Cell here = this.world.getCellAt(this.x, this.y);
        int count = here.countOf(this.getClass());
        List<Cell> around = this.world.getNeighbors(here.getX(), here.getY());
        for (Cell cell : around) {count += cell.countOf(this.getClass());}
        return count / 9.0;
    }

    private static double normalize(double angle) {
        double a = angle % 360;
        return a < 0 ? a + 360 : a;
    }
}
