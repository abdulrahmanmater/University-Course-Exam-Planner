package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.services.CampusNavigationService;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * JavaFX screen: reads input, calls one service, renders the result.
 */
public class CampusNavigationView extends VBox {

    private final CampusNavigationService service;

    public CampusNavigationView() {
        this(null);
    }

    public CampusNavigationView(CampusNavigationService service) {
        this.service = service;
        buildPlaceholder();
    }

    private void buildPlaceholder() {
        getStyleClass().add("view-placeholder");
        setMaxWidth(820);
        setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Campus Navigation");
        title.getStyleClass().add("view-title");

        Label description = new Label(
                "Find routes between campus buildings and inspect campus connectivity."
        );
        description.getStyleClass().add("view-description");
        description.setWrapText(true);

        getChildren().addAll(title, description);
    }

    public void showRoute(String startBuildingId, String destinationBuildingId) {
        // TODO: show shortest path, total distance, BFS / DFS components and MST.
    }
}
