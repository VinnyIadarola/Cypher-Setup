import java.nio.file.Path;

import javafx.scene.image.Image;


public final class ValorantMap {
    private final String name;
    private final boolean has3Sites;



    public ValorantMap(String name, boolean has3Sites) {
        this.name = name;
        this.has3Sites = has3Sites;
    }

    public String getName() { return name; }
    public boolean has3Sites() { return has3Sites;}


    public Image getMapImage() {
        Path path = AppData.getRoot().resolve("images").resolve(name.toLowerCase()).resolve("map.jpg");
        return new Image(path.toUri().toString());
    }

    public Image getSiteImage(char site) {
        site = Character.toUpperCase(site);
        if (site == 'C' && !has3Sites) {
            throw new IllegalArgumentException(name + " has no Site C");
        }

        Path path = AppData.getRoot().resolve("images").resolve(name.toLowerCase()).resolve("site" + site + ".jpg");
        return new Image(path.toUri().toString());
    }
}
