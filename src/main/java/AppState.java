
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;


/**
 * AppState.java
 * 
 * Manages the application state for the Cypher-Setup project.
 * Handles map selection, site selection, gallery index, and content area size.
 * 
 * @author: Vincent Iadarola
 * Date: 9/1/2025
 */
public class AppState {
    javafx.collections.ObservableList<ValorantMap> maps = javafx.collections.FXCollections.observableArrayList();
    ValorantMap selectedMap;
    char selectedSite = 'A';
    int galleryIndex = 0;

    // Remember the content area's size across scenes
    final DoubleProperty contentW = new SimpleDoubleProperty(640);
    final DoubleProperty contentH = new SimpleDoubleProperty(420);

    /**
     * Reloads the list of maps from the MapManager.
     */
    void reloadMaps() {
        try { maps.setAll(MapManager.load()); } catch (Exception e) { e.printStackTrace(); }
    }
}