
/**
 * DeleteGalleryDialog.java
 * 
 * A simple dialog for confirming deletion of a gallery item.
 * 
 * @author: Vincent Iadarola
 * Date: 9/1/2025
 */
import java.util.Objects;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
public class DeleteGalleryDialog {

    /**
     * Shows the delete confirmation dialog.
     * 
     * @param owner    the parent stage
     * @param onDelete the action to perform on delete confirmation
     */
    static void show(Stage owner, Runnable onDelete) {
        Stage d = new Stage();
        d.initOwner(owner);
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle("Delete Gallery Item");
        d.getIcons().add(new Image(Objects.requireNonNull(DeleteGalleryDialog.class.getResource("images/icon.png")).toExternalForm()));

        TextField confirm = new TextField();
        confirm.setPromptText("Type DELETE then press button");
        Button ok = new Button("DELETE");
        ok.disableProperty().bind(confirm.textProperty().isNotEqualTo("DELETE"));
        ok.setOnAction(e -> {
            onDelete.run();
            d.close();
        });
        VBox root = new VBox(10, confirm, ok);
        root.setAlignment(Pos.CENTER_RIGHT);
        root.setPadding(new Insets(12));
        d.setScene(new Scene(root, 360, 120));
        d.showAndWait();
    }

    /**
     * Utility method to check if the confirmation text is valid.
     * 
     * @param text the input text
     * @return true if text equals "DELETE", false otherwise
     */
    public static boolean isConfirmationValid(String text) {
        return "DELETE".equals(text);
    }
}