package mammoths.simulation;

import mammoths.creatures.Mammoth;
import mammoths.util.Config;
import mammoths.creatures.Human;
import mammoths.world.Cell;
import mammoths.util.RandomUtil;
import mammoths.world.World;
import mammoths.creatures.Creature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * All living creatures of the world plus the death counters
 * (NetLogo: breeds mammoths / humans and the two globals).
 */
public class Population {
    private static final int MAMMOTH_START_AGE = Config.getInt("mammoth.startAgeMonths");
    private static final int HUMAN_START_AGE = Config.getInt("human.startAgeMonths");
    private static final int HUMAN_HEADING_SPREAD = Config.getInt("human.startHeadingSpread");
    private final World world;
    private final Parameters parameters;
    private final List<Creature> creatures;
    private int mammothsKilledByHumans;
    private int mammothsKilledByClimateChange;

    public Population(World world, Parameters parameters) {
        this.world = world;
        this.parameters = parameters;
        this.creatures = new ArrayList<>();
    }

    public World getWorld() {return this.world;}
    public Parameters getParameters() {return this.parameters;}
    public int getMammothsKilledByHumans() {return this.mammothsKilledByHumans;}
    public int getMammothsKilledByClimateChange() {return this.mammothsKilledByClimateChange;}
    public void addKilledByHumans() {this.mammothsKilledByHumans++;}
    public void addKilledByClimateChange() {this.mammothsKilledByClimateChange++;}

    public List<Creature> getCreatures() {return Collections.unmodifiableList(this.creatures);}
    public List<Mammoth> getMammoths() {return this.living(Mammoth.class);}
    public List<Human> getHumans() {return this.living(Human.class);}
    public int getMammothCount() {return this.getMammoths().size();}
    public int getHumanCount() {return this.getHumans().size();}

    /** New creature appears in the list and on its cell at once (like hatch). */
    public void add(Creature creature) {
        this.creatures.add(creature);
        this.world.placeCreature(creature);
    }

    // ----- setup -----

    /** NetLogo: create-mammoths n [ size 2 color brown age random 360 move-to one-of green patches ] */
    public void spawnMammoths(int count) {
        for (int i = 0; i < count; i++) {
            Cell cell = this.world.randomLandCell();
            this.add(new Mammoth(this, cell.getX(), cell.getY(), RandomUtil.nextInt(360), RandomUtil.nextInt(MAMMOTH_START_AGE)));
        }
    }

    /** NetLogo: create-humans n [ ... heading -5 + random 10 ]; place is a random land cell inside the spawn circle. */
    public void spawnHumans(int count, SpawnArea area) {
        List<Cell> candidates = area.landCells(this.world);
        if (candidates.isEmpty()) {throw new IllegalStateException("Spawn circle covers no land");}
        for (int i = 0; i < count; i++) {
            Cell cell = RandomUtil.oneOf(candidates);
            this.add(new Human(this, cell.getX(), cell.getY(), -HUMAN_HEADING_SPREAD / 2 + RandomUtil.nextInt(HUMAN_HEADING_SPREAD), RandomUtil.nextInt(HUMAN_START_AGE)));
        }
    }

    // ----- one month of "go" -----

    public void stepMammoths() {this.stepAll(this.getMammoths());}
    public void stepHumans() {this.stepAll(this.getHumans());}

    /** NetLogo: die-naturally - humans first, then mammoths. */
    public void dieNaturally() {
        for (Human h : this.shuffled(this.getHumans())) {if (h.isAlive()) {h.dieNaturally();}}
        for (Mammoth m : this.shuffled(this.getMammoths())) {if (m.isAlive()) {m.dieNaturally();}}
    }

    /** NetLogo: ask turtles [ set age age + 1 ] */
    public void ageAll() {
        for (Creature c : this.creatures) {c.ageOneMonth();}
    }

    public void removeDead() {this.creatures.removeIf(c -> !c.isAlive());}

    // ----- helpers -----

    /** ask: random order over a snapshot, dead ones are skipped, newborns do not take part. */
    private void stepAll(List<? extends Creature> group) {
        for (Creature c : this.shuffled(group)) {
            if (c.isAlive()) {c.step();}
        }
    }

    private <T extends Creature> List<T> shuffled(List<T> list) {
        List<T> copy = new ArrayList<>(list);
        Collections.shuffle(copy, RandomUtil.getRandom());
        return copy;
    }

    private <T extends Creature> List<T> living(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Creature c : this.creatures) {
            if (c.isAlive() && type.isInstance(c)) {result.add(type.cast(c));}
        }
        return result;
    }
}
