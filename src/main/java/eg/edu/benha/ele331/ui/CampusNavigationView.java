package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Building;
import eg.edu.benha.ele331.model.Road;
import eg.edu.benha.ele331.services.CampusNavigationService;
import eg.edu.benha.ele331.structures.Edge;

import javafx.geometry.Point2D;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CampusNavigationView extends VBox {

    private enum Algorithm {
        DIJKSTRA,
        BFS,
        DFS,
        CONNECTED_COMPONENTS,
        KRUSKAL
    }

    private enum ResultState {
        IDLE,
        FOUND,
        SAME_BUILDING,
        NO_ROUTE,
        ERROR
    }

    private static final double MAP_SCALE = 0.9;

    private final CampusNavigationService providedService;
    private CampusNavigationService service;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);

    private final ComboBox<Building> startSelector = new ComboBox<>();
    private final ComboBox<Building> destinationSelector = new ComboBox<>();
    private final ComboBox<Algorithm> algorithmSelector = new ComboBox<>();

    private final List<Building> buildings = new ArrayList<>();
    private final Map<String, Building> buildingsById = new LinkedHashMap<>();

    private Road[] roads = new Road[0];

    private boolean updatingSelectors;

    private String selectedStartId;
    private String selectedDestinationId;

    private int roadCount;

    private Algorithm selectedAlgorithm = Algorithm.DIJKSTRA;
    private ResultState resultState = ResultState.IDLE;

    private RouteResult route;
    private ComponentResult components;
    private MstResult mst;

    private String errorMessage;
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
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );
        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        configureBuildingSelector(
                startSelector,
                "Select starting building"
        );

        configureBuildingSelector(
                destinationSelector,
                "Select destination building"
        );

        configureAlgorithmSelector();

        getChildren().add(scrollPane);

        refresh();
    }

    public void refresh() {
        loadData();
        prepareService();
        applySelectionState();

        clearResults();
        rebuildContent();
    }

    public void showRoute(
            String startBuildingId,
            String destinationBuildingId
    ) {
        refresh();

        Building start = startBuildingId == null
                ? null
                : buildingsById.get(startBuildingId);

        Building destination = destinationBuildingId == null
                ? null
                : buildingsById.get(destinationBuildingId);

        if (start == null || destination == null) {
            resultState = ResultState.ERROR;
            errorMessage = "The selected building could not be found.";
            rebuildContent();
            return;
        }

        updatingSelectors = true;

        startSelector.setValue(start);
        destinationSelector.setValue(destination);

        updatingSelectors = false;

        selectedStartId = start.buildingId();
        selectedDestinationId = destination.buildingId();

        selectedAlgorithm = Algorithm.DIJKSTRA;
        algorithmSelector.setValue(selectedAlgorithm);

        calculateSelectedAlgorithm();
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

                if (building.buildingId() != null
                        && !buildingsById.containsKey(
                                building.buildingId()
                        )) {

                    buildingsById.put(
                            building.buildingId(),
                            building
                    );
                }
            }
        }

        Road[] loadedRoads = DataLoader.roads();

        roads = loadedRoads == null
                ? new Road[0]
                : loadedRoads.clone();

        roadCount = roads.length;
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

        Building destination =
                buildingsById.get(selectedDestinationId);

        if (destination == null && buildings.size() > 1) {
            destination = buildings.get(1);
        }

        if (destination == null) {
            destination = start;
        }

        selectedStartId = start == null
                ? null
                : start.buildingId();

        selectedDestinationId = destination == null
                ? null
                : destination.buildingId();

        updatingSelectors = true;

        startSelector.getItems().setAll(buildings);
        destinationSelector.getItems().setAll(buildings);

        startSelector.setValue(start);
        destinationSelector.setValue(destination);

        boolean disabled = service == null || buildings.size() < 2;

        startSelector.setDisable(disabled);
        destinationSelector.setDisable(disabled);
        algorithmSelector.setDisable(service == null);

        updatingSelectors = false;
    }

    private void configureBuildingSelector(
            ComboBox<Building> selector,
            String prompt
    ) {
        selector.getStyleClass().add("student-selector");
        selector.setPromptText(prompt);

        selector.setConverter(new StringConverter<Building>() {

            @Override
            public String toString(Building building) {
                if (building == null) {
                    return "";
                }

                return safeText(
                        building.name(),
                        "Unnamed building"
                )
                        + " ("
                        + safeText(
                                building.buildingId(),
                                "Unknown ID"
                        )
                        + ")";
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

            selectedStartId = start == null
                    ? null
                    : start.buildingId();

            selectedDestinationId = destination == null
                    ? null
                    : destination.buildingId();

            clearResults();
            rebuildContent();
        });
    }

    private void configureAlgorithmSelector() {
        algorithmSelector.getStyleClass().add("student-selector");

        algorithmSelector.getItems().setAll(
                Algorithm.values()
        );

        algorithmSelector.setValue(selectedAlgorithm);

        algorithmSelector.setConverter(
                new StringConverter<Algorithm>() {

                    @Override
                    public String toString(Algorithm algorithm) {
                        if (algorithm == null) {
                            return "";
                        }

                        return algorithmLabel(algorithm);
                    }

                    @Override
                    public Algorithm fromString(String text) {
                        return null;
                    }
                }
        );

        algorithmSelector.setOnAction(event -> {
            if (updatingSelectors) {
                return;
            }

            Algorithm selected = algorithmSelector.getValue();

            if (selected != null) {
                selectedAlgorithm = selected;
            }

            clearResults();
            rebuildContent();
        });
    }

    private String algorithmLabel(Algorithm algorithm) {
        return switch (algorithm) {
            case DIJKSTRA -> "Dijkstra - Shortest Distance";
            case BFS -> "BFS - Breadth-First Search";
            case DFS -> "DFS - Depth-First Search";
            case CONNECTED_COMPONENTS -> "Connected Components";
            case KRUSKAL -> "Kruskal - Minimum Spanning Tree";
        };
    }

    private void clearResults() {
        resultState = ResultState.IDLE;

        route = null;
        components = null;
        mst = null;

        errorMessage = null;
    }

    private void calculateSelectedAlgorithm() {
        clearResults();

        if (service == null) {
            resultState = ResultState.ERROR;

            errorMessage = serviceErrorMessage != null
                    ? "Campus navigation is unavailable: "
                            + serviceErrorMessage
                    : "Campus network data is not available.";

            rebuildContent();
            return;
        }

        try {
            switch (selectedAlgorithm) {
                case DIJKSTRA -> calculateRoute(
                        service.shortestPath(
                                selectedStartId,
                                selectedDestinationId
                        ),
                        service.pathDistance(
                                selectedStartId,
                                selectedDestinationId
                        )
                );

                case BFS -> calculateRoute(
                        service.bfsPath(
                                selectedStartId,
                                selectedDestinationId
                        ),
                        -1
                );

                case DFS -> calculateRoute(
                        service.dfsPath(
                                selectedStartId,
                                selectedDestinationId
                        ),
                        -1
                );

                case CONNECTED_COMPONENTS ->
                        calculateComponents();

                case KRUSKAL ->
                        calculateMst();
            }

        } catch (RuntimeException error) {
            resultState = ResultState.ERROR;
            errorMessage = describe(error);
        }

        rebuildContent();
    }

    private void calculateRoute(
            int[] path,
            double distance
    ) {
        Building start = startSelector.getValue();
        Building destination = destinationSelector.getValue();

        if (start == null || destination == null) {
            resultState = ResultState.ERROR;
            errorMessage = "Select both buildings before calculating a path.";
            return;
        }

        if (selectedStartId == null || selectedDestinationId == null) {
            resultState = ResultState.ERROR;
            errorMessage = "The selected buildings have invalid IDs.";
            return;
        }

        if (selectedStartId.equals(selectedDestinationId)) {
            resultState = ResultState.SAME_BUILDING;
            return;
        }

        if (path == null || path.length == 0) {
            resultState = ResultState.NO_ROUTE;
            return;
        }

        if (path[0] != service.getVertex(selectedStartId)
                || path[path.length - 1]
                != service.getVertex(selectedDestinationId)) {

            throw new IllegalStateException(
                    "The returned path does not match the selected buildings."
            );
        }

        List<Building> steps = new ArrayList<>();

        for (int vertex : path) {
            steps.add(service.getBuildingByVertex(vertex));
        }

        double totalDistance = distance;

        if (selectedAlgorithm != Algorithm.DIJKSTRA) {
            totalDistance = calculatePathDistance(steps);
        }

        route = new RouteResult(
                start,
                destination,
                steps,
                totalDistance,
                path.length - 1
        );

        resultState = ResultState.FOUND;
    }

    private double calculatePathDistance(List<Building> steps) {
        double total = 0;

        for (int i = 1; i < steps.size(); i++) {
            String firstId = steps.get(i - 1).buildingId();
            String secondId = steps.get(i).buildingId();

            boolean found = false;

            for (Road road : roads) {
                if (road == null) {
                    continue;
                }

                boolean sameDirection =
                        firstId.equals(road.fromBuildingId())
                                && secondId.equals(road.toBuildingId());

                boolean reverseDirection =
                        firstId.equals(road.toBuildingId())
                                && secondId.equals(road.fromBuildingId());

                if (sameDirection || reverseDirection) {
                    total += road.distance();
                    found = true;
                    break;
                }
            }

            if (!found) {
                throw new IllegalStateException(
                        "A road in the calculated path could not be found."
                );
            }
        }

        return total;
    }

    private void calculateComponents() {
        int[] componentIds = service.connectedComponents();

        if (componentIds == null
                || componentIds.length != buildings.size()) {

            throw new IllegalStateException(
                    "Connected Components returned an invalid result."
            );
        }

        int count = service.connectedComponentsCount();

        components = new ComponentResult(
                componentIds,
                count
        );

        resultState = ResultState.FOUND;
    }

    private void calculateMst() {
        Edge[] edges = service.minimumSpanningTree();

        if (edges == null) {
            throw new IllegalStateException(
                    "Kruskal returned an invalid result."
            );
        }

        mst = new MstResult(
                edges,
                service.minimumSpanningTreeWeight()
        );

        resultState = ResultState.FOUND;
    }
        private void rebuildContent() {
        content.getChildren().clear();

        content.getChildren().add(buildHeaderSection());
        content.getChildren().add(buildSummaryRow());
        content.getChildren().add(buildSelectionCard());
        content.getChildren().add(buildCampusMapCard());
        content.getChildren().add(buildResultCard());
    }

    private VBox buildHeaderSection() {
        Label heading = new Label("Campus Navigation");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Explore the campus road network using graph algorithms. "
                        + "Compare routes, connected components, and the minimum spanning tree."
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

        VBox statusCard = buildSummaryCard(
                "Network Status",
                networkStatusText()
        );

        statusCard.getStyleClass().add("wide-summary-card");

        row.getChildren().addAll(
                buildSummaryCard(
                        "Buildings",
                        String.valueOf(buildings.size())
                ),
                buildSummaryCard(
                        "Roads",
                        String.valueOf(roadCount)
                ),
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

    private VBox buildSummaryCard(
            String labelText,
            String valueText
    ) {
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

        Label title = new Label("Graph Algorithm Explorer");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Choose an algorithm to explore the campus graph. "
                        + "Some algorithms require a starting and destination building."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (buildings.isEmpty()) {
            card.getChildren().add(
                    buildEmpty("No campus buildings are loaded.")
            );

            return card;
        }

        FlowPane selectorRow = new FlowPane();

        selectorRow.setHgap(12);
        selectorRow.setVgap(12);

        selectorRow.getChildren().add(
                buildSelectorBlock(
                        "Algorithm",
                        algorithmSelector
                )
        );

        if (requiresEndpoints()) {
            selectorRow.getChildren().addAll(
                    buildSelectorBlock(
                            "Starting Building",
                            startSelector
                    ),
                    buildSelectorBlock(
                            "Destination Building",
                            destinationSelector
                    )
            );
        }

        Button runButton = new Button("Run Algorithm");

        runButton.getStyleClass().addAll(
                "course-action-button",
                "select-button"
        );

        runButton.setDisable(
                service == null
                        || (requiresEndpoints() && buildings.size() < 2)
        );

        runButton.setOnAction(
                event -> calculateSelectedAlgorithm()
        );

        HBox actionRow = new HBox(runButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                selectorRow,
                actionRow
        );

        if (serviceErrorMessage != null) {
            Label error = new Label(
                    "Campus network data could not be used: "
                            + serviceErrorMessage
            );

            error.getStyleClass().add("exam-unresolved-warning");
            error.setWrapText(true);

            card.getChildren().add(error);

        } else {
            Label hint = new Label(algorithmHint());

            hint.getStyleClass().add("course-prerequisites");
            hint.setWrapText(true);

            card.getChildren().add(hint);
        }

        return card;
    }

    private boolean requiresEndpoints() {
        return selectedAlgorithm == Algorithm.DIJKSTRA
                || selectedAlgorithm == Algorithm.BFS
                || selectedAlgorithm == Algorithm.DFS;
    }

    private String algorithmHint() {
        return switch (selectedAlgorithm) {
            case DIJKSTRA ->
                    "Dijkstra finds the route with the smallest total distance.";
            case BFS ->
                    "BFS finds a route with the fewest road segments, "
                            + "without considering their weights.";
            case DFS ->
                    "DFS explores a route through depth-first traversal. "
                            + "The returned path is not guaranteed to be shortest.";
            case CONNECTED_COMPONENTS ->
                    "Connected Components identifies separate groups "
                            + "of buildings that can reach one another.";
            case KRUSKAL ->
                    "Kruskal finds a minimum spanning tree connecting "
                            + "all buildings with minimum total road weight. "
                            + "The graph must be connected.";
        };
    }

    private VBox buildSelectorBlock(
            String labelText,
            ComboBox<?> selector
    ) {
        Label label = new Label(labelText);
        label.getStyleClass().add("student-label");

        VBox block = new VBox(6, label, selector);
        block.setMinWidth(240);

        return block;
    }

    private VBox buildCampusMapCard() {
        VBox card = new VBox(12);

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Campus Network Map");
        title.getStyleClass().add("section-title");

        Label caption = new Label(mapCaption());
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(
                title,
                caption,
                buildMapLegend()
        );

        if (buildings.isEmpty()) {
            card.getChildren().add(
                    buildEmpty("No buildings available to display.")
            );

            return card;
        }

        Map<String, Point2D> positions = new LinkedHashMap<>();

        for (int i = 0; i < buildings.size(); i++) {
            Building building = buildings.get(i);

            positions.put(
                    building.buildingId(),
                    campusPosition(
                            building.buildingId(),
                            i
                    )
            );
        }

        Pane mapPane = new Pane();

        mapPane.getStyleClass().add("campus-map-pane");
        mapPane.setMinSize(936, 693);
        mapPane.setPrefSize(936, 693);

        Set<String> highlightedRoads = highlightedRoadKeys();
        Set<String> highlightedBuildings = highlightedBuildingIds();

        drawCampusRoads(
                mapPane,
                positions,
                highlightedRoads
        );

        for (Building building : buildings) {
            Point2D position = positions.get(
                    building.buildingId()
            );

            if (position == null) {
                continue;
            }

            mapPane.getChildren().add(
                    buildCampusMapNode(
                            building,
                            position,
                            highlightedBuildings
                    )
            );
        }

        ScrollPane mapScroll = new ScrollPane(mapPane);

        mapScroll.setPannable(true);
        mapScroll.setFitToWidth(false);
        mapScroll.setFitToHeight(false);

        mapScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        mapScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        mapScroll.setPrefViewportWidth(900);
        mapScroll.setPrefViewportHeight(585);

        mapScroll.getStyleClass().add("campus-map-scroll");

        Label note = new Label(
                "This is a schematic graph layout, not a geographic map. "
                        + "Building positions are visual only. "
                        + "Road connections and distances come from the loaded data."
        );

        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        card.getChildren().addAll(mapScroll, note);

        return card;
    }

    private String mapCaption() {
        return switch (selectedAlgorithm) {
            case DIJKSTRA ->
                    "The shortest-distance route is highlighted on the map.";
            case BFS ->
                    "The BFS route is highlighted on the map.";
            case DFS ->
                    "The DFS traversal path to the selected destination is highlighted.";
            case CONNECTED_COMPONENTS ->
                    "Buildings are highlighted according to their connected component.";
            case KRUSKAL ->
                    "The selected minimum spanning tree roads are highlighted.";
        };
    }

    private void drawCampusRoads(
            Pane mapPane,
            Map<String, Point2D> positions,
            Set<String> highlightedRoads
    ) {
        for (Road road : roads) {
            if (road == null) {
                continue;
            }

            Point2D from = positions.get(
                    road.fromBuildingId()
            );

            Point2D to = positions.get(
                    road.toBuildingId()
            );

            if (from == null || to == null) {
                continue;
            }

            String key = roadKey(
                    road.fromBuildingId(),
                    road.toBuildingId()
            );

            boolean highlighted = highlightedRoads.contains(key);

            Line edge = new Line(
                    from.getX(),
                    from.getY(),
                    to.getX(),
                    to.getY()
            );

            edge.getStyleClass().add("campus-road");

            if (highlighted) {
                edge.getStyleClass().add("campus-road-active");
            }

            mapPane.getChildren().add(edge);

            if (highlighted) {
                Label distance = new Label(
                        String.valueOf(road.distance())
                );

                distance.getStyleClass().add(
                        "campus-road-distance"
                );

                distance.setLayoutX(
                        (from.getX() + to.getX()) / 2.0 - 15
                );

                distance.setLayoutY(
                        (from.getY() + to.getY()) / 2.0 - 12
                );

                mapPane.getChildren().add(distance);
            }
        }
    }

    private VBox buildCampusMapNode(
            Building building,
            Point2D position,
            Set<String> highlightedBuildings
    ) {
        String buildingId = building.buildingId();

        Label code = new Label(
                safeText(buildingId, "Unknown")
        );

        code.getStyleClass().add("campus-map-node-code");

        Circle circle = new Circle(22.5);
        circle.getStyleClass().add("campus-map-node-circle");

        boolean isStart = buildingId != null
                && buildingId.equals(selectedStartId);

        boolean isDestination = buildingId != null
                && buildingId.equals(selectedDestinationId);

        if (isStart) {
            circle.getStyleClass().add("campus-map-node-start");

        } else if (isDestination) {
            circle.getStyleClass().add("campus-map-node-destination");

        } else if (highlightedBuildings.contains(buildingId)) {
            circle.getStyleClass().add("campus-map-node-route");
        }

        StackPane marker = new StackPane(circle, code);

        marker.setMinSize(52.2, 52.2);
        marker.setPrefSize(52.2, 52.2);
        marker.setMaxSize(52.2, 52.2);

        Label name = new Label(
                safeText(
                        building.name(),
                        "Unnamed building"
                )
        );

        name.getStyleClass().add("campus-map-node-name");
        name.setWrapText(true);
        name.setMaxWidth(145);
        name.setAlignment(Pos.TOP_CENTER);

        VBox node = new VBox(3, marker, name);

        node.getStyleClass().add("campus-map-node");
        node.setAlignment(Pos.TOP_CENTER);

        node.setMinSize(144, 82.8);
        node.setPrefSize(144, 82.8);
        node.setMaxSize(144, 82.8);

        node.setLayoutX(position.getX() - 72);
        node.setLayoutY(position.getY() - 26.1);

        return node;
    }

    private Point2D campusPosition(
            String buildingId,
            int index
    ) {
        Point2D position = switch (buildingId) {
            case "B01" -> new Point2D(95, 100);
            case "B02" -> new Point2D(300, 100);
            case "B03" -> new Point2D(505, 100);
            case "B04" -> new Point2D(710, 100);

            case "B05" -> new Point2D(95, 290);
            case "B06" -> new Point2D(300, 290);
            case "B07" -> new Point2D(505, 290);
            case "B08" -> new Point2D(710, 290);

            case "B09" -> new Point2D(95, 480);
            case "B10" -> new Point2D(300, 480);
            case "B11" -> new Point2D(505, 480);
            case "B12" -> new Point2D(710, 480);

            case "B13" -> new Point2D(915, 290);
            case "B14" -> new Point2D(915, 480);
            case "B15" -> new Point2D(915, 670);
            case "B16" -> new Point2D(710, 670);

            default -> new Point2D(
                    95 + (index % 4) * 205,
                    100 + (index / 4) * 190
            );
        };

        return new Point2D(
                position.getX() * MAP_SCALE,
                position.getY() * MAP_SCALE
        );
    }

    private FlowPane buildMapLegend() {
        FlowPane legend = new FlowPane();

        legend.setHgap(14);
        legend.setVgap(8);

        legend.getChildren().addAll(
                buildMapLegendItem(
                        "● Building",
                        "legend-building"
                ),
                buildMapLegendItem(
                        "━ Road",
                        "legend-road"
                ),
                buildMapLegendItem(
                        "━ Selected Result",
                        "legend-route"
                ),
                buildMapLegendItem(
                        "● Start",
                        "legend-start"
                ),
                buildMapLegendItem(
                        "● Destination",
                        "legend-destination"
                )
        );

        return legend;
    }

    private Label buildMapLegendItem(
            String text,
            String styleClass
    ) {
        Label label = new Label(text);

        label.getStyleClass().addAll(
                "campus-map-legend-item",
                styleClass
        );

        return label;
    }

    private Set<String> highlightedRoadKeys() {
        Set<String> result = new HashSet<>();

        if (selectedAlgorithm == Algorithm.KRUSKAL
                && mst != null) {

            for (Edge edge : mst.edges) {
                if (edge == null) {
                    continue;
                }

                Building from = service.getBuildingByVertex(
                        edge.either()
                );

                Building to = service.getBuildingByVertex(
                        edge.other(edge.either())
                );

                result.add(
                        roadKey(
                                from.buildingId(),
                                to.buildingId()
                        )
                );
            }

            return result;
        }

        if (route == null) {
            return result;
        }

        for (int i = 1; i < route.steps.size(); i++) {
            Building previous = route.steps.get(i - 1);
            Building current = route.steps.get(i);

            if (previous != null && current != null) {
                result.add(
                        roadKey(
                                previous.buildingId(),
                                current.buildingId()
                        )
                );
            }
        }

        return result;
    }

    private Set<String> highlightedBuildingIds() {
        Set<String> result = new HashSet<>();

        if (selectedAlgorithm == Algorithm.CONNECTED_COMPONENTS
                && components != null) {

            Building selected = startSelector.getValue();

            if (selected == null) {
                return result;
            }

            int selectedVertex = service.getVertex(
                    selected.buildingId()
            );

            int selectedComponent =
                    components.componentIds[selectedVertex];

            for (int i = 0; i < components.componentIds.length; i++) {
                if (components.componentIds[i] == selectedComponent) {
                    Building building = service.getBuildingByVertex(i);
                    result.add(building.buildingId());
                }
            }

            return result;
        }

        if (selectedAlgorithm == Algorithm.KRUSKAL && mst != null) {
            for (Edge edge : mst.edges) {
                if (edge == null) {
                    continue;
                }

                Building from = service.getBuildingByVertex(
                        edge.either()
                );

                Building to = service.getBuildingByVertex(
                        edge.other(edge.either())
                );

                result.add(from.buildingId());
                result.add(to.buildingId());
            }

            return result;
        }

        if (route != null) {
            for (Building building : route.steps) {
                if (building != null) {
                    result.add(building.buildingId());
                }
            }
        }

        return result;
    }

    private String roadKey(
            String first,
            String second
    ) {
        if (first == null || second == null) {
            return "";
        }

        return first.compareTo(second) <= 0
                ? first + "|" + second
                : second + "|" + first;
    }
        private VBox buildResultCard() {
        VBox card = new VBox();

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(resultTitle());
        title.getStyleClass().add("section-title");

        HBox titleRow = new HBox(
                8,
                title,
                buildResultBadge()
        );

        titleRow.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(titleRow);

        if (buildings.isEmpty()) {
            card.getChildren().add(
                    buildEmpty("No building data is available.")
            );

            return card;
        }

        if (serviceErrorMessage != null) {
            card.getChildren().add(
                    buildError(
                            "Algorithm execution is unavailable: "
                                    + serviceErrorMessage
                    )
            );

            return card;
        }

        if (resultState == ResultState.ERROR) {
            card.getChildren().add(
                    buildError(
                            "Algorithm execution failed: "
                                    + safeText(errorMessage, "Unknown error.")
                    )
            );

            return card;
        }

        if (resultState == ResultState.SAME_BUILDING) {
            card.getChildren().add(
                    buildWarning(
                            "The starting building and destination are the same. "
                                    + "Choose two different buildings."
                    )
            );

            return card;
        }

        if (resultState == ResultState.NO_ROUTE) {
            card.getChildren().add(
                    buildWarning(
                            "No route is available between "
                                    + buildingLabel(startSelector.getValue())
                                    + " and "
                                    + buildingLabel(destinationSelector.getValue())
                                    + " using the loaded road network."
                    )
            );

            return card;
        }

        if (resultState == ResultState.IDLE) {
            card.getChildren().add(
                    buildEmpty(
                            "No result has been calculated yet. "
                                    + "Choose an algorithm and select Run Algorithm."
                    )
            );

            return card;
        }

        switch (selectedAlgorithm) {
            case DIJKSTRA, BFS, DFS -> addRouteResult(card);
            case CONNECTED_COMPONENTS -> addComponentsResult(card);
            case KRUSKAL -> addMstResult(card);
        }

        return card;
    }

    private String resultTitle() {
        return switch (selectedAlgorithm) {
            case DIJKSTRA -> "Dijkstra Result";
            case BFS -> "BFS Result";
            case DFS -> "DFS Result";
            case CONNECTED_COMPONENTS -> "Connected Components Result";
            case KRUSKAL -> "Minimum Spanning Tree Result";
        };
    }

    private Label buildResultBadge() {
        Label badge = new Label();

        badge.getStyleClass().add("availability-badge");

        if (service == null) {
            badge.setText("Unavailable");
            badge.getStyleClass().add("unavailable");
            return badge;
        }

        switch (resultState) {
            case FOUND -> {
                badge.setText("Completed");
                badge.getStyleClass().add("available");
            }

            case ERROR -> {
                badge.setText("Error");
                badge.getStyleClass().add("unavailable");
            }

            case NO_ROUTE -> {
                badge.setText("No Route");
                badge.getStyleClass().add("unavailable");
            }

            case SAME_BUILDING -> {
                badge.setText("Invalid Selection");
                badge.getStyleClass().add("unavailable");
            }

            default -> {
                badge.setText("Not Calculated");
                badge.getStyleClass().add("selected-badge");
            }
        }

        return badge;
    }

    private void addRouteResult(VBox card) {
        if (route == null || route.steps.isEmpty()) {
            card.getChildren().add(
                    buildError(
                            "The algorithm completed without a valid route result."
                    )
            );

            return;
        }

        Label caption = new Label(routeDescription());
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().add(caption);

        FlowPane summary = new FlowPane();

        summary.setHgap(12);
        summary.setVgap(12);

        summary.getChildren().addAll(
                buildSummaryCard(
                        "Total Distance",
                        formatDistance(route.distance)
                ),
                buildSummaryCard(
                        "Road Segments",
                        String.valueOf(route.segments)
                ),
                buildSummaryCard(
                        "Buildings on Route",
                        String.valueOf(route.steps.size())
                )
        );

        card.getChildren().add(summary);

        Label stepsTitle = new Label("Route Steps");
        stepsTitle.getStyleClass().add("section-title");

        card.getChildren().add(stepsTitle);

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (int i = 0; i < route.steps.size(); i++) {
            list.getChildren().add(
                    buildRouteStep(
                            i + 1,
                            route.steps.get(i),
                            i,
                            route.steps.size()
                    )
            );
        }

        card.getChildren().add(list);

        Label note = new Label(routeNote());
        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        card.getChildren().add(note);
    }

    private String routeDescription() {
        return switch (selectedAlgorithm) {
            case DIJKSTRA ->
                    "Shortest-distance route calculated using Dijkstra's algorithm.";
            case BFS ->
                    "Route calculated using Breadth-First Search. "
                            + "BFS minimizes the number of road segments, "
                            + "not the total distance.";
            case DFS ->
                    "Route calculated using Depth-First Search. "
                            + "DFS returns a traversal-based path, "
                            + "not necessarily the shortest route.";
            default -> "";
        };
    }

    private String routeNote() {
        if (selectedAlgorithm == Algorithm.DIJKSTRA) {
            return "Total distance is the sum of the road distance values "
                    + "along the returned path. The loaded road data "
                    + "does not define a distance unit.";
        }

        if (selectedAlgorithm == Algorithm.BFS) {
            return "BFS chooses the path with the fewest edges. "
                    + "The displayed distance is calculated afterward "
                    + "from the weights of the selected roads.";
        }

        return "DFS explores the graph depth-first. "
                + "The displayed distance is calculated from the weights "
                + "of the roads in the returned path.";
    }

    private void addComponentsResult(VBox card) {
        if (components == null) {
            card.getChildren().add(
                    buildError(
                            "No connected components result is available."
                    )
            );

            return;
        }

        FlowPane summary = new FlowPane();

        summary.setHgap(12);
        summary.setVgap(12);

        summary.getChildren().addAll(
                buildSummaryCard(
                        "Connected Components",
                        String.valueOf(components.count)
                ),
                buildSummaryCard(
                        "Buildings",
                        String.valueOf(buildings.size())
                )
        );

        card.getChildren().add(summary);

        Label caption = new Label(
                "Each component represents a group of buildings "
                        + "that are connected through the road network."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().add(caption);

        VBox componentList = new VBox();
        componentList.getStyleClass().add("course-list");

        for (int component = 0;
             component < components.count;
             component++) {

            VBox componentCard = new VBox(8);

            Label componentTitle = new Label(
                    "Component " + (component + 1)
            );

            componentTitle.getStyleClass().add("section-title");

            componentCard.getChildren().add(componentTitle);

            int members = 0;

            for (int i = 0; i < components.componentIds.length; i++) {
                if (components.componentIds[i] == component) {
                    members++;
                }
            }

            Label memberCount = new Label(
                    members + (members == 1 ? " building" : " buildings")
            );

            memberCount.getStyleClass().add("course-id");

            componentCard.getChildren().add(memberCount);

            for (int i = 0; i < components.componentIds.length; i++) {
                if (components.componentIds[i] != component) {
                    continue;
                }

                Building building = service.getBuildingByVertex(i);

                HBox row = new HBox(
                        8,
                        buildComponentMarker(component),
                        buildBuildingNameLabel(building)
                );

                row.getStyleClass().add("course-row");
                row.setAlignment(Pos.CENTER_LEFT);

                componentCard.getChildren().add(row);
            }

            componentList.getChildren().add(componentCard);
        }

        card.getChildren().add(componentList);

        Label note = new Label(
                "The map highlights the component containing the selected starting building. "
                        + "The list above displays all connected components."
        );

        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        card.getChildren().add(note);
    }

    private Label buildComponentMarker(int component) {
        Label marker = new Label(
                String.valueOf(component + 1)
        );

        marker.getStyleClass().add(
                "section-count"
        );

        return marker;
    }

    private void addMstResult(VBox card) {
        if (mst == null) {
            card.getChildren().add(
                    buildError(
                            "No minimum spanning tree result is available."
                    )
            );

            return;
        }

        FlowPane summary = new FlowPane();

        summary.setHgap(12);
        summary.setVgap(12);

        summary.getChildren().addAll(
                buildSummaryCard(
                        "Selected Roads",
                        String.valueOf(mst.edges.length)
                ),
                buildSummaryCard(
                        "Total MST Weight",
                        formatDistance(mst.totalWeight)
                ),
                buildSummaryCard(
                        "Buildings",
                        String.valueOf(buildings.size())
                )
        );

        card.getChildren().add(summary);

        Label caption = new Label(
                "Kruskal selected the minimum-weight roads "
                        + "needed to connect the campus graph."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().add(caption);

        Label edgesTitle = new Label("Selected MST Roads");
        edgesTitle.getStyleClass().add("section-title");

        card.getChildren().add(edgesTitle);

        VBox edgeList = new VBox();
        edgeList.getStyleClass().add("course-list");

        for (int i = 0; i < mst.edges.length; i++) {
            Edge edge = mst.edges[i];

            if (edge == null) {
                continue;
            }

            Building from = service.getBuildingByVertex(
                    edge.either()
            );

            Building to = service.getBuildingByVertex(
                    edge.other(edge.either())
            );

            Label rank = new Label(
                    String.valueOf(i + 1)
            );

            rank.getStyleClass().add("section-count");

            Label fromLabel = new Label(buildingLabel(from));
            fromLabel.getStyleClass().add("course-name");
            fromLabel.setWrapText(true);

            Label connector = new Label("—");
            connector.getStyleClass().add("course-id");

            Label toLabel = new Label(buildingLabel(to));
            toLabel.getStyleClass().add("course-name");
            toLabel.setWrapText(true);

            Label weight = new Label(
                    formatDistance(edge.weight())
            );

            weight.getStyleClass().add("course-id");

            HBox row = new HBox(
                    8,
                    rank,
                    fromLabel,
                    connector,
                    toLabel,
                    weight
            );

            row.getStyleClass().add("course-row");
            row.setAlignment(Pos.CENTER_LEFT);

            HBox.setHgrow(fromLabel, Priority.ALWAYS);
            HBox.setHgrow(toLabel, Priority.ALWAYS);

            edgeList.getChildren().add(row);
        }

        card.getChildren().add(edgeList);

        Label note = new Label(
                "A minimum spanning tree for a connected graph with V buildings "
                        + "contains V - 1 roads. The total weight is the sum "
                        + "of the selected road weights."
        );

        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        card.getChildren().add(note);
    }

    private HBox buildRouteStep(
            int rank,
            Building building,
            int index,
            int total
    ) {
        Label rankLabel = new Label(
                String.valueOf(rank)
        );

        rankLabel.getStyleClass().add("section-count");

        Label name = new Label(
                safeText(
                        building.name(),
                        "Unnamed building"
                )
        );

        name.getStyleClass().add("course-name");
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        HBox row = new HBox(
                8,
                rankLabel,
                name
        );

        row.getStyleClass().add("course-row");
        row.setAlignment(Pos.CENTER_LEFT);

        if (index == 0) {
            row.getChildren().add(
                    buildStepBadge(
                            "Start",
                            "selected-badge"
                    )
            );

        } else if (index == total - 1) {
            row.getChildren().add(
                    buildStepBadge(
                            "Destination",
                            "available"
                    )
            );
        }

        Label id = new Label(
                safeText(
                        building.buildingId(),
                        "Unknown"
                )
        );

        id.getStyleClass().add("course-id");

        row.getChildren().add(id);

        return row;
    }

    private Label buildStepBadge(
            String text,
            String styleClass
    ) {
        Label badge = new Label(text);

        badge.getStyleClass().addAll(
                "availability-badge",
                styleClass
        );

        return badge;
    }

    private Label buildBuildingNameLabel(Building building) {
        Label label = new Label(buildingLabel(building));

        label.getStyleClass().add("course-name");
        label.setWrapText(true);

        return label;
    }

    private Label buildWarning(String text) {
        Label warning = new Label(text);

        warning.getStyleClass().add(
                "course-unavailable-reason"
        );

        warning.setWrapText(true);

        return warning;
    }

    private Label buildError(String text) {
        Label error = new Label(text);

        error.getStyleClass().add(
                "exam-unresolved-warning"
        );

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
            return String.valueOf(
                    (long) Math.rint(distance)
            );
        }

        return String.format(
                Locale.US,
                "%.2f",
                distance
        );
    }

    private String buildingLabel(Building building) {
        if (building == null) {
            return "Unknown building";
        }

        return safeText(
                building.name(),
                "Unnamed building"
        )
                + " ("
                + safeText(
                        building.buildingId(),
                        "Unknown ID"
                )
                + ")";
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

    private String safeText(
            String text,
            String fallback
    ) {
        return text == null || text.isEmpty()
                ? fallback
                : text;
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

    private static class ComponentResult {

        private final int[] componentIds;
        private final int count;

        private ComponentResult(
                int[] componentIds,
                int count
        ) {
            this.componentIds = componentIds;
            this.count = count;
        }
    }

    private static class MstResult {

        private final Edge[] edges;
        private final double totalWeight;

        private MstResult(
                Edge[] edges,
                double totalWeight
        ) {
            this.edges = edges;
            this.totalWeight = totalWeight;
        }
    }
}
