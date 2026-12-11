package mammoths.ui;

import mammoths.simulation.SpawnArea;
import mammoths.world.Cell;
import mammoths.world.World;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.function.Consumer;
import javax.swing.*;

/**
 * Tool for the spawn of humans: shows the field and lets the user change the radius
 * and the centre (x, y) of the spawn circle. The centre has to be on land.
 * "Save" gives the new circle to the main window, "Cancel" drops the changes.
 */
public class SpawnEditorDialog extends JDialog {
    private final World world;
    private final SpawnPreviewPanel preview;
    private final JSpinner xSpinner;
    private final JSpinner ySpinner;
    private final JSpinner radiusSpinner;
    private final JLabel infoLabel = new JLabel();
    private SpawnArea area;
    private final SpawnArea startArea;
    private boolean updating;

    public SpawnEditorDialog(Window owner, World world, SpawnArea initial, Consumer<SpawnArea> onSave) {
        super(owner, "Human spawn", ModalityType.APPLICATION_MODAL);
        this.world = world;
        this.area = initial;
        this.startArea = initial;
        this.preview = new SpawnPreviewPanel(world, initial);
        int max = world.getWidth() - 1;
        this.xSpinner = new JSpinner(new SpinnerNumberModel(initial.getCenterX(), 0, max, 1));
        this.ySpinner = new JSpinner(new SpinnerNumberModel(initial.getCenterY(), 0, world.getHeight() - 1, 1));
        this.radiusSpinner = new JSpinner(new SpinnerNumberModel(initial.getRadius(), 0.0, (double) world.getWidth(), 1.0));

        this.xSpinner.addChangeListener(e -> this.onCenterTyped());
        this.ySpinner.addChangeListener(e -> this.onCenterTyped());
        this.radiusSpinner.addChangeListener(e -> {
            if (this.updating) {return;}
            this.area = this.area.withRadius(((Number) this.radiusSpinner.getValue()).doubleValue());
            this.refresh();
        });
        this.preview.setOnCenterPicked(this::setCenter);

        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            onSave.accept(this.area);
            this.dispose();
        });
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> this.dispose());

        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> this.resetCenter());

        JPanel tools = new JPanel();
        tools.setLayout(new BoxLayout(tools, BoxLayout.Y_AXIS));
        tools.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tools.add(new JLabel("Click on the map or type the centre:", SwingConstants.RIGHT));
        JPanel fields = new JPanel(new GridLayout(3, 2, 8, 6));
        fields.add(new JLabel("centre x"));
        fields.add(this.xSpinner);
        fields.add(new JLabel("centre y"));
        fields.add(this.ySpinner);
        fields.add(new JLabel("radius"));
        fields.add(this.radiusSpinner);
        tools.add(fields);
        tools.add(this.infoLabel);
        JPanel  FirsLayer = new JPanel(new GridLayout(1, 2, 8, 0));
        JPanel SecondLayer = new JPanel(new GridLayout(1, 2, 8, 0));
        FirsLayer.add(save);
        FirsLayer.add(cancel);
        SecondLayer.add(reset);
        tools.add(FirsLayer);
        tools.add(SecondLayer);

        this.add(this.preview, BorderLayout.CENTER);
        // NORTH keeps the tools at their own height (otherwise the spinners stretch over the whole window)
        JPanel side = new JPanel(new BorderLayout());
        side.add(tools, BorderLayout.NORTH);
        this.add(side, BorderLayout.EAST);
        this.refresh();
        this.pack();
        this.setLocationRelativeTo(owner);
    }


    /** Typed centre: ocean (or out of the field) is refused and the old value comes back. */
    private void onCenterTyped() {
        if (this.updating) {return;}
        this.setCenter(((Number) this.xSpinner.getValue()).intValue(), ((Number) this.ySpinner.getValue()).intValue());
    }

    private void setCenter(int x, int y) {
        Cell cell = this.world.getCell(x, y);
        if (cell == null || !cell.isLand()) {
            JOptionPane.showMessageDialog(this, "The centre (" + x + ", " + y + ") is in the water. Choose a point on land.",
                    "Human spawn", JOptionPane.WARNING_MESSAGE);
            this.refresh();
            return;
        }
        this.area = this.area.withCenter(x, y);
        this.refresh();
    }

// bug:
// If we are close the SpawnEditorDialog window,
// the button will no longer reset the settings to the default values specified in the .properties file.
    private void resetCenter() {
        this.area = this.startArea;
        this.refresh();
    }


    /** Spinners and picture show the current circle. */
    private void refresh() {
        this.updating = true;
        this.xSpinner.setValue(this.area.getCenterX());
        this.ySpinner.setValue(this.area.getCenterY());
        this.radiusSpinner.setValue(this.area.getRadius());
        this.updating = false;
        this.infoLabel.setText("land cells in the circle: " + this.area.landCells(this.world).size());
        this.preview.setArea(this.area);
    }
}
