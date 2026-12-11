package mammoths.world;

import mammoths.util.RandomUtil;

import java.awt.Color;

/**
 * Kind of a patch. NetLogo: blue = ocean, green = land, green + 3 = land hit by climate change.
 */
public enum TerrainType {
    OCEAN(new Color(50, 92, 168), false),
    LAND(new Color(89, 176, 60), true),
    DEGRADED_LAND(new Color(188, 223, 177), true);

    private final Color color;
    private final boolean land;

    TerrainType(Color color, boolean land) {
        this.color = color;
        this.land = land;
    }

    public Color getColor() {return this.color;}
    public boolean isLand() {return this.land;}

    /** NetLogo: blue - 0.25 - random-float 0.25 (slightly darker blue). */
    public static Color randomOceanColor() {
        double factor = 1.0 - 0.2 * (0.25 + RandomUtil.nextFloat(0.25));
        Color base = OCEAN.color;
        return new Color((int) (base.getRed() * factor),
                (int) (base.getGreen() * factor),
                (int) (base.getBlue() * factor));
    }
}
