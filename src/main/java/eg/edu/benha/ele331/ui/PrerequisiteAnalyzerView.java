
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.services.PrerequisiteService;
import eg.edu.benha.ele331.structures.Edge;

import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Scale;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PrerequisiteAnalyzerView extends VBox {

    private static final double NODE_WIDTH = 180;
    private static final double NODE_HEIGHT = 94;
    private static final double HORIZONTAL_GAP = 250;
    private static final double VERTICAL_GAP = 130;
    private static final double GRAPH_PADDING = 50;

    private final PrerequisiteService service;

    private final VBox content = new VBox(16);
    private final ComboBox<Course> courseSelector = new ComboBox<>();

    private final FlowPane summaryRow = new FlowPane();
    private final VBox indirectPrerequisitesSection = new VBox(8);
    private final VBox dependentsSection = new VBox(8);
    private final VBox graphSection = new VBox(12);
    private final VBox studyOrderSection = new VBox(10);

    private final Label cycleStatus = new Label();
    private final Label statusMessage = new Label();
    private final Label graphInfo = new Label();

    private final ScrollPane graphScrollPane = new ScrollPane();
    private final Pane graphCanvas = new Pane();
    private final Group graphGroup = new Group();
    private final Scale graphScale = new Scale(1, 1, 0, 0);

    private Course[] courses = new Course[0];
    private double zoomLevel = 1.0;

    public PrerequisiteAnalyzerView() {
        this(new PrerequisiteService());
    }

    public PrerequisiteAnalyzerView(PrerequisiteService service) {
        if (service == null) {
            throw new IllegalArgumentException(
                    "PrerequisiteService cannot be null"
            );
        }

        this.service = service;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);
        getStyleClass().add("dashboard-content");

        graphGroup.getChildren().add(graphCanvas);
        graphGroup.getTransforms().add(graphScale);

        buildScreen();
        loadCourses();
    }

    private void buildScreen() {
        Label heading = new Label("Prerequisite Analyzer");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Explore course dependencies, prerequisite relationships, "
                        + "and a valid study order."
        );
        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox header = new VBox(6, heading, description);
        header.getStyleClass().add("dashboard-heading-section");

        VBox selectorCard = new VBox(10);
        selectorCard.getStyleClass().add("dashboard-card");

        Label selectorTitle = new Label("Select a Course");
        selectorTitle.getStyleClass().add("section-title");

        Label selectorDescription = new Label(
                "Choose a course to explore its prerequisite relationships."
        );
        selectorDescription.getStyleClass().add("section-caption");
        selectorDescription.setWrapText(true);

        courseSelector.setMaxWidth(Double.MAX_VALUE);

        courseSelector.setConverter(new StringConverter<Course>() {
            @Override
            public String toString(Course course) {
                if (course == null) {
                    return "";
                }

                return course.code() + " - " + course.name();
            }

            @Override
            public Course fromString(String value) {
                return null;
            }
        });

        courseSelector.setOnAction(event -> {
            Course selected = courseSelector.getValue();

            if (selected != null) {
                showAnalysis(selected.courseId());
            }
        });

        selectorCard.getChildren().addAll(
                selectorTitle,
                selectorDescription,
                courseSelector
        );

        statusMessage.getStyleClass().add("analysis-context");
        statusMessage.setWrapText(true);

        summaryRow.getStyleClass().add("analysis-summary-row");
        summaryRow.setHgap(12);
        summaryRow.setVgap(12);

        content.getChildren().addAll(
                header,
                selectorCard,
                statusMessage,
                summaryRow,
                buildAnalysisCard(
                        "Prerequisite Graph",
                        "The complete course dependency graph. Arrows point "
                                + "from prerequisite courses to the courses "
                                + "that depend on them.",
                        graphSection
                ),
                buildAnalysisCard(
                        "Indirect Prerequisites",
                        "These courses are prerequisites through one or more "
                                + "intermediate courses, rather than direct requirements.",
                        indirectPrerequisitesSection
                ),
                buildAnalysisCard(
                        "Dependent Courses",
                        "All courses that depend on this course, directly "
                                + "or through other prerequisite relationships.",
                        dependentsSection
                ),
                buildOverviewCard()
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("dashboard-scroll");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().add(scrollPane);

        graphSection.getChildren().add(buildGraphViewer());
    }

    private VBox buildAnalysisCard(
            String titleText,
            String descriptionText,
            VBox sectionContent
    ) {
        VBox card = new VBox(10);
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(titleText);
        title.getStyleClass().add("section-title");

        Label description = new Label(descriptionText);
        description.getStyleClass().add("section-caption");
        description.setWrapText(true);

        card.getChildren().addAll(
                title,
                description,
                sectionContent
        );

        return card;
    }

    private VBox buildOverviewCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");

        Label title = new Label("Graph Analysis");
        title.getStyleClass().add("section-title");

        Label cycleTitle = new Label("Cycle Detection");
        cycleTitle.getStyleClass().add("section-caption");

        cycleStatus.getStyleClass().add("graph-status");
        cycleStatus.setWrapText(true);

        Label orderTitle = new Label("Topological Study Order");
        orderTitle.getStyleClass().add("section-caption");

        Label orderDescription = new Label(
                "The numbered cards show one valid ordering of all courses "
                        + "that respects their prerequisite dependencies. "
                        + "Two consecutive courses are not necessarily directly dependent."
        );
        orderDescription.getStyleClass().add("section-caption");
        orderDescription.setWrapText(true);

        card.getChildren().addAll(
                title,
                cycleTitle,
                cycleStatus,
                orderTitle,
                orderDescription,
                studyOrderSection
        );

        return card;
    }

    private VBox buildGraphViewer() {
        VBox viewer = new VBox(10);
        viewer.getStyleClass().add("prerequisite-graph-viewer");

        HBox toolbar = new HBox(8);
        toolbar.setAlignment(Pos.CENTER_RIGHT);

        Button zoomOutButton = new Button("−");
        zoomOutButton.getStyleClass().add("graph-zoom-button");
        zoomOutButton.setTooltip(new Tooltip("Zoom out"));
        zoomOutButton.setOnAction(event -> changeZoom(-0.1));

        Button resetZoomButton = new Button("Reset");
        resetZoomButton.getStyleClass().add("graph-zoom-button");
        resetZoomButton.setTooltip(new Tooltip("Reset zoom"));
        resetZoomButton.setOnAction(event -> resetZoom());

        Button zoomInButton = new Button("+");
        zoomInButton.getStyleClass().add("graph-zoom-button");
        zoomInButton.setTooltip(new Tooltip("Zoom in"));
        zoomInButton.setOnAction(event -> changeZoom(0.1));

        toolbar.getChildren().addAll(
                zoomOutButton,
                resetZoomButton,
                zoomInButton
        );

        graphInfo.getStyleClass().add("section-caption");
        graphInfo.setWrapText(true);

        graphScrollPane.setContent(graphGroup);
        graphScrollPane.setFitToHeight(false);
        graphScrollPane.setFitToWidth(false);
        graphScrollPane.setPannable(true);
        graphScrollPane.setMinHeight(430);
        graphScrollPane.setPrefHeight(560);
        graphScrollPane.getStyleClass().add("prerequisite-graph-scroll");

        Label hint = new Label(
                "Click any course node to analyze it. Use the scrollbars "
                        + "or drag the graph to explore all courses."
        );
        hint.getStyleClass().add("section-caption");
        hint.setWrapText(true);

        viewer.getChildren().addAll(
                toolbar,
                graphInfo,
                graphScrollPane,
                buildGraphLegend(),
                hint
        );

        VBox.setVgrow(graphScrollPane, Priority.ALWAYS);

        return viewer;
    }

    private FlowPane buildGraphLegend() {
        FlowPane legend = new FlowPane();
        legend.setHgap(16);
        legend.setVgap(8);

        legend.getChildren().addAll(
                buildLegendItem("Selected course", "graph-legend-selected"),
                buildLegendItem("Prerequisites", "graph-legend-prerequisite"),
                buildLegendItem("Dependent courses", "graph-legend-dependent"),
                buildLegendItem("Other courses", "graph-legend-neutral")
        );

        return legend;
    }

    private HBox buildLegendItem(String text, String markerStyle) {
        Label marker = new Label();
        marker.getStyleClass().addAll(
                "graph-legend-marker",
                markerStyle
        );

        Label label = new Label(text);
        label.getStyleClass().add("section-caption");

        HBox item = new HBox(7, marker, label);
        item.setAlignment(Pos.CENTER_LEFT);

        return item;
    }

    private void changeZoom(double amount) {
        zoomLevel = Math.max(0.5, Math.min(1.8, zoomLevel + amount));
        graphScale.setX(zoomLevel);
        graphScale.setY(zoomLevel);
    }

    private void resetZoom() {
        zoomLevel = 1.0;
        graphScale.setX(zoomLevel);
        graphScale.setY(zoomLevel);
    }

    private void loadCourses() {
        Course[] loadedCourses = DataLoader.courses();

        courses = loadedCourses == null
                ? new Course[0]
                : loadedCourses;

        courseSelector.getItems().clear();

        for (Course course : courses) {
            if (course != null) {
                courseSelector.getItems().add(course);
            }
        }

        if (courseSelector.getItems().isEmpty()) {
            statusMessage.setText("No course data is available.");
            graphInfo.setText("No course data is available.");
            courseSelector.setDisable(true);
            graphCanvas.getChildren().clear();
            return;
        }

        courseSelector.setDisable(false);
        courseSelector.getSelectionModel().selectFirst();
        showAnalysis(courseSelector.getValue().courseId());
    }

    public void showAnalysis(String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            showMessage("Please select a valid course.");
            return;
        }

        Course selectedCourse = findCourse(courseId);

        if (selectedCourse == null) {
            showMessage("The selected course could not be found.");
            return;
        }

        try {
            String[] direct = service.directPrerequisites(courseId);
            String[] indirect = service.indirectPrerequisites(courseId);
            String[] dependent = service.dependents(courseId);

            boolean hasCycle = service.hasCycle();

            int[] order = hasCycle
                    ? new int[0]
                    : service.studyOrder();

            statusMessage.setText(
                    "Analysis for "
                            + safeText(selectedCourse.code(), "Unknown")
                            + " - "
                            + safeText(selectedCourse.name(), "Unnamed course")
            );

            displaySummary(
                    direct.length,
                    indirect.length,
                    dependent.length
            );

            displayGraph(
                    selectedCourse,
                    direct,
                    indirect,
                    dependent,
                    hasCycle
            );

            displayCourses(
                    indirectPrerequisitesSection,
                    indirect,
                    "No indirect prerequisites found."
            );

            displayCourses(
                    dependentsSection,
                    dependent,
                    "No dependent courses found."
            );

            displayCycleStatus(hasCycle);
            displayStudyOrder(order, hasCycle);

        } catch (RuntimeException exception) {
            clearAnalysis();

            showMessage(
                    "Unable to analyze this course: "
                            + exception.getMessage()
            );
        }
    }

    private void displaySummary(
            int directCount,
            int indirectCount,
            int dependentCount
    ) {
        summaryRow.getChildren().clear();

        summaryRow.getChildren().addAll(
                buildSummaryCard(
                        String.valueOf(directCount),
                        "Direct Prerequisites"
                ),
                buildSummaryCard(
                        String.valueOf(indirectCount),
                        "Indirect Prerequisites"
                ),
                buildSummaryCard(
                        String.valueOf(dependentCount),
                        "Dependent Courses"
                )
        );
    }

    private VBox buildSummaryCard(String valueText, String labelText) {
        Label value = new Label(valueText);
        value.getStyleClass().add("summary-value");

        Label label = new Label(labelText);
        label.getStyleClass().add("summary-label");
        label.setWrapText(true);

        VBox card = new VBox(6, value, label);
        card.getStyleClass().addAll(
                "summary-card",
                "analysis-summary-card"
        );

        return card;
    }

    private void displayGraph(
            Course selectedCourse,
            String[] directPrerequisites,
            String[] indirectPrerequisites,
            String[] dependentCourses,
            boolean hasCycle
    ) {
        graphCanvas.getChildren().clear();
        resetZoom();

        if (courses.length == 0) {
            graphInfo.setText("No course data is available.");
            return;
        }

        Set<String> directIds = toIdSet(directPrerequisites);
        Set<String> indirectIds = toIdSet(indirectPrerequisites);
        Set<String> dependentIds = toIdSet(dependentCourses);

        Set<String> prerequisiteIds = new HashSet<>();
        prerequisiteIds.addAll(directIds);
        prerequisiteIds.addAll(indirectIds);

        Set<String> relatedIds = new HashSet<>();
        relatedIds.add(selectedCourse.courseId());
        relatedIds.addAll(prerequisiteIds);
        relatedIds.addAll(dependentIds);

        Map<Integer, Point2D> positions =
                calculateNodePositions(hasCycle);

        Edge[] edges = service.graphEdges();

        if (edges != null) {
            for (Edge edge : edges) {
                if (edge == null) {
                    continue;
                }

                Course fromCourse = service.getCourseByVertex(edge.from());
                Course toCourse = service.getCourseByVertex(edge.to());

                if (fromCourse == null || toCourse == null) {
                    continue;
                }

                Point2D fromPosition = positions.get(edge.from());
                Point2D toPosition = positions.get(edge.to());

                if (fromPosition == null || toPosition == null) {
                    continue;
                }

                boolean highlighted =
                        relatedIds.contains(fromCourse.courseId())
                                && relatedIds.contains(toCourse.courseId());

                addGraphEdge(
                        fromPosition,
                        toPosition,
                        highlighted
                );
            }
        }

        for (int vertex = 0; vertex < courses.length; vertex++) {
            Course course = service.getCourseByVertex(vertex);

            if (course == null) {
                continue;
            }

            Point2D position = positions.get(vertex);

            if (position == null) {
                continue;
            }

            VBox node = buildGraphNode(
                    course,
                    selectedCourse.courseId(),
                    directIds,
                    indirectIds,
                    dependentIds,
                    relatedIds
            );

            node.setLayoutX(position.getX());
            node.setLayoutY(position.getY());

            graphCanvas.getChildren().add(node);
        }

        graphInfo.setText(
                courses.length
                        + " courses • "
                        + (edges == null ? 0 : edges.length)
                        + " prerequisite relationships • Selected: "
                        + safeText(
                                selectedCourse.code(),
                                selectedCourse.courseId()
                        )
                        + (hasCycle ? " • Cycle detected" : "")
        );
    }

    private Set<String> toIdSet(String[] courseIds) {
        Set<String> result = new HashSet<>();

        if (courseIds == null) {
            return result;
        }

        for (String courseId : courseIds) {
            if (courseId != null) {
                result.add(courseId);
            }
        }

        return result;
    }

    private Map<Integer, Point2D> calculateNodePositions(
            boolean hasCycle
    ) {
        int vertexCount = courses.length;

        if (vertexCount == 0) {
            graphCanvas.setPrefSize(700, 400);
            graphCanvas.setMinSize(700, 400);
            return new HashMap<>();
        }

        if (hasCycle) {
            return calculateGridPositions(vertexCount);
        }

        int[] order = service.studyOrder();

        if (order == null || order.length != vertexCount) {
            return calculateGridPositions(vertexCount);
        }

        int[] layers = new int[vertexCount];
        Edge[] edges = service.graphEdges();

        if (edges == null) {
            return calculateGridPositions(vertexCount);
        }

        int maxLayer = 0;

        for (int vertex : order) {
            if (vertex < 0 || vertex >= vertexCount) {
                return calculateGridPositions(vertexCount);
            }

            for (Edge edge : edges) {
                if (edge == null || edge.from() != vertex) {
                    continue;
                }

                int target = edge.to();

                if (target < 0 || target >= vertexCount) {
                    continue;
                }

                layers[target] = Math.max(
                        layers[target],
                        layers[vertex] + 1
                );

                maxLayer = Math.max(maxLayer, layers[target]);
            }
        }

        List<List<Integer>> columns = new ArrayList<>();

        for (int i = 0; i <= maxLayer; i++) {
            columns.add(new ArrayList<>());
        }

        for (int vertex : order) {
            columns.get(layers[vertex]).add(vertex);
        }

        int maxRows = 1;

        for (List<Integer> column : columns) {
            maxRows = Math.max(maxRows, column.size());
        }

        double width = Math.max(
                850,
                GRAPH_PADDING * 2
                        + (columns.size() - 1) * HORIZONTAL_GAP
                        + NODE_WIDTH
        );

        double height = Math.max(
                430,
                GRAPH_PADDING * 2
                        + (maxRows - 1) * VERTICAL_GAP
                        + NODE_HEIGHT
        );

        Map<Integer, Point2D> positions = new HashMap<>();

        for (int columnIndex = 0;
             columnIndex < columns.size();
             columnIndex++) {

            List<Integer> column = columns.get(columnIndex);

            for (int rowIndex = 0;
                 rowIndex < column.size();
                 rowIndex++) {

                int vertex = column.get(rowIndex);

                double x = GRAPH_PADDING
                        + columnIndex * HORIZONTAL_GAP;

                double columnHeight =
                        (column.size() - 1) * VERTICAL_GAP;

                double y = (height - columnHeight - NODE_HEIGHT) / 2
                        + rowIndex * VERTICAL_GAP;

                positions.put(vertex, new Point2D(x, y));
            }
        }

        graphCanvas.setPrefSize(width, height);
        graphCanvas.setMinSize(width, height);

        return positions;
    }

    private Map<Integer, Point2D> calculateGridPositions(
            int vertexCount
    ) {
        Map<Integer, Point2D> positions = new HashMap<>();

        int columns = (int) Math.ceil(Math.sqrt(vertexCount));
        int rows = (int) Math.ceil((double) vertexCount / columns);

        double width = Math.max(
                850,
                GRAPH_PADDING * 2
                        + (columns - 1) * HORIZONTAL_GAP
                        + NODE_WIDTH
        );

        double height = Math.max(
                430,
                GRAPH_PADDING * 2
                        + (rows - 1) * VERTICAL_GAP
                        + NODE_HEIGHT
        );

        for (int vertex = 0; vertex < vertexCount; vertex++) {
            int column = vertex % columns;
            int row = vertex / columns;

            double x = GRAPH_PADDING
                    + column * HORIZONTAL_GAP;

            double y = GRAPH_PADDING
                    + row * VERTICAL_GAP;

            positions.put(vertex, new Point2D(x, y));
        }

        graphCanvas.setPrefSize(width, height);
        graphCanvas.setMinSize(width, height);

        return positions;
    }

    private void addGraphEdge(
            Point2D fromPosition,
            Point2D toPosition,
            boolean highlighted
    ) {
        Point2D fromCenter = new Point2D(
                fromPosition.getX() + NODE_WIDTH / 2,
                fromPosition.getY() + NODE_HEIGHT / 2
        );

        Point2D toCenter = new Point2D(
                toPosition.getX() + NODE_WIDTH / 2,
                toPosition.getY() + NODE_HEIGHT / 2
        );

        double deltaX = toCenter.getX() - fromCenter.getX();
        double deltaY = toCenter.getY() - fromCenter.getY();
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        if (distance == 0) {
            return;
        }

        double unitX = deltaX / distance;
        double unitY = deltaY / distance;

        double boundary = boundaryDistance(unitX, unitY);

        double startX = fromCenter.getX() + unitX * boundary;
        double startY = fromCenter.getY() + unitY * boundary;

        double tipX = toCenter.getX() - unitX * boundary;
        double tipY = toCenter.getY() - unitY * boundary;

        double arrowLength = 12;
        double arrowWidth = 6;

        double baseX = tipX - unitX * arrowLength;
        double baseY = tipY - unitY * arrowLength;

        Line line = new Line(
                startX,
                startY,
                baseX,
                baseY
        );
        line.getStyleClass().add("prerequisite-edge");

        Polygon arrow = new Polygon(
                tipX,
                tipY,
                baseX - unitY * arrowWidth,
                baseY + unitX * arrowWidth,
                baseX + unitY * arrowWidth,
                baseY - unitX * arrowWidth
        );
        arrow.getStyleClass().add("prerequisite-arrow");

        if (highlighted) {
            line.getStyleClass().add("prerequisite-edge-highlighted");
            arrow.getStyleClass().add("prerequisite-arrow-highlighted");
        }

        graphCanvas.getChildren().addAll(line, arrow);
    }

    private double boundaryDistance(double unitX, double unitY) {
        double horizontalDistance =
                Math.abs(unitX) < 0.0001
                        ? Double.POSITIVE_INFINITY
                        : (NODE_WIDTH / 2) / Math.abs(unitX);

        double verticalDistance =
                Math.abs(unitY) < 0.0001
                        ? Double.POSITIVE_INFINITY
                        : (NODE_HEIGHT / 2) / Math.abs(unitY);

        return Math.min(horizontalDistance, verticalDistance);
    }

    private VBox buildGraphNode(
            Course course,
            String selectedCourseId,
            Set<String> directIds,
            Set<String> indirectIds,
            Set<String> dependentIds,
            Set<String> relatedIds
    ) {
        String courseId = course.courseId();

        Label codeLabel = new Label(
                safeText(course.code(), courseId)
        );
        codeLabel.getStyleClass().add("prerequisite-graph-node-code");
        codeLabel.setWrapText(true);

        Label nameLabel = new Label(
                safeText(course.name(), "Unnamed course")
        );
        nameLabel.getStyleClass().add("prerequisite-graph-node-name");
        nameLabel.setWrapText(true);

        String role;

        if (courseId.equals(selectedCourseId)) {
            role = "Selected Course";
        } else if (directIds.contains(courseId)) {
            role = "Direct Prerequisite";
        } else if (indirectIds.contains(courseId)) {
            role = "Indirect Prerequisite";
        } else if (dependentIds.contains(courseId)) {
            role = "Dependent Course";
        } else {
            role = "Course";
        }

        Label roleLabel = new Label(role);
        roleLabel.getStyleClass().add("prerequisite-graph-node-role");

        VBox node = new VBox(
                5,
                codeLabel,
                nameLabel,
                roleLabel
        );

        node.getStyleClass().add("prerequisite-graph-node");

        if (courseId.equals(selectedCourseId)) {
            node.getStyleClass().add("graph-node-selected");
        } else if (directIds.contains(courseId)) {
            node.getStyleClass().add("graph-node-direct-prerequisite");
        } else if (indirectIds.contains(courseId)) {
            node.getStyleClass().add("graph-node-prerequisite");
        } else if (dependentIds.contains(courseId)) {
            node.getStyleClass().add("graph-node-dependent");
        } else if (!relatedIds.contains(courseId)) {
            node.getStyleClass().add("graph-node-subdued");
        }

        node.setPrefSize(NODE_WIDTH, NODE_HEIGHT);
        node.setMinSize(NODE_WIDTH, NODE_HEIGHT);
        node.setMaxSize(NODE_WIDTH, NODE_HEIGHT);

        node.setOnMouseClicked(event -> {
            courseSelector.getSelectionModel().select(course);
            showAnalysis(courseId);
        });

        Tooltip.install(node, new Tooltip(
                safeText(course.code(), courseId)
                        + " - "
                        + safeText(course.name(), "Unnamed course")
                        + "\nClick to analyze this course."
        ));

        return node;
    }

    private void displayCourses(
            VBox section,
            String[] courseIds,
            String emptyMessage
    ) {
        section.getChildren().clear();

        if (courseIds == null || courseIds.length == 0) {
            addEmptyMessage(section, emptyMessage);
            return;
        }

        FlowPane flow = new FlowPane();
        flow.setHgap(10);
        flow.setVgap(10);

        for (String courseId : courseIds) {
            Course course = findCourse(courseId);

            flow.getChildren().add(
                    buildRelationshipChip(course, courseId)
            );
        }

        section.getChildren().add(flow);
    }

    private HBox buildRelationshipChip(
            Course course,
            String fallbackText
    ) {
        String code = course == null
                ? safeText(fallbackText, "Unknown")
                : safeText(course.code(), safeText(fallbackText, "Unknown"));

        String name = course == null
                ? "Course details unavailable"
                : safeText(course.name(), "Unnamed course");

        Label codeLabel = new Label(code);
        codeLabel.getStyleClass().add("relationship-course-code");

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("relationship-course-name");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(220);

        HBox chip = new HBox(8, codeLabel, nameLabel);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.getStyleClass().add("relationship-course-chip");

        return chip;
    }

    private void displayCycleStatus(boolean hasCycle) {
        cycleStatus.getStyleClass().removeAll(
                "graph-status-valid",
                "graph-status-invalid"
        );

        if (hasCycle) {
            cycleStatus.setText(
                    "A cycle was detected. A valid topological study order "
                            + "cannot be generated."
            );

            cycleStatus.getStyleClass().add("graph-status-invalid");

        } else {
            cycleStatus.setText(
                    "No cycles detected. The prerequisite graph is valid."
            );

            cycleStatus.getStyleClass().add("graph-status-valid");
        }
    }

    private void displayStudyOrder(int[] order, boolean hasCycle) {
        studyOrderSection.getChildren().clear();

        if (hasCycle) {
            addEmptyMessage(
                    studyOrderSection,
                    "Study order is unavailable because the graph contains a cycle."
            );
            return;
        }

        if (order == null || order.length == 0) {
            addEmptyMessage(
                    studyOrderSection,
                    "No study order available."
            );
            return;
        }

        FlowPane flow = new FlowPane();
        flow.setHgap(10);
        flow.setVgap(10);

        for (int i = 0; i < order.length; i++) {
            Course course = service.getCourseByVertex(order[i]);

            flow.getChildren().add(
                    buildStudyOrderCard(course, i + 1)
            );
        }

        studyOrderSection.getChildren().add(flow);
    }

    private HBox buildStudyOrderCard(Course course, int position) {
        Label number = new Label(String.valueOf(position));
        number.getStyleClass().add("study-order-number");

        Label code = new Label(
                course == null
                        ? "Unknown course"
                        : safeText(course.code(), "Unknown code")
        );
        code.getStyleClass().add("study-order-code");

        Label name = new Label(
                course == null
                        ? "Course details unavailable"
                        : safeText(course.name(), "Unnamed course")
        );
        name.getStyleClass().add("study-order-name");
        name.setWrapText(true);

        VBox details = new VBox(4, code, name);
        HBox.setHgrow(details, Priority.ALWAYS);

        HBox card = new HBox(12, number, details);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("study-order-item");
        card.setPrefWidth(220);

        return card;
    }

    private Course findCourse(String courseId) {
        if (courseId == null) {
            return null;
        }

        for (Course course : courses) {
            if (course != null
                    && courseId.equals(course.courseId())) {
                return course;
            }
        }

        return null;
    }

    private void addEmptyMessage(VBox section, String message) {
        Label empty = new Label(message);
        empty.getStyleClass().add("empty-state");
        empty.setWrapText(true);

        section.getChildren().add(empty);
    }

    private void showMessage(String message) {
        statusMessage.setText(message);
    }

    private void clearAnalysis() {
        summaryRow.getChildren().clear();
        graphCanvas.getChildren().clear();
        graphInfo.setText("");

        indirectPrerequisitesSection.getChildren().clear();
        dependentsSection.getChildren().clear();
        studyOrderSection.getChildren().clear();

        cycleStatus.setText("");

        cycleStatus.getStyleClass().removeAll(
                "graph-status-valid",
                "graph-status-invalid"
        );
    }

    private String safeText(String value, String fallback) {
        return value == null || value.trim().isEmpty()
                ? fallback
                : value;
    }
}
