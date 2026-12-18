
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.services.PrerequisiteService;

import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * JavaFX screen for analyzing course prerequisites and dependencies.
 */
public class PrerequisiteAnalyzerView extends VBox {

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

    private Course[] courses = new Course[0];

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
                        "Arrows represent direct prerequisite relationships.",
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
            courseSelector.setDisable(true);
            return;
        }

        courseSelector.setDisable(false);
        courseSelector.getSelectionModel().selectFirst();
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

            /*
             * Topological sorting is impossible when a cycle exists.
             * Avoid calling studyOrder() in that case so the cycle
             * information remains visible in the UI.
             */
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

            displayGraph(selectedCourse, direct);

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

        } catch (UnsupportedOperationException exception) {
            clearAnalysis();

            showMessage(
                    "Prerequisite analysis is not implemented "
                            + "in PrerequisiteService yet."
            );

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

    /**
     * Displays the selected course and its direct prerequisites.
     *
     * The arrows represent actual direct prerequisite relationships.
     */
    private void displayGraph(
            Course selectedCourse,
            String[] prerequisites
    ) {
        graphSection.getChildren().clear();

        if (prerequisites == null || prerequisites.length == 0) {
            Label empty = new Label(
                    "This course does not require any prerequisite courses."
            );
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            graphSection.getChildren().addAll(
                    empty,
                    buildDependencyNode(
                            selectedCourse,
                            selectedCourse.courseId(),
                            true
                    )
            );

            return;
        }

        Label prerequisitesTitle = new Label("Direct Prerequisites");
        prerequisitesTitle.getStyleClass().add("section-caption");

        FlowPane prerequisiteNodes = new FlowPane();
        prerequisiteNodes.setHgap(12);
        prerequisiteNodes.setVgap(12);
        prerequisiteNodes.setAlignment(Pos.CENTER);

        for (String prerequisiteId : prerequisites) {
            Course prerequisite = findCourse(prerequisiteId);

            prerequisiteNodes.getChildren().add(
                    buildDependencyNode(
                            prerequisite,
                            prerequisiteId,
                            false
                    )
            );
        }

        Label connector = new Label("↓");
        connector.getStyleClass().add("graph-connector");
        connector.setMaxWidth(Double.MAX_VALUE);
        connector.setAlignment(Pos.CENTER);

        HBox selectedCourseContainer = new HBox(
                buildDependencyNode(
                        selectedCourse,
                        selectedCourse.courseId(),
                        true
                )
        );
        selectedCourseContainer.setAlignment(Pos.CENTER);

        graphSection.getChildren().addAll(
                prerequisitesTitle,
                prerequisiteNodes,
                connector,
                selectedCourseContainer
        );
    }

    private VBox buildDependencyNode(
            Course course,
            String fallbackText,
            boolean selected
    ) {
        String code = course == null
                ? safeText(fallbackText, "Unknown")
                : safeText(course.code(), safeText(fallbackText, "Unknown"));

        String name = course == null
                ? "Course details unavailable"
                : safeText(course.name(), "Unnamed course");

        Label codeLabel = new Label(code);
        codeLabel.getStyleClass().add("dependency-node-code");
        codeLabel.setWrapText(true);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("dependency-node-name");
        nameLabel.setWrapText(true);

        Label roleLabel = new Label(
                selected ? "Selected Course" : "Required Course"
        );
        roleLabel.getStyleClass().add("dependency-node-role");

        VBox node = new VBox(
                5,
                codeLabel,
                nameLabel,
                roleLabel
        );

        node.getStyleClass().add("dependency-node");

        if (selected) {
            node.getStyleClass().add("selected-dependency-node");
        }

        node.setPrefWidth(210);
        node.setMaxWidth(240);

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
            /*
             * The values returned by studyOrder() are graph vertex indices,
             * not course IDs or course codes.
             */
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
        graphSection.getChildren().clear();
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
