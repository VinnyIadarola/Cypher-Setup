/**
 * DeleteMapDialog.java
 * 
 * Provides a dialog for deleting a Valorant map from the application.
 * 
 * @author: Vincent Iadarola
 * Date: 9/1/2025
 */

import java.util.Objects;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DeleteMapDialog {

    /**
     * Displays a modal dialog to delete a selected map from the application.
     * 
     * @param owner     The parent stage for the dialog.
     * @param state     The application state containing the maps.
     * @param onDeleted A callback to run after successful deletion.
     */
    static void showAndDelete(Stage owner, AppState state, Runnable onDeleted) {
        Stage d = new Stage();
        d.initOwner(owner); 
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Delete Map");
        d.getIcons().add(new Image(Objects.requireNonNull(DeleteMapDialog.class.getResource("images/icon.png")).toExternalForm()));


        ComboBox<ValorantMap> maps = new ComboBox<>(state.maps);
        maps.setMaxWidth(Double.MAX_VALUE);
        TextField confirm = new TextField(); confirm.setPromptText("Type DELETE to confirm");
        Button delete = new Button("DELETE"); delete.setDisable(true);
        delete.disableProperty().bind(confirm.textProperty().isNotEqualTo("DELETE"));

        delete.setOnAction(e -> {
            String mapName = maps.getValue().getName();
            if (mapName == null) return;
            try {
                MapManager.deleteMap(mapName);
                onDeleted.run();
                state.reloadMaps();
                d.close();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Failed: " + ex.getMessage()).showAndWait();
            }
        });

        VBox root = new VBox(10, new Label("Select a map:"), maps, confirm, delete);
        root.setPadding(new Insets(12));
        root.setAlignment(Pos.CENTER_RIGHT);
        d.setScene(new Scene(root, 420, 180));
        d.showAndWait();
    }
}