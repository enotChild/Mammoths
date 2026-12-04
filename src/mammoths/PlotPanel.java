package mammoths;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Simple line plot with auto-scaling axes (NetLogo plot with several pens).
 */
public class PlotPanel extends JPanel {
    private final String title;
    private final String[] names;
    private final Color[] colors;
    private final List<double[]> points;

    public PlotPanel(String title, String[] names, Color[] colors) {
        this.title = title;
        this.names = names;
        this.colors = colors;
        this.points = new ArrayList<>();
        this.setPreferredSize(new Dimension(355, 200));
        this.setBackground(Color.WHITE);
    }

    public void addPoint(double... values) {
        this.points.add(values);
        this.repaint();
    }

    public void clear() {
        this.points.clear();
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int left = 40, top = 22, right = 10, bottom = 20;
        int w = this.getWidth() - left - right;
        int h = this.getHeight() - top - bottom;

        g2.setColor(Color.BLACK);
        g2.drawString(this.title, left, 14);
        g2.drawRect(left, top, w, h);

        double max = 10;
        for (double[] p : this.points) {
            for (double v : p) {max = Math.max(max, v);}
        }
        g2.drawString(String.valueOf((int) max), 4, top + 10);
        g2.drawString("0", 28, top + h);
        g2.drawString(String.valueOf(Math.max(10, this.points.size())), left + w - 20, top + h + 14);

        int n = Math.max(10, this.points.size());
        for (int s = 0; s < this.names.length; s++) {
            g2.setColor(this.colors[s]);
            for (int i = 1; i < this.points.size(); i++) {
                int x1 = left + (i - 1) * w / n;
                int x2 = left + i * w / n;
                int y1 = top + h - (int) (this.points.get(i - 1)[s] / max * h);
                int y2 = top + h - (int) (this.points.get(i)[s] / max * h);
                g2.drawLine(x1, y1, x2, y2);
            }
            g2.drawString(this.names[s], left + 6 + s * 110, top + 14);
        }
    }
}
