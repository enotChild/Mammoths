package mammoths.ui;

import mammoths.creatures.Mammoth;
import mammoths.simulation.Simulation;
import mammoths.simulation.Population;
import mammoths.simulation.Parameters;
import mammoths.util.Config;

import java.awt.*;
import java.util.function.DoubleConsumer;
import javax.swing.*;

/**
 * Interface of the model: sliders, buttons, monitors, plots and the world view.
 */
public class Window extends JFrame {
    private static final String DEFAULT_MAP = "americas (default)";
    private final Simulation simulation;
    private final WorldPanel worldPanel;
    private final PlotPanel populationPlot;
    private final PlotPanel deathsPlot;
    private final JLabel yearsLabel;
    private final JLabel mammothsLabel;
    private final JLabel humansLabel;
    private final JToggleButton goButton;
    private final JComboBox<String> mapCombo = new JComboBox<>();
    private boolean updatingMaps;
    private final Timer timer;

    public Window(Simulation simulation) {
        super("Mammoths");
        this.simulation = simulation;
        this.worldPanel = new WorldPanel(simulation);
        this.populationPlot = new PlotPanel("Population", new String[]{"mammoths", "humans"},
                new Color[]{new Color(150, 75, 0), Color.BLACK});
        this.deathsPlot = new PlotPanel("Cause of Mammoth Deaths", new String[]{"humans", "climate"},
                new Color[]{Color.BLACK, Color.GRAY});
        this.yearsLabel = new JLabel();
        this.mammothsLabel = new JLabel();
        this.humansLabel = new JLabel();
        this.goButton = new JToggleButton("go");
        this.timer = new Timer(Config.getInt("window.timerDelayMs"), e -> this.goOnce());

        this.setLayout(new BorderLayout());
        this.add(this.createControls(), BorderLayout.WEST);
        this.add(this.worldPanel, BorderLayout.CENTER);
        this.add(this.createRightSide(), BorderLayout.EAST);
        this.refresh();

        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);
    }

    // ----- construction -----

    private JPanel createControls() {
        Parameters p = this.simulation.getParameters();
        JPanel panel = new JPanel();
        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 6));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("map"));
        this.mapCombo.addActionListener(e -> this.onMapSelected());
        this.mapCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, this.mapCombo.getPreferredSize().height));
        panel.add(this.mapCombo);
        panel.add(Box.createVerticalStrut(8));
        this.refreshMapList();
        this.addSlider(panel, "number-of-mammoths", "numberOfMammoths", p.getNumberOfMammoths(), v -> p.setNumberOfMammoths((int) v));
        this.addSlider(panel, "number-of-humans", "numberOfHumans", p.getNumberOfHumans(), v -> p.setNumberOfHumans((int) v));
        this.addSlider(panel, "human-speed", "humanSpeed", p.getHumanSpeed(), p::setHumanSpeed);
        this.addSlider(panel, "mammoth-speed", "mammothSpeed", p.getMammothSpeed(), p::setMammothSpeed);
        this.addSlider(panel, "mammoth-birth-rate", "mammothBirthRate", p.getMammothBirthRate(), p::setMammothBirthRate);
        this.addSlider(panel, "human-birth-rate", "humanBirthRate", p.getHumanBirthRate(), p::setHumanBirthRate);
        this.addSlider(panel, "odds-of-killing", "oddsOfKilling", p.getOddsOfKilling(), p::setOddsOfKilling);
        this.addSlider(panel, "climate-change-decay-chance", "climateChangeDecayChance", p.getClimateChangeDecayChance(), p::setClimateChangeDecayChance);

        JButton setup = new JButton("setup");
        setup.addActionListener(e -> this.doSetup());
        this.goButton.addActionListener(e -> {
            if (this.goButton.isSelected()) {this.timer.start();} else {this.timer.stop();}
        });

        JButton spawn = new JButton("spawn editor");
        spawn.addActionListener(e -> this.openSpawnEditor());
        JButton mapEditor = new JButton("map editor");
        mapEditor.addActionListener(e -> this.openMapEditor());

        grid.add(setup);
        grid.add(this.goButton);
        grid.add(spawn);
        grid.add(mapEditor);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, grid.getPreferredSize().height));
        panel.add(grid);

        return panel;
    }

    private JPanel createRightSide() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel monitors = new JPanel(new GridLayout(1, 3, 8, 0));
        monitors.add(this.createMonitor("years", this.yearsLabel));
        monitors.add(this.createMonitor("mammoths", this.mammothsLabel));
        monitors.add(this.createMonitor("humans", this.humansLabel));
        panel.add(monitors);
        panel.add(this.populationPlot);
        panel.add(this.deathsPlot);
        return panel;
    }

    private JPanel createMonitor(String name, JLabel value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBorder(BorderFactory.createTitledBorder(name));
        panel.add(value);
        return panel;
    }

    /** Slider with a label; range "min,max,step" is read from mammoths.properties (slider.<key>). */
    private void addSlider(JPanel parent, String name, String key, double initial, DoubleConsumer onChange) {
        double[] range = Config.getDoubles("slider." + key);
        double min = range[0];
        double max = range[1];
        double step = range[2];
        JLabel label = new JLabel(format(name, initial));
        JSlider slider = new JSlider((int) Math.round(min / step), (int) Math.round(max / step), (int) Math.round(initial / step));
        slider.addChangeListener(e -> {
            double value = Math.round(slider.getValue() * step * 1000) / 1000.0;
            label.setText(format(name, value));
            onChange.accept(value);
        });
        parent.add(label);
        parent.add(slider);
    }

    /** "name: value" with at most 3 decimals; Locale.ROOT keeps the decimal point independent of the OS language. */
    private static String format(String name, double value) {
        return name + ": " + String.format(java.util.Locale.ROOT, "%.3f", value).replaceAll("\\.?0+$", "");
    }

    // ----- running -----

    private void doSetup() {
        this.simulation.setup();
        this.populationPlot.clear();
        this.deathsPlot.clear();
        this.refresh();
    }

    /** Fills the list with the default map and every valid map of the library; the current one is selected. */
    private void refreshMapList() {
        this.updatingMaps = true;
        this.mapCombo.removeAllItems();
        this.mapCombo.addItem(DEFAULT_MAP);
        for (String name : this.simulation.getMapLibrary().listValid()) {this.mapCombo.addItem(name);}
        String current = this.simulation.getMapName();
        this.mapCombo.setSelectedItem(current == null ? DEFAULT_MAP : current);
        this.updatingMaps = false;
    }

    /** Choice in the list: the map replaces the field at once (new setup, spawn circle is recomputed). */
    private void onMapSelected() {
        String item = (String) this.mapCombo.getSelectedItem();
        if (this.updatingMaps || item == null) {return;}
        this.applyMap(DEFAULT_MAP.equals(item) ? null : item);
    }

    private void applyMap(String name) {
        try {
            this.simulation.useMap(name);
            this.doSetup();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Map", JOptionPane.ERROR_MESSAGE);
        }
        this.refreshMapList();
    }

    /** Opens the map tool; the map saved there is selected and applied at once. */
    private void openMapEditor() {
        this.timer.stop();
        this.goButton.setSelected(false);
        new MapEditorDialog(this, this.simulation.getMapLibrary(), this::applyMap).setVisible(true);
        this.refreshMapList(); // maps could have been saved even if the user did not apply one
    }

    /** Opens the spawn tool; saved circle is applied to the main field at once (new setup). */
    private void openSpawnEditor() {
        this.timer.stop();
        this.goButton.setSelected(false);
        new SpawnEditorDialog(this, this.simulation.getWorld(), this.simulation.getSpawnArea(), area -> {
            this.simulation.setSpawnArea(area);
            this.doSetup();
        }).setVisible(true);
    }

    private void goOnce() {
        this.simulation.go();
        Population pop = this.simulation.getPopulation();
        this.populationPlot.addPoint(pop.getMammothCount(), pop.getHumanCount());
        this.deathsPlot.addPoint(pop.getMammothsKilledByHumans(), pop.getMammothsKilledByClimateChange());
        this.refresh();
    }

    private void refresh() {
        Population pop = this.simulation.getPopulation();
        this.yearsLabel.setText(String.valueOf(this.simulation.getYears()));
        this.mammothsLabel.setText(String.valueOf(pop.getMammothCount()));
        this.humansLabel.setText(String.valueOf(pop.getHumanCount()));
        this.worldPanel.repaint();
    }
}
