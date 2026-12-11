package mammoths.ui;

import mammoths.simulation.Simulation;
import mammoths.util.Config;
import mammoths.world.Cell;
import mammoths.world.World;
import mammoths.creatures.Creature;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Draws the world: cells as coloured squares, creatures as circles.
 */
public class WorldPanel extends JPanel {
    private static final int CELL_SIZE = Config.getInt("window.cellSize");
    private final Simulation simulation;

    public WorldPanel(Simulation simulation) {
        this.simulation = simulation;
        int side = Simulation.WORLD_SIZE * CELL_SIZE;
        this.setPreferredSize(new Dimension(side, side));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        World world = this.simulation.getWorld();

        for (Cell cell : world.getAllCells()) {
            g2.setColor(cell.getColor());
            g2.fillRect(cell.getX() * CELL_SIZE, this.screenY(world, cell.getY()), CELL_SIZE, CELL_SIZE);
        }
        for (Creature c : this.simulation.getPopulation().getCreatures()) {
            if (!c.isAlive()) {continue;}
            int d = (int) (c.getSize() * CELL_SIZE * 0.7);
            int px = (int) (c.getX() * CELL_SIZE + CELL_SIZE / 2.0 - d / 2.0);
            int py = (int) (this.screenY(world, c.getY()) + CELL_SIZE / 2.0 - d / 2.0);
            g2.setColor(c.getColor());
            g2.fillOval(px, py, d, d);
            g2.setColor(Color.BLACK);
            g2.drawOval(px, py, d, d);
        }
    }

    /** World y grows upwards, screen y downwards. */
    private int screenY(World world, double y) {
        return (int) ((world.getHeight() - 1 - y) * CELL_SIZE);
    }
}
