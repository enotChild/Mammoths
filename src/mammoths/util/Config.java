package mammoths.util;


import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Static parameters of the model, loaded once from mammoths.properties
 */
public final class Config {
    private static final String FILE = "/mammoths/resources/mammoths.properties";
    private static final Properties PROPS = load();

    private Config() {}

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = Config.class.getResourceAsStream(FILE)) {
            if (in == null) {throw new IllegalStateException("Missing " + FILE);}
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + FILE, e);
        }
        return props;
    }

    public static String getString(String key) {
        String value = PROPS.getProperty(key);
        if (value == null) {throw new IllegalStateException("Missing property: " + key);}
        return value.trim();
    }

    public static int getInt(String key) {return Integer.parseInt(getString(key));}
    public static double getDouble(String key) {return Double.parseDouble(getString(key));}

    /** For "min,max,step" values (slider ranges). */
    public static double[] getDoubles(String key) {
        String[] parts = getString(key).split(",");
        double[] result = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {result[i] = Double.parseDouble(parts[i].trim());}
        return result;
    }
}
