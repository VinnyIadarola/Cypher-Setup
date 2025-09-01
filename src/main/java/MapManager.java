import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class MapManager {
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



    public static void deleteMap(ValorantMap map) throws IOException {
        try (BufferedReader br = AppData.readCSV();
            BufferedWriter bw = AppData.openCSV(false)) {

            List<String> lines = br.lines().toList();

            List<String> updated = lines.stream()
                .filter(line -> !line.startsWith(map.getName() + ","))
                .toList();

            for (String line : updated) {
                bw.write(line);
                bw.newLine();
            }


            bw.flush();
            bw.close();
            br.close();
        }   

        AppData.removeMapFolder(map.getName());
    }



    

}
