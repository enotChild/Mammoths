package mammoths.simulation;

import mammoths.world.Cell;
import mammoths.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Circle where humans appear at setup: centre (x, y) in cell coordinates and a radius.
 * Humans start on land cells covered by the circle, ocean inside the circle is ignored.
 */
public class SpawnArea {
    private final int centerX;
    private final int centerY;
    private final double radius;

    public SpawnArea(int centerX, int centerY, double radius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
    }


    public int getCenterX() {return this.centerX;}
    public int getCenterY() {return this.centerY;}
    public double getRadius() {return this.radius;}

    public boolean covers(int x, int y) {
        return Math.hypot(x - this.centerX, y - this.centerY) <= this.radius;
    }

    /** Land cells of the world covered by the circle. */
    public List<Cell> landCells(World world) {
        List<Cell> result = new ArrayList<>();
        for (Cell cell : world.getAllCells()) {
            if (cell.isLand() && this.covers(cell.getX(), cell.getY())) {result.add(cell);}
        }
        return result;
    }

    /** The centre must be a land cell of the world. */
    public boolean isValid(World world) {
        Cell cell = world.getCell(this.centerX, this.centerY);
        return cell != null && cell.isLand() && this.radius >= 0;
    }

    public SpawnArea withCenter(int x, int y) {return new SpawnArea(x, y, this.radius);}
    public SpawnArea withRadius(double r) {return new SpawnArea(this.centerX, this.centerY, r);}

    /**
     * Circle that matches the original rule "land with x <= maxX":
     * centre in the middle of those cells (moved to the nearest of them if it is not land),
     * radius reaches the farthest of them.
     */
    public static SpawnArea fromLandUpTo(World world, int maxX) {
        List<Cell> cells = landUpTo(world, maxX);
        if (cells.isEmpty()) {cells = landUpTo(world, world.getWidth() - 1);} // custom map without land in the west
        if (cells.isEmpty()) {throw new IllegalStateException("The map has no land");}
        int minX = Integer.MAX_VALUE, maxCX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (Cell c : cells) {
            minX = Math.min(minX, c.getX());
            maxCX = Math.max(maxCX, c.getX());
            minY = Math.min(minY, c.getY());
            maxY = Math.max(maxY, c.getY());
        }
        double mx = (minX + maxCX) / 2.0;
        double my = (minY + maxY) / 2.0;
        Cell center = cells.get(0);
        for (Cell c : cells) {
            if (Math.hypot(c.getX() - mx, c.getY() - my) < Math.hypot(center.getX() - mx, center.getY() - my)) {center = c;}
        }
        double radius = 0;
        for (Cell c : cells) {
            radius = Math.max(radius, Math.hypot(c.getX() - center.getX(), c.getY() - center.getY()));
        }
        return new SpawnArea(center.getX(), center.getY(), Math.ceil(radius));
    }

    private static List<Cell> landUpTo(World world, int maxX) {
        List<Cell> cells = new ArrayList<>();
        for (Cell c : world.getAllCells()) {
            if (c.isLand() && c.getX() <= maxX) {cells.add(c);}
        }
        return cells;
    }
}
