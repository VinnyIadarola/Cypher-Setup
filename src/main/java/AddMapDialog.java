/**
 * AddMapDialog.java
 *
 * This class provides a modal dialog for adding a new Valorant map to the application.
 * The dialog allows the user to input the map name, select the number of sites (2 or 3),
 * and choose image files for the map and each site. Upon completion, the map is added
 * to the application's state via the MapManager.
 *
 * Dependencies:
 * - JavaFX for UI components and dialogs
 * - AppState and MapManager for application state management
 * - ValorantMap for map data representation
 */

/**
 * A utility class for displaying a modal dialog to add a new Valorant map.
 * The dialog collects the map name, number of sites, and image files for the map and sites.
 * On successful input, the map is added to the application's state and the provided callback is executed.
 */
import java.nio.file.Path;
import java.util.Objects;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

class AddMapDialog {
    static void showAndAdd(Stage owner, AppState state, Runnable onAdded) {
        Stage d = new Stage();
        d.initOwner(owner); 
        d.initModality(Modality.APPLICATION_MODAL); 
        d.setTitle("Add Map");
        d.getIcons().add(new Image(Objects.requireNonNull(AddMapDialog.class.getResource("images/icon.png")).toExternalForm()));


        TextField name = new TextField(); name.setPromptText("Map name (e.g., Ascent)");
        ToggleGroup sitesTG = new ToggleGroup();
        RadioButton two = new RadioButton("2 sites"); two.setToggleGroup(sitesTG); two.setSelected(true);
        RadioButton three = new RadioButton("3 sites"); three.setToggleGroup(sitesTG);

        FileChooser fc = new FileChooser();
        Button pickMap = new Button("Pick Map Image"); Label mapL = new Label("none");
        Button pickA = new Button("Pick Site A Image"); Label aL = new Label("none");
        Button pickB = new Button("Pick Site B Image"); Label bL = new Label("none");
        Button pickC = new Button("Pick Site C Image"); Label cL = new Label("none"); pickC.setDisable(true);

        final Path[] mapP = new Path[1];
        final Path[] aP = new Path[1];
        final Path[] bP = new Path[1];
        final Path[] cP = new Path[1];

        pickMap.setOnAction(e -> { var f = fc.showOpenDialog(d); if (f!=null){ mapP[0]=f.toPath(); mapL.setText(f.getName()); }});
        pickA.setOnAction(e -> { var f = fc.showOpenDialog(d); if (f!=null){ aP[0]=f.toPath(); aL.setText(f.getName()); }});
        pickB.setOnAction(e -> { var f = fc.showOpenDialog(d); if (f!=null){ bP[0]=f.toPath(); bL.setText(f.getName()); }});
        pickC.setOnAction(e -> { var f = fc.showOpenDialog(d); if (f!=null){ cP[0]=f.toPath(); cL.setText(f.getName()); }});
        sitesTG.selectedToggleProperty().addListener((o,old,v)-> pickC.setDisable(v==two));

        Button save = new Button("Save");
        save.setOnAction(e -> {
            try {
                boolean has3 = three.isSelected();
                ValorantMap vm = new ValorantMap(name.getText().trim(), has3);
                MapManager.addMap(vm, mapP[0], aP[0], bP[0], has3 ? cP[0] : null);
                onAdded.run();
                d.close();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Failed to add: " + ex.getMessage()).showAndWait();
            }
        });
        save.disableProperty().bind(
                name.textProperty().isEmpty()
                        .or(pickMap.disableProperty())
        );

        GridPane grid = new GridPane();
        grid.setHgap(8); grid.setVgap(8);
        grid.addRow(0, new Label("Name:"), name);
        grid.addRow(1, two, three);
        grid.addRow(2, pickMap, mapL);
        grid.addRow(3, pickA, aL);
        grid.addRow(4, pickB, bL);
        grid.addRow(5, pickC, cL);

        VBox root = new VBox(12, grid, save);
        root.setPadding(new Insets(12));
        root.setAlignment(Pos.CENTER_RIGHT);
        d.setScene(new Scene(root));
        d.showAndWait();
    }
}
