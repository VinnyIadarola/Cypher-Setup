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
                if (Files.notExists(out)) {
                    Files.createDirectories(out.getParent());
                    try (InputStream in = AppData.class.getResourceAsStream("/" + rel)) {
                        if (in == null) continue; // skip missing
                        Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }





    public static BufferedWriter openCSV(boolean append) throws IOException {
        Path csv = root.resolve("map_details.csv");
        Files.createDirectories(csv.getParent());
        if (append) {
            return Files.newBufferedWriter(csv, StandardCharsets.UTF_8, CREATE, APPEND);
        } else {
            return Files.newBufferedWriter(csv, StandardCharsets.UTF_8, CREATE, TRUNCATE_EXISTING);
        }
    }

    public static BufferedReader readCSV() throws IOException {
        Path csv = root.resolve("map_details.csv");
        Files.createDirectories(csv.getParent());
        return Files.newBufferedReader(csv, StandardCharsets.UTF_8);

    }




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

            if(siteCImg != null) 
                Files.copy(siteCImg, dir.resolve("siteC.jpg"), StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    



    public static void removeMapFolder(
        String mapName
    ) {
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


    private static Path galleryDir(String mapName, char site, GalleryType type) {
        String sType = type.toString().toLowerCase(Locale.ROOT); 
        char s = Character.toUpperCase(site);                   
        return root.resolve("images").resolve(mapName).resolve(s + "_" + sType);
    }


    public static void addGalleryPhoto(GalleryType type, String mapName, char site, Path img) {
        try {
            Path dir = galleryDir(mapName, site, type);
            Files.createDirectories(dir);

            String originalName = img.getFileName().toString();
            int dot = originalName.lastIndexOf('.');
            String ext = (dot >= 0) ? originalName.substring(dot).toLowerCase(Locale.ROOT) : ".img";

            // e.g., ascent_A_trips_1.jpg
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
        } catch (Exception e) { e.printStackTrace(); return java.util.List.of(); }
    }



    public static void removeGalleryPhoto(Path img) {
        if (img == null) throw new NullPointerException("Reference is Null");

        try {
            if (!Files.exists(img)) throw new FileNotFoundException("File does exist");
            Files.delete(img);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Path getRoot() { return root; }


}

