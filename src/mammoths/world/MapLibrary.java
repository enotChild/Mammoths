package mammoths.world;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Folder with the maps made by the map editor: one "name.map" file per map.
 * Only maps that can be read for this world size count as available, so everything
 * this class lists can be opened both by the main window and by the editor.
 */
public class MapLibrary {
    private static final String EXTENSION = ".map";
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}_\\- ]{1,40}");
    private final Path directory;
    private final int width;
    private final int height;

    public MapLibrary(Path directory, int width, int height) {
        this.directory = directory;
        this.width = width;
        this.height = height;
    }

    public int getWidth() {return this.width;}
    public int getHeight() {return this.height;}

    /** Letters, digits, space, '_' and '-' (so the name cannot point out of the folder). */
    public static boolean isValidName(String name) {
        return name != null && name.equals(name.trim()) && NAME.matcher(name).matches();
    }

    public Path pathOf(String name) {
        if (!isValidName(name)) {throw new IllegalArgumentException("Wrong map name: '" + name + "'");}
        return this.directory.resolve(name + EXTENSION);
    }

    public boolean exists(String name) {return Files.isRegularFile(this.pathOf(name));}

    /** Names of all readable maps, sorted. A broken file is simply not in the list. */
    public List<String> listValid() {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(this.directory)) {return names;}
        try (Stream<Path> files = Files.list(this.directory)) {
            files.forEach(f -> {
                String file = f.getFileName().toString();
                if (!file.endsWith(EXTENSION)) {return;}
                String name = file.substring(0, file.length() - EXTENSION.length());
                if (!isValidName(name)) {return;}
                try {
                    LandMap.read(f, this.width, this.height);
                    names.add(name);
                } catch (IOException | IllegalArgumentException e) {
                    // not a valid map for this field, skip it
                }
            });
        } catch (IOException e) {
            return names;
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    /** @throws IllegalArgumentException wrong name or content, IOException the file cannot be read */
    public LandMap load(String name) throws IOException {
        return LandMap.read(this.pathOf(name), this.width, this.height);
    }

    public void save(String name, LandMap map) throws IOException {
        map.save(this.pathOf(name));
    }
}
