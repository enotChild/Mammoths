package mammoths.world;

import mammoths.util.Config;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Fills a World with land and ocean from a picture (NetLogo: import-a:pcolors).
 * Opaque pixels are land, transparent pixels are ocean.
 */
public class MapLoader {
    private static final double LAND_THRESHOLD = Config.getDouble("world.map.landThreshold");
    private final String resource;

    public MapLoader(String resource) {this.resource = resource;}

    public void loadInto(World world) {
        BufferedImage image = this.readImage();
        int w = image.getWidth();
        int h = image.getHeight();
        for (int x = 0; x < world.getWidth(); x++) {
            for (int y = 0; y < world.getHeight(); y++) {
                // cell (x, y) covers a block of pixels; y grows upwards in the world
                int x0 = x * w / world.getWidth();
                int x1 = Math.max(x0 + 1, (x + 1) * w / world.getWidth());
                int yTop = (world.getHeight() - 1 - y);
                int y0 = yTop * h / world.getHeight();
                int y1 = Math.max(y0 + 1, (yTop + 1) * h / world.getHeight());
                if (this.averageAlpha(image, x0, x1, y0, y1) >= LAND_THRESHOLD) {
                    world.getCell(x, y).setTerrain(TerrainType.LAND);
                }
            }
        }
    }

    private double averageAlpha(BufferedImage image, int x0, int x1, int y0, int y1) {
        double sum = 0;
        int count = 0;
        for (int i = x0; i < x1; i++) {
            for (int j = y0; j < y1; j++) {
                sum += (image.getRGB(i, j) >>> 24) / 255.0;
                count++;
            }
        }
        return sum / count;
    }

    private BufferedImage readImage() {
        try (InputStream in = MapLoader.class.getResourceAsStream(this.resource)) {
            if (in == null) {throw new IllegalStateException("Map not found: " + this.resource);}
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read map " + this.resource, e);
        }
    }
}
