/**
 * 
 * AppData.java
 * 
 * Provides static methods for:
 * - Setting up application data directories based on OS
 * - Ensuring default assets are loaded
 * - Reading and writing CSV files
 * - Storing and removing map images
 * - Managing gallery photos for maps/sites
 * 
 * @author Vincent Iadarola
 * date 9/1/2025
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class AppData {
    private static final String APP_NAME = "Cypher Setup";
    private static Path root;

    /**
     * Resolves and sets the application data directory (root) based on the host OS.
     * Windows: %APPDATA%\Cypher Setup
     * macOS: ~/Library/Application Support/Cypher Setup
     * Linux/Unix: ~/.local/share/Cypher Setup
     * This method only computes and assigns the path; it does not create directories.
     */
    public static void setAppDataDir() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Path base;
        if (os.contains("win")) {
            base = Paths.get(System.getenv("APPDATA"));
        } else if (os.contains("mac")) {
            base = Paths.get(System.getProperty("user.home"), "Library", "Application Support");
        } else {
            base = Paths.get(System.getProperty("user.home"), ".local", "share");
        }

        root = base.resolve(APP_NAME);
    }

    /**
     * Ensures the app data folder exists and copies default assets from the classpath
     * the first time the app runs.
     * Calls setAppDataDir and creates root if missing.
     * Checks for a sentinel file DEFAULTS_LOADED.txt to avoid re-copying.
     * Reads /assets_index.txt from resources to know which files to copy.
     * Copies each listed resource (relative path) to the root directory.
     * Any exceptions are caught and printed; failures do not throw to the caller.
     */
    public static void ensureDefaults() {
        try {
            setAppDataDir();
            Files.createDirectories(root);

            if (Files.exists(root.resolve("DEFAULTS_LOADED.txt"))) return;

            List<String> entries;
            try (InputStream idx = AppData.class.getResourceAsStream("/assets_index.txt")) {
                if (idx == null) throw new FileNotFoundException("assets_index.txt not found in resources");
                entries = new BufferedReader(new InputStreamReader(idx)).lines()
                        .map(String::trim)
                        .filter(s -> !s.isEmpty() && !s.startsWith("#"))
                        .collect(Collectors.toList());
            }

            for (String rel : entries) {
                Path out = root.resolve(rel);
                Files.createDirectories(out.getParent());
                try (InputStream in = AppData.class.getResourceAsStream("/" + rel)) {
                    if (in == null) continue; // skip missing
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens a BufferedWriter to the CSV file at <root>/map_details.csv.
     * @param append if true, appends to the CSV; otherwise truncates/creates a new file
     * @return a BufferedWriter positioned according to append
     * @throws IOException if the file cannot be opened or created
     */
    public static BufferedWriter openCSV(boolean append) throws IOException {
        Path csv = root.resolve("map_details.csv");
        Files.createDirectories(csv.getParent());
        if (append) {
            return Files.newBufferedWriter(csv, StandardCharsets.UTF_8, CREATE, APPEND);
        } else {
            return Files.newBufferedWriter(csv, StandardCharsets.UTF_8, CREATE, TRUNCATE_EXISTING);
        }
    }

    /**
     * Opens a BufferedReader for the CSV file at <root>/map_details.csv.
     * @return a BufferedReader to read the CSV contents
     * @throws IOException if the file cannot be opened
     */
    public static BufferedReader readCSV() throws IOException {
        Path csv = root.resolve("map_details.csv");
        Files.createDirectories(csv.getParent());
        return Files.newBufferedReader(csv, StandardCharsets.UTF_8);
    }

    /**
     * Stores the base map image and per-site images for a given map into <root>/images/<mapName>/.
     * Files are written as:
     * - map.jpg
     * - siteA.jpg
     * - siteB.jpg
     * - siteC.jpg (only if siteCImg is non-null)
     * Existing files are overwritten.
     * @param mapName  the map name (directory under images/)
     * @param mapImg   path to the general map image
     * @param siteAImg path to the Site A image
     * @param siteBImg path to the Site B image
     * @param siteCImg path to the Site C image; may be null
     */
    public static void storeMapImgs(
        String mapName, 
        Path mapImg,
        Path siteAImg,
        Path siteBImg,
        Path siteCImg
    ) {
        try {
            Path dir = root.resolve("images").resolve(mapName);
            Files.createDirectories(dir);
            
            Files.copy(mapImg, dir.resolve("map.jpg"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(siteAImg, dir.resolve("siteA.jpg"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(siteBImg, dir.resolve("siteB.jpg"), StandardCopyOption.REPLACE_EXISTING);

            if (siteCImg != null) {
                Files.copy(siteCImg, dir.resolve("siteC.jpg"), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Recursively deletes the directory for a given map under <root>/images/.
     * Deletes children before parents. Missing directories are ignored.
     * @param mapName the map folder to remove
     * @throws NullPointerException if mapName is null
     */
    public static void removeMapFolder(String mapName) {
        if (mapName == null) throw new NullPointerException();

        Path dir = root.resolve("images").resolve(mapName);
        try {
            if (Files.exists(dir)) {
                Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            System.err.println("Failed to delete: " + path + " (" + e.getMessage() + ")");
                        }
                    });
            }
        } catch (IOException e) {
            System.err.println("Failed to delete: " + dir + " (" + e.getMessage() + ")");
        } catch (NullPointerException e) {
            System.err.println("Name was not set properly");
        }
    }

    /**
     * Builds the directory path for a gallery collection:
     * <root>/images/<mapName>/<SITE>_<type>
     * SITE is the uppercase site letter (e.g., A, B, C)
     * type is the lowercase GalleryType
     * @param mapName map name
     * @param site    site letter (e.g., 'A', 'B', 'C')
     * @param type    gallery category
     * @return the path to the gallery directory
     */
    private static Path galleryDir(String mapName, char site, GalleryType type) {
        String sType = type.toString().toLowerCase(Locale.ROOT); 
        char s = Character.toUpperCase(site);                   
        return root.resolve("images").resolve(mapName).resolve(s + "_" + sType);
    }

    /**
     * Adds a single image file to the specified gallery folder for a map and site.
     * Naming format: <map>_<SITE>_<type>_<index>.<ext> (e.g., ascent_A_trips_1.jpg).
     * The method auto-increments index until a free filename is found. The original file
     * extension is preserved if present; otherwise a generic .img is used.
     * @param type    the gallery category (e.g., TRIPS, ONEWAYS, CAMERAS)
     * @param mapName the map name
     * @param site    site letter (A/B/C)
     * @param img     the source image path to copy
     */
    public static void addGalleryPhoto(GalleryType type, String mapName, char site, Path img) {
        try {
            Path dir = galleryDir(mapName, site, type);
            Files.createDirectories(dir);

            String originalName = img.getFileName().toString();
            int dot = originalName.lastIndexOf('.');
            String ext = (dot >= 0) ? originalName.substring(dot).toLowerCase(Locale.ROOT) : ".img";

            String base = mapName + "_" + Character.toUpperCase(site) + "_" + type.toString().toLowerCase(Locale.ROOT);

            int idx = 1;
            Path target;
            do {
                target = dir.resolve(base + "_" + idx + ext);
                idx++;
            } while (Files.exists(target));

            Files.copy(img, target);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Lists image files for a given map/site/gallery combination, sorted by filename
     * and filtered to common image extensions.
     * @param mapName the map name
     * @param site    site letter (A/B/C)
     * @param type    gallery category
     * @return an immutable list of Path entries; empty if none or on error
     */
    public static java.util.List<Path> listGalleryPhotos(String mapName, char site, GalleryType type) {
        try {
            Path dir = galleryDir(mapName, site, type);
            if (Files.notExists(dir)) return java.util.List.of();
            try (var s = Files.list(dir)) {
                return s.filter(p -> {
                            String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                            return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".gif");
                        })
                        .sorted()
                        .collect(java.util.stream.Collectors.toList());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.List.of();
        }
    }

    /**
     * Deletes a single gallery image file.
     * @param img the image file to delete
     * @throws NullPointerException if img is null
     */
    public static void removeGalleryPhoto(Path img) {
        if (img == null) throw new NullPointerException("Reference is Null");

        try {
            if (!Files.exists(img)) throw new FileNotFoundException("File does exist");
            Files.delete(img);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the resolved application data root directory.
     * Call ensureDefaults or setAppDataDir first to make sure it's initialized.
     * @return the app data Path root, or null if not yet initialized
     */
    public static Path getRoot() { return root; }
}
