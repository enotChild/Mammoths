package mammoths.world;

import mammoths.creatures.Creature;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One square of the world (NetLogo: patch).
 */
public class Cell {
    private final int x;
    private final int y;
    private TerrainType terrain;
    private Color color;
    private final List<Creature> creatures;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.creatures = new ArrayList<>();
        this.setTerrain(TerrainType.OCEAN);
    }

    public int getX() {return this.x;}
    public int getY() {return this.y;}
    public TerrainType getTerrain() {return this.terrain;}
    public Color getColor() {return this.color;}
    public boolean isLand() {return this.terrain.isLand();}
    public List<Creature> getCreatures() {return Collections.unmodifiableList(this.creatures);}

    /** Changes terrain and resets the colour to the one that belongs to it. */
    public void setTerrain(TerrainType terrain) {
        this.terrain = terrain;
        this.color = (terrain == TerrainType.OCEAN) ? TerrainType.randomOceanColor() : terrain.getColor();
    }

    /** Changes only the colour (terrain stays). */
    public void setColor(Color color) {this.color = color;}

    public void addCreature(Creature creature) {this.creatures.add(creature);}
    public void removeCreature(Creature creature) {this.creatures.remove(creature);}

    /** Number of creatures of exactly the given class (breed) standing here. */
    public int countOf(Class<? extends Creature> type) {
        int count = 0;
        for (Creature c : this.creatures) {
            if (c.getClass() == type) {count++;}
        }
        return count;
    }
}
