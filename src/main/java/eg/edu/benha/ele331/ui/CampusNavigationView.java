package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Building;
import eg.edu.benha.ele331.model.Road;
import eg.edu.benha.ele331.services.CampusNavigationService;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * JavaFX screen: lets the user choose two campus buildings and shows the route
 * returned by the existing {@link CampusNavigationService} and shortest-path
 * implementation.
 */
public class CampusNavigationView extends VBox {

    private enum RouteState {
        IDLE,
        FOUND,
        SAME_BUILDING,
        NO_ROUTE,
        ERROR
    }

    private final CampusNavigationService providedService;
    private CampusNavigationService service;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);
    private final ComboBox<Building> startSelector = new ComboBox<>();
    private final ComboBox<Building> destinationSelector = new ComboBox<>();

    private final List<Building> buildings = new ArrayList<>();
    private final Map<String, Building> buildingsById = new LinkedHashMap<>();

    private boolean updatingSelectors;
    private String selectedStartId;
    private String selectedDestinationId;
    private int roadCount;

    private RouteState routeState = RouteState.IDLE;
    private RouteResult route;
    private String routeErrorMessage;
    private String serviceErrorMessage;

    public CampusNavigationView() {
        this(null);
    }

    public CampusNavigationView(CampusNavigationService service) {
        this.providedService = service;
        this.service = service;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add("dashboard-content");

        scrollPane.getStyleClass().add("dashboard-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        configureSelector(startSelector, "Select starting building");
        configureSelector(destinationSelector, "Select destination building");

        getChildren().add(scrollPane);
        refresh();
    }

    /**
     * Reloads campus data, rebuilds the navigation service, and clears any
     * previously displayed route.
     */
    public void refresh() {
        loadData();
        prepareService();
        applySelectionState();

        routeState = RouteState.IDLE;
        route = null;
        routeErrorMessage = null;

        rebuildContent();
    }

    /**
     * Selects the given buildings and calculates the route between them.
     */
    public void showRoute(String startBuildingId, String destinationBuildingId) {
        refresh();

        Building start = startBuildingId == null ? null : buildingsById.get(startBuildingId);
        Building destination = destinationBuildingId == null
                ? null
                : buildingsById.get(destinationBuildingId);

        if (buildings.isEmpty()) {
            routeState = RouteState.ERROR;
            routeErrorMessage = "No building data is loaded, so a route cannot be calculated.";
            rebuildContent();
            return;
        }

        if (start == null || destination == null) {
            List<String> missing = new ArrayList<>();
            if (start == null) {
                missing.add(startBuildingId == null ? "null" : "\"" + startBuildingId + "\"");
            }
            if (destination == null) {
                missing.add(destinationBuildingId == null
                        ? "null"
                        : "\"" + destinationBuildingId + "\"");
            }
            routeState = RouteState.ERROR;
            routeErrorMessage = "Unknown building reference: "
                    + String.join(", ", missing) + ".";
            rebuildContent();
            return;
        }

        updatingSelectors = true;
        startSelector.setValue(start);
        destinationSelector.setValue(destination);
        updatingSelectors = false;

        selectedStartId = start.buildingId();
        selectedDestinationId = destination.buildingId();

        findRoute();
    }

    private void loadData() {
        buildings.clear();
        buildingsById.clear();

        Building[] loadedBuildings = DataLoader.buildings();
        if (loadedBuildings != null) {
            for (Building building : loadedBuildings) {
                if (building == null) {
                    continue;
                }
                buildings.add(building);
                if (building.buildingId() != null && !buildingsById.containsKey(building.buildingId())) {
                    buildingsById.put(building.buildingId(), building);
                }
            }
        }

        Road[] loadedRoads = DataLoader.roads();
        roadCount = loadedRoads == null ? 0 : loadedRoads.length;
    }

    private void prepareService() {
        serviceErrorMessage = null;

        if (providedService != null) {
            service = providedService;
            return;
        }

        if (buildings.isEmpty()) {
            service = null;
            return;
        }

        try {
            service = new CampusNavigationService();
        } catch (RuntimeException error) {
            service = null;
            serviceErrorMessage = describe(error);
        }
    }

    private void applySelectionState() {
        Building start = buildingsById.get(selectedStartId);
        if (start == null && !buildings.isEmpty()) {
            start = buildings.get(0);
        }

        Building destination = buildingsById.get(selectedDestinationId);
        if (destination == null && buildings.size() > 1) {
            destination = buildings.get(1);
        }
        if (destination == null) {
            destination = start;
        }

        selectedStartId = start == null ? null : start.buildingId();
        selectedDestinationId = destination == null ? null : destination.buildingId();

        boolean disabled = buildings.size() < 2 || service == null;

        updatingSelectors = true;
        startSelector.getItems().setAll(buildings);
        destinationSelector.getItems().setAll(buildings);
        startSelector.setValue(start);
        destinationSelector.setValue(destination);
        startSelector.setDisable(disabled);
        destinationSelector.setDisable(disabled);
        updatingSelectors = false;
    }

    private void configureSelector(ComboBox<Building> selector, String prompt) {
        selector.getStyleClass().add("student-selector");
        selector.setPromptText(prompt);
        selector.setConverter(new StringConverter<Building>() {
            @Override
            public String toString(Building building) {
                if (building == null) {
                    return "";
                }
                return safeText(building.name(), "Unnamed building")
                        + " (" + safeText(building.buildingId(), "Unknown ID") + ")";
            }

            @Override
            public Building fromString(String text) {
                return null;
            }
        });
        selector.setOnAction(event -> {
            if (updatingSelectors) {
                return;
            }

            Building start = startSelector.getValue();
            Building destination = destinationSelector.getValue();
            selectedStartId = start == null ? null : start.buildingId();
            selectedDestinationId = destination == null ? null : destination.buildingId();

            routeState = RouteState.IDLE;
            route = null;
            routeErrorMessage = null;
            rebuildContent();
        });
    }

    private void findRoute() {
        routeState = RouteState.IDLE;
        route = null;
        routeErrorMessage = null;

        if (service == null) {
            routeState = RouteState.ERROR;
            routeErrorMessage = serviceErrorMessage != null
                    ? "Route calculation is unavailable: " + serviceErrorMessage
                    : "Campus network data is not loaded, so a route cannot be calculated.";
            rebuildContent();
            return;
        }

        Building start = startSelector.getValue();
        Building destination = destinationSelector.getValue();

        if (start == null || destination == null) {
            routeState = RouteState.ERROR;
            routeErrorMessage = "Select both a starting building and a destination building.";
            rebuildContent();
            return;
        }

        String startId = start.buildingId();
        String destinationId = destination.buildingId();

        if (startId == null || destinationId == null) {
            routeState = RouteState.ERROR;
            routeErrorMessage = "The selected building has no building ID, so the route cannot be calculated.";
            rebuildContent();
            return;
        }

        if (startId.equals(destinationId)) {
            routeState = RouteState.SAME_BUILDING;
            rebuildContent();
            return;
        }

        try {
            int[] path = service.shortestPath(startId, destinationId);

            if (path == null) {
                throw new IllegalStateException(
                        "The shortest-path calculation returned no path result."
                );
            }

            if (path.length == 0) {
                routeState = RouteState.NO_ROUTE;
                rebuildContent();
                return;
            }

            if (path.length < 2) {
                throw new IllegalStateException(
                        "The returned path does not contain a road segment between two buildings."
                );
            }

            double distance = service.pathDistance(startId, destinationId);

            int sourceVertex = service.getVertex(startId);
            int destinationVertex = service.getVertex(destinationId);

            if (path[0] != sourceVertex || path[path.length - 1] != destinationVertex) {
                throw new IllegalStateException(
                        "The returned path does not start and end at the selected buildings."
                );
            }

            if (!Double.isFinite(distance) || distance < 0) {
                throw new IllegalStateException(
                        "The shortest-path calculation returned an invalid total distance."
                );
            }

            List<Building> steps = new ArrayList<>();
            for (int vertex : path) {
                steps.add(service.getBuildingByVertex(vertex));
            }

            route = new RouteResult(
                    start,
                    destination,
                    steps,
                    distance,
                    path.length - 1
            );
            routeState = RouteState.FOUND;
        } catch (RuntimeException error) {
            routeState = RouteState.ERROR;
            routeErrorMessage = describe(error);
        }

        rebuildContent();
    }

    private void rebuildContent() {
        content.getChildren().clear();
        content.getChildren().add(buildHeaderSection());
        content.getChildren().add(buildSummaryRow());
        content.getChildren().add(buildSelectionCard());
        content.getChildren().add(buildRouteResultCard());
    }

    private VBox buildHeaderSection() {
        Label heading = new Label("Campus Navigation");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Choose a starting building and a destination to view the route "
                        + "calculated from the loaded campus road network."
        );
        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox section = new VBox(6, heading, description);
        section.getStyleClass().add("dashboard-heading-section");
        return section;
    }

    private FlowPane buildSummaryRow() {
        FlowPane row = new FlowPane();
        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        VBox statusCard = buildSummaryCard("Network Status", networkStatusText());
        statusCard.getStyleClass().add("wide-summary-card");

        row.getChildren().addAll(
                buildSummaryCard("Buildings", String.valueOf(buildings.size())),
                buildSummaryCard("Roads", String.valueOf(roadCount)),
                statusCard
        );
        return row;
    }

    private String networkStatusText() {
        if (buildings.isEmpty()) {
            return "No Data";
        }
        if (service == null) {
            return "Unavailable";
        }
        if (buildings.size() < 2) {
            return "Insufficient";
        }
        if (roadCount == 0) {
            return "No Roads";
        }
        return "Ready";
    }

    private VBox buildSummaryCard(String labelText, String valueText) {
        Label value = new Label(valueText);
        value.getStyleClass().add("summary-value");
        value.setWrapText(true);

        Label label = new Label(labelText);
        label.getStyleClass().add("summary-label");
        label.setWrapText(true);

        VBox card = new VBox(6, value, label);
        card.getStyleClass().add("summary-card");
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    private VBox buildSelectionCard() {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Plan a Route");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Routes use the loaded building and road data. The route is calculated "
                        + "by the project's existing shortest-path service."
        );
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (buildings.isEmpty()) {
            Label empty = new Label(
                    "No campus buildings are loaded, so route planning is unavailable."
            );
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        FlowPane selectorRow = new FlowPane();
        selectorRow.setHgap(12);
        selectorRow.setVgap(12);
        selectorRow.getChildren().addAll(
                buildSelectorBlock("Starting Building", startSelector),
                buildSelectorBlock("Destination Building", destinationSelector)
        );

        Button findButton = new Button("Find Route");
        findButton.getStyleClass().addAll("course-action-button", "select-button");
        findButton.setDisable(service == null || buildings.size() < 2);
        findButton.setOnAction(event -> findRoute());

        HBox actionRow = new HBox(findButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(selectorRow, actionRow);

        if (serviceErrorMessage != null) {
            Label error = new Label(
                    "Campus network data could not be used: " + serviceErrorMessage
            );
            error.getStyleClass().add("exam-unresolved-warning");
            error.setWrapText(true);
            card.getChildren().add(error);
        } else {
            Label hint = new Label(selectionHintText());
            hint.getStyleClass().add(isSelectionHintWarning()
                    ? "course-unavailable-reason"
                    : "course-prerequisites");
            hint.setWrapText(true);
            card.getChildren().add(hint);
        }

        return card;
    }

    private VBox buildSelectorBlock(String labelText, ComboBox<Building> selector) {
        Label label = new Label(labelText);
        label.getStyleClass().add("student-label");

        VBox block = new VBox(6, label, selector);
        block.setMinWidth(240);
        return block;
    }

    private String selectionHintText() {
        if (buildings.size() < 2) {
            return "At least two buildings are required to calculate a route.";
        }
        if (selectedStartId != null && selectedStartId.equals(selectedDestinationId)) {
            return "Starting and destination buildings must be different.";
        }
        return "Select Find Route to calculate the route between the selected buildings.";
    }

    private boolean isSelectionHintWarning() {
        return buildings.size() < 2
                || (selectedStartId != null && selectedStartId.equals(selectedDestinationId));
    }

    private VBox buildRouteResultCard() {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Route Result");
        title.getStyleClass().add("section-title");

        HBox titleRow = new HBox(8, title, buildRouteBadge());
        titleRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().add(titleRow);

        if (buildings.isEmpty()) {
            Label empty = new Label(
                    "No building data is available, so no route can be shown."
            );
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        if (serviceErrorMessage != null) {
            Label error = new Label(
                    "Route calculation is unavailable: " + serviceErrorMessage
            );
            error.getStyleClass().add("exam-unresolved-warning");
            error.setWrapText(true);
            card.getChildren().add(error);
            return card;
        }

        if (buildings.size() < 2) {
            Label empty = new Label(
                    "Route calculation requires at least two buildings."
            );
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);
            card.getChildren().add(empty);
            return card;
        }

        switch (routeState) {
            case FOUND -> addFoundRoute(card);
            case SAME_BUILDING -> card.getChildren().add(buildWarning(
                    "The starting building and destination are the same. "
                            + "Choose two different buildings to calculate a route."
            ));
            case NO_ROUTE -> card.getChildren().add(buildWarning(
                    "No route is available between "
                            + buildingLabel(startSelector.getValue())
                            + " and "
                            + buildingLabel(destinationSelector.getValue())
                            + " using the loaded road network."
            ));
            case ERROR -> card.getChildren().add(buildError(
                    "Route calculation failed: "
                            + safeText(routeErrorMessage, "Unknown error.")
            ));
            default -> card.getChildren().add(buildEmpty(
                    "No route has been calculated yet. Choose a starting building and "
                            + "a destination, then select Find Route."
            ));
        }

        return card;
    }

    private Label buildRouteBadge() {
        Label badge = new Label();
        badge.getStyleClass().add("availability-badge");

        if (buildings.isEmpty()) {
            badge.setText("No Buildings");
            badge.getStyleClass().add("unavailable");
            return badge;
        }

        if (serviceErrorMessage != null) {
            badge.setText("Unavailable");
            badge.getStyleClass().add("unavailable");
            return badge;
        }

        if (buildings.size() < 2) {
            badge.setText("Insufficient Buildings");
            badge.getStyleClass().add("unavailable");
            return badge;
        }

        switch (routeState) {
            case FOUND -> {
                badge.setText("Route Found");
                badge.getStyleClass().add("available");
            }
            case SAME_BUILDING -> {
                badge.setText("Invalid Selection");
                badge.getStyleClass().add("unavailable");
            }
            case NO_ROUTE -> {
                badge.setText("No Route");
                badge.getStyleClass().add("unavailable");
            }
            case ERROR -> {
                badge.setText("Error");
                badge.getStyleClass().add("unavailable");
            }
            default -> {
                badge.setText("Not Calculated");
                badge.getStyleClass().add("selected-badge");
            }
        }
        return badge;
    }

    private void addFoundRoute(VBox card) {
        if (route == null) {
            card.getChildren().add(buildError(
                    "A route was reported as found, but no route result is available."
            ));
            return;
        }

        Label caption = new Label(
                "Shortest route returned by the existing campus shortest-path service."
        );
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);
        card.getChildren().add(caption);

        VBox startBlock = buildEndpointBlock("Starting Building", route.start);
        VBox destinationBlock = buildEndpointBlock("Destination Building", route.destination);
        startBlock.setMinWidth(0);
        destinationBlock.setMinWidth(0);
        HBox.setHgrow(startBlock, Priority.ALWAYS);
        HBox.setHgrow(destinationBlock, Priority.ALWAYS);

        HBox endpoints = new HBox(16, startBlock, destinationBlock);
        endpoints.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(endpoints);

        FlowPane summary = new FlowPane();
        summary.setHgap(12);
        summary.setVgap(12);
        summary.getChildren().addAll(
                buildSummaryCard("Total Distance", formatDistance(route.distance)),
                buildSummaryCard("Road Segments", String.valueOf(route.segments)),
                buildSummaryCard("Buildings on Route", String.valueOf(route.steps.size()))
        );
        card.getChildren().add(summary);

        Label stepsTitle = new Label("Route Steps");
        stepsTitle.getStyleClass().add("section-title");
        card.getChildren().add(stepsTitle);

        VBox list = new VBox();
        list.getStyleClass().add("course-list");
        for (int i = 0; i < route.steps.size(); i++) {
            list.getChildren().add(
                    buildRouteStep(i + 1, route.steps.get(i), i, route.steps.size())
            );
        }
        card.getChildren().add(list);

        Label note = new Label(
                "Total distance is the sum of the road distance values along the "
                        + "returned path. The loaded road data does not define a distance unit."
        );
        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);
        card.getChildren().add(note);
    }

    private VBox buildEndpointBlock(String captionText, Building building) {
        Label caption = new Label(captionText);
        caption.getStyleClass().add("student-label");

        Label name = new Label(safeText(building.name(), "Unnamed building"));
        name.getStyleClass().add("course-code");
        name.setWrapText(true);

        Label id = new Label("Building ID: " + safeText(building.buildingId(), "Unknown"));
        id.getStyleClass().add("course-id");

        return new VBox(4, caption, name, id);
    }

    private HBox buildRouteStep(int rank, Building building, int index, int total) {
        Label rankLabel = new Label(String.valueOf(rank));
        rankLabel.getStyleClass().add("section-count");

        Label name = new Label(safeText(building.name(), "Unnamed building"));
        name.getStyleClass().add("course-name");
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);

        HBox row = new HBox(8, rankLabel, name);
        row.getStyleClass().add("course-row");
        row.setAlignment(Pos.CENTER_LEFT);

        if (index == 0) {
            row.getChildren().add(buildStepBadge("Start", "selected-badge"));
        } else if (index == total - 1) {
            row.getChildren().add(buildStepBadge("Destination", "available"));
        }

        Label id = new Label(safeText(building.buildingId(), "Unknown"));
        id.getStyleClass().add("course-id");
        row.getChildren().add(id);

        return row;
    }

    private Label buildStepBadge(String text, String styleClass) {
        Label badge = new Label(text);
        badge.getStyleClass().addAll("availability-badge", styleClass);
        return badge;
    }

    private Label buildWarning(String text) {
        Label warning = new Label(text);
        warning.getStyleClass().add("course-unavailable-reason");
        warning.setWrapText(true);
        return warning;
    }

    private Label buildError(String text) {
        Label error = new Label(text);
        error.getStyleClass().add("exam-unresolved-warning");
        error.setWrapText(true);
        return error;
    }

    private Label buildEmpty(String text) {
        Label empty = new Label(text);
        empty.getStyleClass().add("empty-state");
        empty.setWrapText(true);
        return empty;
    }

    private String formatDistance(double distance) {
        if (!Double.isFinite(distance)) {
            return "Unavailable";
        }
        if (Math.abs(distance - Math.rint(distance)) < 0.000000001) {
            return String.valueOf((long) Math.rint(distance));
        }
        return String.format(Locale.US, "%.2f", distance);
    }

    private String buildingLabel(Building building) {
        if (building == null) {
            return "the selected building";
        }
        return safeText(building.name(), "Unnamed building")
                + " (" + safeText(building.buildingId(), "Unknown ID") + ")";
    }

    private String describe(Throwable error) {
        if (error == null) {
            return "Unknown error.";
        }
        String message = error.getMessage();
        return message == null || message.isEmpty()
                ? error.getClass().getSimpleName()
                : message;
    }

    private String safeText(String text, String fallback) {
        return text == null || text.isEmpty() ? fallback : text;
    }

    private static class RouteResult {
        private final Building start;
        private final Building destination;
        private final List<Building> steps;
        private final double distance;
        private final int segments;

        private RouteResult(
                Building start,
                Building destination,
                List<Building> steps,
                double distance,
                int segments
        ) {
            this.start = start;
            this.destination = destination;
            this.steps = steps;
            this.distance = distance;
            this.segments = segments;
        }
    }
}
