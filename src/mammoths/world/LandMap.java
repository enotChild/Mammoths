package mammoths.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Land / ocean mask of the field, e.g. made by the map editor.
 * Coordinates are like in World: x to the east, y to the north.
 *
 * Text file format (*.map, see LandType for the characters):
 *   lines starting with '#' (or ';') are comments, then "height" lines of "width" characters,
 *   the first line is the northern row; 'X' = land, '.' = ocean.
 */
public class LandMap {

    private final int width;
    private final int height;
    private final boolean[][] land;

    public LandMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.land = new boolean[width][height];
    }

    public int getWidth() {return this.width;}
    public int getHeight() {return this.height;}
    public boolean isLand(int x, int y) {return x >= 0 && y >= 0 && x < this.width && y < this.height && this.land[x][y];}
    public void setLand(int x, int y, boolean value) {this.land[x][y] = value;}

    /**
     * Land from a hand-drawn outline: marks[x][y] is true for a drawn cell.
     * What the line closes is land (together with the line itself), everything that
     * can be reached from the edge of the field without crossing the line is ocean.
     * Lines that enclose nothing and are not connected to a closed figure (stray strokes) are ignored.
     *
     * @throws IllegalArgumentException if the drawing encloses no area (line is not closed)
     */
    public static LandMap fromOutline(boolean[][] marks) {
        int w = marks.length;
        int h = marks[0].length;
        // outside = reachable from the edge over empty cells; 4 directions, so a diagonal line is a wall
        boolean[][] outside = new boolean[w][h];
        Deque<int[]> queue = new ArrayDeque<>();
        for (int x = 0; x < w; x++) {
            visit(marks, outside, queue, x, 0);
            visit(marks, outside, queue, x, h - 1);
        }
        for (int y = 0; y < h; y++) {
            visit(marks, outside, queue, 0, y);
            visit(marks, outside, queue, w - 1, y);
        }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            for (int[] d : dirs) {visit(marks, outside, queue, c[0] + d[0], c[1] + d[1]);}
        }

        boolean[][] inside = new boolean[w][h];
        boolean any = false;
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                inside[x][y] = !marks[x][y] && !outside[x][y];
                any |= inside[x][y];
            }
        }
        if (!any) {throw new IllegalArgumentException("The line is not closed: it does not enclose any area.");}

        // land = inside + the line cells that touch it + whatever is drawn onto them (a tail, a peninsula)
        LandMap map = new LandMap(w, h);
        Deque<int[]> grow = new ArrayDeque<>();
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (inside[x][y]) {
                    map.land[x][y] = true;
                } else if (marks[x][y] && touches(inside, x, y)) {
                    map.land[x][y] = true;
                    grow.add(new int[]{x, y});
                }
            }
        }
        while (!grow.isEmpty()) {
            int[] c = grow.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    int nx = c[0] + dx;
                    int ny = c[1] + dy;
                    if (nx >= 0 && ny >= 0 && nx < w && ny < h && marks[nx][ny] && !map.land[nx][ny]) {
                        map.land[nx][ny] = true;
                        grow.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return map;
    }

    private static void visit(boolean[][] marks, boolean[][] outside, Deque<int[]> queue, int x, int y) {
        if (x < 0 || y < 0 || x >= marks.length || y >= marks[0].length) {return;}
        if (marks[x][y] || outside[x][y]) {return;}
        outside[x][y] = true;
        queue.add(new int[]{x, y});
    }

    /** True if one of the 8 neighbours is marked as inside (so the line cell belongs to the figure). */
    private static boolean touches(boolean[][] inside, int x, int y) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && ny >= 0 && nx < inside.length && ny < inside[0].length && inside[nx][ny]) {return true;}
            }
        }
        return false;
    }

    public boolean hasLand() {
        for (boolean[] column : this.land) {
            for (boolean cell : column) {if (cell) {return true;}}
        }
        return false;
    }

    /** Same size and the same land everywhere. */
    public boolean sameLandAs(LandMap other) {
        return this.width == other.width && this.height == other.height && java.util.Arrays.deepEquals(this.land, other.land);
    }

    /**
     * Drawing that gives this map back through fromOutline: land cells that touch ocean
     * (or the edge of the field). Lakes and islands smaller than 3 cells cannot be drawn this way,
     * see sameLandAs.
     */
    public boolean[][] outline() {
        boolean[][] marks = new boolean[this.width][this.height];
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {
                marks[x][y] = this.land[x][y]
                        && !(this.isLand(x + 1, y) && this.isLand(x - 1, y) && this.isLand(x, y + 1) && this.isLand(x, y - 1));
            }
        }
        return marks;
    }

    /** Puts the land on the world (the world is expected to be all ocean). */
    public void applyTo(World world) {
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {
                if (this.land[x][y]) {world.getCell(x, y).setTerrain(TerrainType.LAND);}
            }
        }
    }

    // ----- text format -----

    public String toText() {
        char comment = LandType.COMMENTS.name;
        StringBuilder sb = new StringBuilder();
        sb.append(comment).append(" Mammoths map ").append(this.width).append('x').append(this.height).append('\n');
        sb.append(comment).append(' ').append(LandType.LEND.name).append(" = land, ").append(LandType.OCEAN.name)
                .append(" = ocean, first line is the north\n");
        sb.append(comment).append(" DON`T EDIT BY HAND. ONLY FOR PROGRAM LandMap.java\n");
        for (int y = this.height - 1; y >= 0; y--) {
            for (int x = 0; x < this.width; x++) {sb.append(this.land[x][y] ? LandType.LEND.name : LandType.OCEAN.name);}
            sb.append('\n');
        }
        return sb.toString();
    }

    public void save(Path file) throws IOException {
        if (file.getParent() != null) {Files.createDirectories(file.getParent());}
        Files.writeString(file, this.toText());
    }

    /** @throws IllegalArgumentException if the text is not a map of exactly width x height */
    public static LandMap parse(List<String> lines, int width, int height) {
        List<String> rows = new java.util.ArrayList<>();
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty() || t.charAt(0) == LandType.COMMENTS.name || t.charAt(0) == ';') {continue;}
            rows.add(t);
        }
        if (rows.size() != height) {throw new IllegalArgumentException("map has " + rows.size() + " rows, expected " + height);}
        LandMap map = new LandMap(width, height);
        for (int row = 0; row < rows.size(); row++) {
            String line = rows.get(row);
            if (line.length() != width) {
                throw new IllegalArgumentException("row " + (row + 1) + " has " + line.length() + " characters, expected " + width);
            }
            int y = height - 1 - row; // first row is the north
            for (int x = 0; x < width; x++) {
                char c = line.charAt(x);
                if (c != LandType.LEND.name && c != LandType.OCEAN.name) {
                    throw new IllegalArgumentException("row " + (row + 1) + ": unknown character '" + c + "'");
                }
                map.land[x][y] = c == LandType.LEND.name;
            }
        }
        return map;
    }

    /** @throws IllegalArgumentException wrong content, IOException the file cannot be read */
    public static LandMap read(Path file, int width, int height) throws IOException {
        return parse(Files.readAllLines(file), width, height);
    }
}
