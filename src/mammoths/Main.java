package mammoths;

import mammoths.simulation.Simulation;
import mammoths.ui.Window;

import javax.swing.SwingUtilities;

/**
 * Entry point of the application.
 */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Window(new Simulation()).setVisible(true));
    }
}
