package mammoths;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Grid of cells (NetLogo: the patches). Knows where creatures stand.
 * Not wrapped, cell coordinates are 0 .. size-1 like pxcor/pycor in the model.
 */
public class World {
    private final int width;
    private final int height;
    private final Cell[][] cells;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new Cell[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                this.cells[x][y] = new Cell(x, y);
            }
        }
    }

    public int getWidth() {return this.width;}
    public int getHeight() {return this.height;}

    public boolean isInside(int x, int y) {return x >= 0 && x < this.width && y >= 0 && y < this.height;}

    /** NetLogo patch coordinate of an exact turtle coordinate. */
    public static int toCell(double coordinate) {return (int) Math.floor(coordinate + 0.5);}

    public Cell getCell(int x, int y) {return this.isInside(x, y) ? this.cells[x][y] : null;}

    /** Cell under exact coordinates, or null (NetLogo: nobody). */
    public Cell getCellAt(double x, double y) {return this.getCell(toCell(x), toCell(y));}

    /** NetLogo: "target != nobody and shade-of? green [pcolor] of target". */
    public boolean isLandAt(double x, double y) {
        Cell cell = this.getCellAt(x, y);
        return cell != null && cell.isLand();
    }

    // ----- colours -----

    public void setCellColor(int x, int y, Color color) {
        if (this.isInside(x, y)) {this.cells[x][y].setColor(color);}
    }

    public void setAllColors(Color color) {
        for (Cell cell : this.getAllCells()) {cell.setColor(color);}
    }

    /** Colours of all cells back to the colour of their terrain. */
    public void resetColors() {
        for (Cell cell : this.getAllCells()) {cell.setTerrain(cell.getTerrain());}
    }

    // ----- creatures -----

    public void placeCreature(Creature creature) {
        Cell cell = this.getCellAt(creature.getX(), creature.getY());
        if (cell != null) {cell.addCreature(creature);}
    }

    public void removeCreature(Creature creature) {
        Cell cell = this.getCellAt(creature.getX(), creature.getY());
        if (cell != null) {cell.removeCreature(creature);}
    }

    /** NetLogo: turtles-here filtered by breed. */
    public <T extends Creature> List<T> getCreaturesHere(double x, double y, Class<T> type) {
        List<T> result = new ArrayList<>();
        Cell cell = this.getCellAt(x, y);
        if (cell == null) {return result;}
        for (Creature c : cell.getCreatures()) {
            if (type.isInstance(c)) {result.add(type.cast(c));}
        }
        return result;
    }

    /** NetLogo: breed in-radius r (exact distance between turtle coordinates). */
    public <T extends Creature> List<T> getCreaturesInRadius(double x, double y, double radius, Class<T> type) {
        List<T> result = new ArrayList<>();
        int cx = toCell(x);
        int cy = toCell(y);
        int r = (int) Math.ceil(radius) + 1;
        for (int i = Math.max(0, cx - r); i <= Math.min(this.width - 1, cx + r); i++) {
            for (int j = Math.max(0, cy - r); j <= Math.min(this.height - 1, cy + r); j++) {
                for (Creature c : this.cells[i][j].getCreatures()) {
                    if (type.isInstance(c) && Math.hypot(c.getX() - x, c.getY() - y) <= radius) {
                        result.add(type.cast(c));
                    }
                }
            }
        }
        return result;
    }

    // ----- cells -----

    public List<Cell> getAllCells() {
        List<Cell> result = new ArrayList<>();
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {result.add(this.cells[x][y]);}
        }
        return result;
    }

    /** NetLogo: neighbors (up to 8 cells, fewer at the edge). */
    public List<Cell> getNeighbors(int x, int y) {
        List<Cell> result = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if ((dx != 0 || dy != 0) && this.isInside(x + dx, y + dy)) {
                    result.add(this.cells[x + dx][y + dy]);
                }
            }
        }
        return result;
    }

    /** Land cells with x <= maxX (NetLogo: patches with [pcolor = green and pxcor <= maxX]). */
    public List<Cell> getLandCells(int maxX) {
        List<Cell> result = new ArrayList<>();
        for (Cell cell : this.getAllCells()) {
            if (cell.getTerrain() == TerrainType.LAND && cell.getX() <= maxX) {result.add(cell);}
        }
        return result;
    }

    public Cell randomLandCell() {return RandomUtil.oneOf(this.getLandCells(this.width));}
    public Cell randomLandCell(int maxX) {return RandomUtil.oneOf(this.getLandCells(maxX));}
}
