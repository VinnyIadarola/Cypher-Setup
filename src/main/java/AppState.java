
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;


public class AppState {
    javafx.collections.ObservableList<ValorantMap> maps = javafx.collections.FXCollections.observableArrayList();
    ValorantMap selectedMap;
    char selectedSite = 'A';
    int galleryIndex = 0;

    // Remember the content area's size across scenes
    final DoubleProperty contentW = new SimpleDoubleProperty(640);
    final DoubleProperty contentH = new SimpleDoubleProperty(420);

    void reloadMaps() {
        try { maps.setAll(MapManager.load()); } catch (Exception e) { e.printStackTrace(); }
    }
}