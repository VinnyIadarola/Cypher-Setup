/**
 * ValorantMap.java
 * 
 * Represents a map in Valorant with its name and site information.
 * Provides methods to retrieve map and site images.
 * 
 * @author: Vincent Iadarola
 * Date: 8/31/2025
 */
import java.nio.file.Path;

import javafx.scene.image.Image;


/**
 * The ValorantMap class encapsulates the properties and behaviors
 * of a Valorant map, including its name, site count, and image retrieval.
 */
public final class ValorantMap {
    private final String name;
    private final boolean has3Sites;

    /**
     * Constructs a ValorantMap with the specified name and site count.
     * 
     * @param name the name of the map
     * @param has3Sites true if the map has three sites, false otherwise
     */
    public ValorantMap(String name, boolean has3Sites) {
        this.name = name;
        this.has3Sites = has3Sites;
    }

    /**
     * Simple getter
     * 
     * @return the map name
     */
    public String getName() { return name; }

    /**
     * Simple getter
     * 
     * @return true if the map has three sites, false otherwise
     */
    public boolean has3Sites() { return has3Sites; }

    /**
     * Retrieves the image of the map.
     * 
     * @return the map image
     */
    public Image getMapImage() {
        Path path = AppData.getRoot().resolve("images").resolve(name.toLowerCase()).resolve("map.jpg");
        return new Image(path.toUri().toString());
    }

    /**
    * Retrieves the image for a specific site. 
    * 
    * @param site the site character ('A', 'B', or 'C') Assumes only those cases will ever occur
    * @return the site image
    * @throws IllegalArgumentException if Site C is requested on a map without three sites
    */
    public Image getSiteImage(char site) {
        site = Character.toUpperCase(site);
        if (site == 'C' && !has3Sites) {
            throw new IllegalArgumentException(name + " has no Site C");
        }

        Path path = AppData.getRoot().resolve("images").resolve(name.toLowerCase()).resolve("site" + site + ".jpg");
        return new Image(path.toUri().toString());
    }

    /**
    * Returns the string representation of the map.
    * 
    * @return the map name
    */
    @Override
    public String toString() {
        return name;
    }
}
