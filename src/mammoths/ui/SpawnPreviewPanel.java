package mammoths.ui;

import mammoths.simulation.SpawnArea;
import mammoths.util.Config;
import mammoths.world.Cell;
import mammoths.world.World;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;
import javax.swing.JPanel;

/**
 * Picture of the field (without creatures) with the spawn circle on top.
 * A click on a land cell reports it as the new centre.
 */
public class SpawnPreviewPanel extends JPanel {
    private static final int CELL_SIZE = Config.getInt("spawn.editor.cellSize");
    private final World world;
    private SpawnArea area;
    private BiConsumer<Integer, Integer> onCenterPicked = (x, y) -> {};

    public SpawnPreviewPanel(World world, SpawnArea area) {
        this.world = world;
        this.area = area;
        this.setPreferredSize(new Dimension(world.getWidth() * CELL_SIZE, world.getHeight() * CELL_SIZE));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {pick(e);}
            @Override public void mouseDragged(MouseEvent e) {pick(e);}
        };
        this.addMouseListener(mouse);
        this.addMouseMotionListener(mouse);
    }

    public void setArea(SpawnArea area) {
        this.area = area;
        this.repaint();
    }

    public void setOnCenterPicked(BiConsumer<Integer, Integer> listener) {this.onCenterPicked = listener;}

    private void pick(MouseEvent e) {
        int x = e.getX() / CELL_SIZE;
        int y = this.world.getHeight() - 1 - e.getY() / CELL_SIZE;
        Cell cell = this.world.getCell(x, y);
        if (cell != null && cell.isLand()) {this.onCenterPicked.accept(x, y);} // ocean click is ignored
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Cell cell : this.world.getAllCells()) {
            g2.setColor(cell.getColor());
            g2.fillRect(cell.getX() * CELL_SIZE, this.screenY(cell.getY()), CELL_SIZE, CELL_SIZE);
            // cells where humans can appear are highlighted
            if (cell.isLand() && this.area.covers(cell.getX(), cell.getY())) {
                g2.setColor(new Color(255, 230, 0, 150));
                g2.fillRect(cell.getX() * CELL_SIZE, this.screenY(cell.getY()), CELL_SIZE, CELL_SIZE);
            }
        }
        double cx = (this.area.getCenterX() + 0.5) * CELL_SIZE;
        double cy = this.screenY(this.area.getCenterY()) + CELL_SIZE / 2.0;
        double r = this.area.getRadius() * CELL_SIZE;
        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval((int) (cx - r), (int) (cy - r), (int) (2 * r), (int) (2 * r));
        g2.fillOval((int) cx - 3, (int) cy - 3, 6, 6);
    }

    /** World y grows upwards, screen y downwards. */
    private int screenY(int y) {return (this.world.getHeight() - 1 - y) * CELL_SIZE;}
}
