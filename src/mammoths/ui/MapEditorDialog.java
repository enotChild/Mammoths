package mammoths.ui;

import mammoths.world.LandMap;
import mammoths.world.MapLibrary;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Tool for drawing a map by hand. The user draws a closed line and gives the map a name;
 * "Save" checks that the line is closed, turns the enclosed area into land and writes
 * "name.map" into the map library (an existing name is overwritten after a confirmation).
 * "Open" loads a saved map to edit it.
 */
public class MapEditorDialog extends JDialog {
    private final MapLibrary library;
    private final MapEditorPanel canvas;
    private final JTextField nameField = new JTextField(14);
    private final JComboBox<String> savedMaps = new JComboBox<>();

    /** onSaved gets the name the map was saved under. */
    public MapEditorDialog(Window owner, MapLibrary library, Consumer<String> onSaved) {
        super(owner, "Map editor", ModalityType.APPLICATION_MODAL);
        this.library = library;
        this.canvas = new MapEditorPanel(library.getWidth(), library.getHeight());
        this.reloadList();

        JButton open = new JButton("Open");
        open.addActionListener(e -> this.open());
        JButton save = new JButton("Save");
        save.addActionListener(e -> {
            String name = this.save();
            if (name != null) {
                onSaved.accept(name);
                this.dispose();
            }
        });
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> this.canvas.clear());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> this.dispose());

        JPanel tools = new JPanel();
        tools.setLayout(new BoxLayout(tools, BoxLayout.Y_AXIS));
        tools.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tools.add(new JLabel("<html>Draw a closed line with the left<br>mouse button (click or drag).<br>"
                + "Click on a drawn cell erases it.<br>The enclosed area becomes land.</html>"));

        JPanel nameRow = new JPanel(new BorderLayout(6, 0));
        nameRow.setBorder(BorderFactory.createTitledBorder("map name"));
        nameRow.add(this.nameField, BorderLayout.CENTER);
        tools.add(nameRow);

        JPanel openRow = new JPanel(new BorderLayout(6, 0));
        openRow.setBorder(BorderFactory.createTitledBorder("saved maps"));
        openRow.add(this.savedMaps, BorderLayout.CENTER);
        openRow.add(open, BorderLayout.EAST);
        tools.add(openRow);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 6));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        buttons.add(save);
        buttons.add(clear);
        buttons.add(cancel);
        tools.add(buttons);

        JPanel side = new JPanel(new BorderLayout());
        side.add(tools, BorderLayout.NORTH);
        this.add(this.canvas, BorderLayout.CENTER);
        this.add(side, BorderLayout.EAST);
        this.pack();
        this.setLocationRelativeTo(owner);
    }

    private void reloadList() {
        List<String> names = this.library.listValid();
        this.savedMaps.removeAllItems();
        for (String name : names) {this.savedMaps.addItem(name);}
    }

    /** Draws the saved map as an outline; warns if the editor cannot reproduce it exactly. */
    private void open() {
        String name = (String) this.savedMaps.getSelectedItem();
        if (name == null) {
            this.message("There are no saved maps yet.", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            LandMap map = this.library.load(name);
            boolean[][] outline = map.outline();
            if (!LandMap.fromOutline(outline).sameLandAs(map)) {
                int answer = JOptionPane.showConfirmDialog(this, "Map '" + name + "' has lakes or tiny islands (smaller than 3 cells).\n"
                        + "They cannot be drawn and will be lost if you save it again.\nOpen anyway?",
                        "Map editor", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (answer != JOptionPane.YES_OPTION) {return;}
            }
            this.canvas.setMarks(outline);
            this.nameField.setText(name);
        } catch (IOException | IllegalArgumentException e) {
            this.message("Cannot open '" + name + "': " + e.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Returns the name the map was saved under, or null if nothing was saved (the dialog stays open). */
    private String save() {
        String name = this.nameField.getText().trim();
        if (!MapLibrary.isValidName(name)) {
            this.message("Enter a map name: 1-40 letters, digits, spaces, '_' or '-'.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        LandMap map;
        try {
            map = LandMap.fromOutline(this.canvas.getMarks());
        } catch (IllegalArgumentException e) {
            this.message(e.getMessage() + "\nClose the line and try again.", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (this.library.exists(name)) {
            int answer = JOptionPane.showConfirmDialog(this, "Map '" + name + "' already exists. Overwrite it?",
                    "Map editor", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {return null;}
        }
        try {
            this.library.save(name, map);
            return name;
        } catch (IOException e) {
            this.message("Cannot write the map '" + name + "':\n" + e.getMessage(), JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void message(String text, int type) {
        JOptionPane.showMessageDialog(this, text, "Map editor", type);
    }
}
