package mammoths.ui;

import mammoths.util.Config;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Empty field covered by a black grid. Left mouse button: a click flips a cell,
 * dragging paints (or erases, depending on the first cell of the stroke) a continuous line.
 */
public class MapEditorPanel extends JPanel {
    private static final int CELL_SIZE = Config.getInt("map.editor.cellSize");
    private static final Color LINE_COLOR = new Color(255, 140, 0);
    private final int columns;
    private final int rows;
    private final boolean[][] marks; // [x][y], y grows upwards like in World
    private boolean paintValue;
    private int lastX = -1;
    private int lastY = -1;

    public MapEditorPanel(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        this.marks = new boolean[columns][rows];
        this.setPreferredSize(new Dimension(columns * CELL_SIZE, rows * CELL_SIZE));
        this.setBackground(Color.WHITE);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {return;}
                int x = cellX(e);
                int y = cellY(e);
                if (!onField(x, y)) {return;}
                paintValue = !marks[x][y]; // the stroke does the same to every cell
                set(x, y);
                lastX = x;
                lastY = y;
                repaint();
            }

            @Override public void mouseDragged(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {return;}
                int x = Math.max(0, Math.min(columns - 1, cellX(e)));
                int y = Math.max(0, Math.min(rows - 1, cellY(e)));
                if (lastX < 0) {return;}
                line(lastX, lastY, x, y);
                lastX = x;
                lastY = y;
                repaint();
            }

            @Override public void mouseReleased(MouseEvent e) {lastX = -1;}
        };
        this.addMouseListener(mouse);
        this.addMouseMotionListener(mouse);
    }

    /** Copy of the drawing: marks[x][y]. */
    public boolean[][] getMarks() {
        boolean[][] copy = new boolean[this.columns][];
        for (int x = 0; x < this.columns; x++) {copy[x] = this.marks[x].clone();}
        return copy;
    }

    /** Replaces the drawing (marks[x][y], the size must be the same as the field). */
    public void setMarks(boolean[][] newMarks) {
        for (int x = 0; x < this.columns; x++) {System.arraycopy(newMarks[x], 0, this.marks[x], 0, this.rows);}
        this.repaint();
    }

    public void clear() {
        for (boolean[] column : this.marks) {java.util.Arrays.fill(column, false);}
        this.repaint();
    }

    private int cellX(MouseEvent e) {return Math.floorDiv(e.getX(), CELL_SIZE);}
    private int cellY(MouseEvent e) {return this.rows - 1 - Math.floorDiv(e.getY(), CELL_SIZE);}
    private boolean onField(int x, int y) {return x >= 0 && y >= 0 && x < this.columns && y < this.rows;}
    private void set(int x, int y) {if (this.onField(x, y)) {this.marks[x][y] = this.paintValue;}}

    /** Bresenham: the mouse can jump over several cells between two events, the line must stay unbroken. */
    private void line(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            this.set(x0, y0);
            if (x0 == x1 && y0 == y1) {break;}
            int e2 = 2 * err;
            if (e2 >= dy) {err += dy; x0 += sx;}
            if (e2 <= dx) {err += dx; y0 += sy;}
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(LINE_COLOR);
        for (int x = 0; x < this.columns; x++) {
            for (int y = 0; y < this.rows; y++) {
                if (this.marks[x][y]) {g.fillRect(x * CELL_SIZE, (this.rows - 1 - y) * CELL_SIZE, CELL_SIZE, CELL_SIZE);}
            }
        }
        g.setColor(Color.BLACK);
        for (int i = 0; i <= this.columns; i++) {g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, this.rows * CELL_SIZE);}
        for (int j = 0; j <= this.rows; j++) {g.drawLine(0, j * CELL_SIZE, this.columns * CELL_SIZE, j * CELL_SIZE);}
    }
}
