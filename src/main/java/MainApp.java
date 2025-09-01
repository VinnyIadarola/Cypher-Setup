/**
 * MainApp.java
 * 
 * Entry point for the Cypher Setup JavaFX application.
 * Handles UI navigation, scene management, and user interactions
 * for Valorant map setups, site selection, and gallery management.
 * 
 * @author: Vincent Iadarola
 * Date: 8/31/2025
 */
 
/**
 * MainApp class
 * 
 * Extends JavaFX Application. Manages the main window, scene transitions,
 * and persistent UI state. Integrates with AppState and AppData for
 * model and data operations.
 */
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;
    private final AppState state = new AppState();

    /**
     * Entry point for JavaFX application.
     * Initializes main window, loads default data, and shows title scene.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        this.stage = primaryStage;
        AppData.ensureDefaults();
        state.reloadMaps();
        stage.setTitle("Cypher Setups");
        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResource("images/icon.png")).toExternalForm()));

        stage.setMinWidth(600);
        stage.setMinHeight(400);

        Scene scene = titleScene();
        scene.getStylesheets().add(Objects.requireNonNull(
            getClass().getResource("/MainApp.css")).toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Creates the title scene with app name and start button.
     * @return Scene for the title screen.
     */
    private Scene titleScene() {
        VBox root = new VBox();
        root.getStyleClass().add("title-container");
        root.setAlignment(Pos.CENTER);

        Label title = new Label("Cypher Setups");
        title.getStyleClass().add("main-title");

        Label by = new Label("By Vincent Iadarola");
        by.getStyleClass().add("author-label");

        Button start = new Button("Start");
        start.getStyleClass().add("primary-button");
        start.setOnAction(e -> switchScene(mapSelectScene()));

        root.getChildren().addAll(title, by, start);
        return new Scene(root);
    }

    /**
     * Creates the map selection scene.
     * Displays available maps and preview image.
     * @return Scene for map selection.
     */
    private Scene mapSelectScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");

        // Left: maps list
        ListView<ValorantMap> list = new ListView<>(state.maps);
        list.getStyleClass().add("map-list");
        list.setCellFactory(v -> new MapCell());

        // Right: image preview
        ImageView preview = new ImageView();
        preview.getStyleClass().add("map-preview-image");
        preview.setPreserveRatio(true);
        preview.setSmooth(true);

        StackPane previewContainer = new StackPane(preview);
        previewContainer.getStyleClass().add("preview-container");

        applyPersistentContentSize(previewContainer);

        // Cap image to container
        preview.fitWidthProperty().bind(previewContainer.widthProperty().subtract(30));
        preview.fitHeightProperty().bind(previewContainer.heightProperty().subtract(30));

        // Default Ascent image (from model if possible)
        Image defaultAscent = null;
        ValorantMap ascentFromList = state.maps.stream()
                .filter(m -> "Ascent".equalsIgnoreCase(m.getName()))
                .findFirst().orElse(null);
        try {
            if (ascentFromList != null) defaultAscent = ascentFromList.getMapImage();
            else defaultAscent = new Image(Objects.requireNonNull(
                MainApp.class.getResource("/images/ascent/map.jpg")).toExternalForm());
        } catch (Exception ignored) {}
        if (defaultAscent != null) preview.setImage(defaultAscent);

        // Hover updates preview; last hovered "sticks"
        final ValorantMap[] lastHoveredMap = new ValorantMap[]{ascentFromList};
        list.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            var cell = list.lookup(".list-cell:hover");
            if (cell instanceof ListCell<?> lc) {
                @SuppressWarnings("unchecked")
                ValorantMap m = ((ListCell<ValorantMap>) lc).getItem();
                if (m != null) {
                    try { preview.setImage(m.getMapImage()); lastHoveredMap[0] = m; } catch (Exception ignored) {}
                }
            }
        });

        // Click -> select map A and go to site select
        list.setOnMouseClicked(e -> {
            ValorantMap selected = list.getSelectionModel().getSelectedItem();
            if (selected != null) {
                state.selectedMap = selected;
                state.selectedSite = 'A';
                switchScene(siteSelectScene());
            }
        });

        // Bottom actions
        HBox actions = new HBox();
        actions.getStyleClass().add("action-bar");
        actions.setAlignment(Pos.CENTER_RIGHT);
        Button add = new Button("Add Map"); add.getStyleClass().add("secondary-button");
        Button del = new Button("Delete Map"); del.getStyleClass().add("delete-button");
        add.setOnAction(e -> AddMapDialog.showAndAdd(stage, state, state::reloadMaps));
        del.setOnAction(e -> DeleteMapDialog.showAndDelete(stage, state, state::reloadMaps));
        actions.getChildren().addAll(add, del);

        root.setLeft(list);
        root.setCenter(previewContainer);
        root.setBottom(actions);
        return createStyledScene(root);
    }

    /**
     * Creates the site selection scene for the selected map.
     * Allows user to choose site A/B/C and preview site images.
     * @return Scene for site selection.
     */
    private Scene siteSelectScene() {
        ValorantMap map = state.selectedMap;
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");

        // Top bar
        HBox topBar = new HBox();
        topBar.getStyleClass().add("top-bar");
        Button back = new Button("← Back");
        back.getStyleClass().addAll("back-button", "secondary-button");
        back.setOnAction(e -> switchScene(mapSelectScene()));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label title = new Label(map.getName()); title.getStyleClass().add("page-title");
        topBar.getChildren().addAll(back, spacer, title);
        root.setTop(topBar);

        // Center image
        ImageView siteImg = new ImageView();
        siteImg.getStyleClass().add("site-preview-image");
        siteImg.setPreserveRatio(true);
        siteImg.setSmooth(true);

        StackPane siteContainer = new StackPane(siteImg);
        siteContainer.getStyleClass().add("site-container");

        applyPersistentContentSize(siteContainer);

        // Cap image to container
        siteImg.fitWidthProperty().bind(siteContainer.widthProperty().subtract(30));
        siteImg.fitHeightProperty().bind(siteContainer.heightProperty().subtract(30));

        try { siteImg.setImage(map.getSiteImage('A')); } catch (Exception ignored) {}
        root.setCenter(siteContainer);

        // Bottom site toggles
        ToggleGroup tg = new ToggleGroup();
        HBox siteButtons = new HBox();
        siteButtons.getStyleClass().add("site-buttons");
        siteButtons.setAlignment(Pos.CENTER);
        ToggleButton btnA = new ToggleButton("Site A"); btnA.getStyleClass().add("site-toggle"); btnA.setToggleGroup(tg); btnA.setSelected(true);
        ToggleButton btnB = new ToggleButton("Site B"); btnB.getStyleClass().add("site-toggle"); btnB.setToggleGroup(tg);
        siteButtons.getChildren().addAll(btnA, btnB);
        ToggleButton btnC = null;
        if (map.has3Sites()) {
            btnC = new ToggleButton("Site C"); btnC.getStyleClass().add("site-toggle"); btnC.setToggleGroup(tg);
            siteButtons.getChildren().add(btnC);
        }
        final char[] lastSitePreview = new char[]{'A'};
        btnA.setOnMouseEntered(e -> showSitePreview(siteImg, map, 'A', lastSitePreview));
        btnB.setOnMouseEntered(e -> showSitePreview(siteImg, map, 'B', lastSitePreview));
        if (btnC != null) btnC.setOnMouseEntered(e -> showSitePreview(siteImg, map, 'C', lastSitePreview));
        btnA.setOnAction(e -> goToGalleriesWithSite('A'));
        btnB.setOnAction(e -> goToGalleriesWithSite('B'));
        if (btnC != null) btnC.setOnAction(e -> goToGalleriesWithSite('C'));

        VBox bottom = new VBox(siteButtons);
        bottom.getStyleClass().add("bottom-container");
        bottom.setAlignment(Pos.CENTER);
        root.setBottom(bottom);

        return createStyledScene(root);
    }

    /**
     * Updates the site image preview for the given site.
     * @param siteImg ImageView to update
     * @param map ValorantMap object
     * @param site Site character ('A', 'B', 'C')
     * @param lastSitePreview Array holding last previewed site
     */
    private void showSitePreview(ImageView siteImg, ValorantMap map, char site, char[] lastSitePreview) {
        try { siteImg.setImage(map.getSiteImage(site)); lastSitePreview[0] = site; } catch (Exception ignored) {}
    }

    /**
     * Navigates to the gallery scene for the selected site.
     * @param site Site character ('A', 'B', 'C')
     */
    private void goToGalleriesWithSite(char site) {
        state.selectedSite = site;
        switchScene(galleryScene());
    }

    /**
     * Creates the gallery scene for the selected map and site.
     * Allows navigation and management of gallery images.
     * @return Scene for gallery view.
     */
    private Scene galleryScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-container");

        Button back = new Button("← Back");
        back.getStyleClass().addAll("back-button", "secondary-button");
        back.setOnAction(e -> switchScene(siteSelectScene()));

        HBox topRight = new HBox();
        topRight.getStyleClass().add("gallery-toggles");
        topRight.setAlignment(Pos.CENTER_RIGHT);

        ToggleGroup group = new ToggleGroup();
        ToggleButton tripsBtn = new ToggleButton("Trips"); tripsBtn.getStyleClass().add("gallery-toggle");
        ToggleButton onewaysBtn = new ToggleButton("Oneways"); onewaysBtn.getStyleClass().add("gallery-toggle");
        ToggleButton camerasBtn = new ToggleButton("Cameras"); camerasBtn.getStyleClass().add("gallery-toggle");

        tripsBtn.setToggleGroup(group); onewaysBtn.setToggleGroup(group); camerasBtn.setToggleGroup(group);
        tripsBtn.setSelected(true);
        topRight.getChildren().addAll(tripsBtn, onewaysBtn, camerasBtn);

        BorderPane topBar = new BorderPane();
        topBar.getStyleClass().add("gallery-top-bar");
        topBar.setLeft(back);
        topBar.setRight(topRight);
        root.setTop(topBar);

        ImageView iv = new ImageView();
        iv.getStyleClass().add("gallery-image");
        iv.setPreserveRatio(true);
        iv.setSmooth(true);

        StackPane imageContainer = new StackPane(iv);
        imageContainer.getStyleClass().add("gallery-container");

        applyPersistentContentSize(imageContainer);

        iv.fitWidthProperty().bind(imageContainer.widthProperty().subtract(30));
        iv.fitHeightProperty().bind(imageContainer.heightProperty().subtract(30));

        List<Path> current = new ArrayList<>();
        Map<ToggleButton, GalleryType> toggleType = new HashMap<>();
        toggleType.put(tripsBtn, GalleryType.TRIPS);
        toggleType.put(onewaysBtn, GalleryType.ONEWAYS);
        toggleType.put(camerasBtn, GalleryType.CAMERAS);

        Runnable refresh = () -> {
            Toggle sel = group.getSelectedToggle();
            GalleryType type = GalleryType.TRIPS;
            for (var e : toggleType.entrySet()) if (e.getKey() == sel) { type = e.getValue(); break; }

            current.clear();
            current.addAll(AppData.listGalleryPhotos(state.selectedMap.getName(), state.selectedSite, type));

            state.galleryIndex = 0;
            if (!current.isEmpty()) setImageSafe(iv, current.get(0)); else iv.setImage(null);
        };
        group.selectedToggleProperty().addListener((obs, o, n) -> refresh.run());

        Button prev = new Button("◀"); prev.getStyleClass().add("nav-button");
        Button next = new Button("▶"); next.getStyleClass().add("nav-button");
        prev.setOnAction(e -> {
            if (current.isEmpty()) return;
            state.galleryIndex = (state.galleryIndex - 1 + current.size()) % current.size();
            setImageSafe(iv, current.get(state.galleryIndex));
        });
        next.setOnAction(e -> {
            if (current.isEmpty()) return;
            state.galleryIndex = (state.galleryIndex + 1) % current.size();
            setImageSafe(iv, current.get(state.galleryIndex));
        });

        Button add = new Button("Add"); add.getStyleClass().add("secondary-button");
        Button del = new Button("Delete"); del.getStyleClass().add("delete-button");

        add.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            var file = fc.showOpenDialog(stage);
            if (file != null) {
                Toggle sel = group.getSelectedToggle();
                GalleryType type = GalleryType.TRIPS;
                for (var entry : toggleType.entrySet()) if (entry.getKey() == sel) { type = entry.getValue(); break; }

                AppData.addGalleryPhoto(type, state.selectedMap.getName(), state.selectedSite, file.toPath());

                refresh.run();
            }
        });
        del.setOnAction(e -> DeleteGalleryDialog.show(stage, () -> {
            if (!current.isEmpty()) { AppData.removeGalleryPhoto(current.get(state.galleryIndex)); refresh.run(); }
        }));

        HBox nav = new HBox(prev, next); nav.getStyleClass().add("navigation-controls"); nav.setAlignment(Pos.CENTER_LEFT);
        HBox manage = new HBox(add, del); manage.getStyleClass().add("management-controls"); manage.setAlignment(Pos.CENTER_RIGHT);

        BorderPane bottom = new BorderPane();
        bottom.getStyleClass().add("gallery-bottom-bar");
        bottom.setLeft(nav);
        bottom.setRight(manage);

        root.setCenter(imageContainer);
        root.setBottom(bottom);
        refresh.run();
        return createStyledScene(root);
    }

    /**
     * Sets the image of an ImageView safely from a file path.
     * @param iv ImageView to update
     * @param file Path to image file
     */
    private static void setImageSafe(ImageView iv, Path file) {
        try { iv.setImage(new Image(file.toUri().toString())); } catch (Exception ignored) {}
    }

    /**
     * Creates a styled scene with the given root pane.
     * Adds CSS stylesheet.
     * @param root BorderPane root node
     * @return Scene with applied stylesheet
     */
    private Scene createStyledScene(BorderPane root) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(
            getClass().getResource("/MainApp.css")).toExternalForm());
        return scene;
    }

    /**
     * Switches the current scene of the stage.
     * @param newScene Scene to display
     */
    private void switchScene(Scene newScene) {
        stage.setScene(newScene);  // Stage size stays as user set it
    }

    /**
     * Applies persistent sizing to a content container.
     * Remembers user-resized width/height using AppState.
     * @param contentContainer Region to apply sizing
     */
    private void applyPersistentContentSize(Region contentContainer) {
        contentContainer.setPrefSize(state.contentW.get(), state.contentH.get());
        contentContainer.setMinSize(220, 220); // safety floor for tiny windows

        contentContainer.widthProperty().addListener((o, ov, nv) -> {
            double w = nv == null ? 0 : nv.doubleValue();
            if (w > 0) state.contentW.set(w);
        });
        contentContainer.heightProperty().addListener((o, ov, nv) -> {
            double h = nv == null ? 0 : nv.doubleValue();
            if (h > 0) state.contentH.set(h);
        });

        contentContainer.prefWidthProperty().bind(state.contentW);
        contentContainer.prefHeightProperty().bind(state.contentH);
    }

    private static class MapCell extends ListCell<ValorantMap> {
        public MapCell() { getStyleClass().add("map-cell"); }
        @Override protected void updateItem(ValorantMap item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null : item.getName());
            if (empty || item == null) getStyleClass().removeAll("map-cell-filled");
            else getStyleClass().add("map-cell-filled");
        }
    }
}
