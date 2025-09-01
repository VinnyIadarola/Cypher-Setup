/**
 * MapManager.java
 * 
 * Manages Valorant map data including loading, adding, and deleting maps.
 * Handles CSV file operations and image storage for maps.
 * 
 * @author: Vincent Iadarola
 * Date: 8/31/2025
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for managing Valorant maps.
 * Provides methods to load, add, and delete map data.
 */
public final class MapManager {

    /**
     * Loads all Valorant maps from the CSV file.
     * 
     * @return List of ValorantMap objects.
     * @throws Exception if an error occurs during file reading.
     */
    public static List<ValorantMap> load() throws Exception {
        List<ValorantMap> out = new ArrayList<>();
        try (BufferedReader br = AppData.readCSV()) {
            String line; boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.isBlank()) continue;

                String[] p = line.split(",", -1);
                String name = p[0].trim();
                boolean has3 = Boolean.parseBoolean(p[1].trim());
                out.add(new ValorantMap(name, has3));
            }
        }
        return out;
    }

    /**
     * Adds a new Valorant map to the CSV file and stores associated images.
     * 
     * @param map ValorantMap object to add.
     * @param mapImage Path to the map image.
     * @param siteAImage Path to site A image.
     * @param siteBImage Path to site B image.
     * @param siteCImage Path to site C image (nullable if map has less than 3 sites).
     * @throws Exception if an error occurs during file writing or image storage.
     */
    public static void addMap(
        ValorantMap map, 
        Path mapImage, 
        Path siteAImage, 
        Path siteBImage, 
        Path siteCImage
    ) throws Exception {
        try (BufferedWriter csvWriter = AppData.openCSV(true)) {
            String name = map.getName().substring(0, 1).toUpperCase()
                +  map.getName().substring(1).toLowerCase();

            csvWriter.append(name + ", " + map.has3Sites());
            csvWriter.newLine();
            csvWriter.flush();
        }

        siteCImage = (map.has3Sites()) ? siteCImage : null;
        
        AppData.storeMapImgs(
            map.getName(),
            mapImage,
            siteAImage,
            siteBImage,
            siteCImage
        );
    }

    /**
     * Deletes a Valorant map from the CSV file and removes its associated folder.
     * 
     * @param mapName Name of the map to delete.
     * @throws IOException if an error occurs during file operations.
     */
    public static void deleteMap(String mapName) throws IOException {
        List<String> lines;
        try (BufferedReader br = AppData.readCSV()) {
            lines = br.lines().toList();
            br.close();
        }

        List<String> updated = lines.stream()
            .filter(line -> !line.startsWith(mapName + ","))
            .toList();

        try (BufferedWriter bw = AppData.openCSV(false)) {
            for (String line : updated) {
                bw.write(line);
                bw.newLine();
            }
        }

        AppData.removeMapFolder(mapName);
    }
}
