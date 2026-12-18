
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

    private final VBox directPrerequisitesSection = new VBox(8);
    private final VBox indirectPrerequisitesSection = new VBox(8);
    private final VBox dependentsSection = new VBox(8);
    private final VBox graphSection = new VBox(8);

    private final Label cycleStatus = new Label();
    private final Label studyOrder = new Label();
    private final Label statusMessage = new Label();

    private Course[] courses = new Course[0];

    public PrerequisiteAnalyzerView() {
        this(new PrerequisiteService());
    }

    public PrerequisiteAnalyzerView(PrerequisiteService service) {
        if (service == null) {
            throw new IllegalArgumentException("PrerequisiteService cannot be null");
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
                "Explore direct and indirect prerequisites, dependent courses, "
                        + "and the recommended study order."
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
                "Choose a course to analyze its prerequisite relationships."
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

        statusMessage.getStyleClass().add("empty-state");
        statusMessage.setWrapText(true);

        content.getChildren().addAll(
                header,
                selectorCard,
                statusMessage,
                buildAnalysisCard("Direct Prerequisites", directPrerequisitesSection),
                buildAnalysisCard("Indirect Prerequisites", indirectPrerequisitesSection),
                buildAnalysisCard("Dependent Courses", dependentsSection),
                buildAnalysisCard("Prerequisite Graph", graphSection),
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

    private VBox buildAnalysisCard(String titleText, VBox sectionContent) {
        VBox card = new VBox(10);
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(titleText);
        title.getStyleClass().add("section-title");

        card.getChildren().addAll(title, sectionContent);
        return card;
    }

    private VBox buildOverviewCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("dashboard-card");

        Label title = new Label("Graph Analysis");
        title.getStyleClass().add("section-title");

        Label cycleTitle = new Label("Cycle Detection");
        cycleTitle.getStyleClass().add("section-caption");

        cycleStatus.getStyleClass().add("course-name");
        cycleStatus.setWrapText(true);

        Label orderTitle = new Label("Topological Study Order");
        orderTitle.getStyleClass().add("section-caption");

        studyOrder.getStyleClass().add("course-prerequisites");
        studyOrder.setWrapText(true);

        card.getChildren().addAll(
                title,
                cycleTitle,
                cycleStatus,
                orderTitle,
                studyOrder
        );

        return card;
    }

    private void loadCourses() {
        Course[] loadedCourses = DataLoader.courses();

        if (loadedCourses == null) {
            courses = new Course[0];
        } else {
            courses = loadedCourses;
        }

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
            int[] order = service.studyOrder();

            statusMessage.setText(
                    "Analysis for " + selectedCourse.code()
                            + " - " + selectedCourse.name()
            );

            displayCourses(directPrerequisitesSection, direct);
            displayCourses(indirectPrerequisitesSection, indirect);
            displayCourses(dependentsSection, dependent);

            displayGraph(selectedCourse, direct);

            cycleStatus.setText(
                    hasCycle
                            ? "A cycle was detected in the prerequisite graph."
                            : "No cycles detected. The prerequisite graph is valid."
            );

            studyOrder.setText(formatStudyOrder(order));

        } catch (UnsupportedOperationException exception) {
            clearAnalysis();
            showMessage(
                    "Prerequisite analysis is not implemented in "
                            + "PrerequisiteService yet."
            );

        } catch (RuntimeException exception) {
            clearAnalysis();
            showMessage(
                    "Unable to analyze this course: "
                            + exception.getMessage()
            );
        }
    }

    private void displayCourses(VBox section, String[] courseIds) {
        section.getChildren().clear();

        if (courseIds == null || courseIds.length == 0) {
            addEmptyMessage(section, "No courses found.");
            return;
        }

        FlowPane flow = new FlowPane();
        flow.setHgap(8);
        flow.setVgap(8);

        for (String courseId : courseIds) {
            Course course = findCourse(courseId);

            String text;

            if (course == null) {
                text = courseId == null ? "Unknown course" : courseId;
            } else {
                text = course.code() + " - " + course.name();
            }

            Label courseLabel = new Label(text);
            courseLabel.getStyleClass().add("availability-badge");

            flow.getChildren().add(courseLabel);
        }

        section.getChildren().add(flow);
    }

    private void displayGraph(Course selectedCourse, String[] prerequisites) {
        graphSection.getChildren().clear();

        if (prerequisites == null || prerequisites.length == 0) {
            addEmptyMessage(
                    graphSection,
                    "This course has no prerequisite relationships."
            );
            return;
        }

        FlowPane graph = new FlowPane();
        graph.setHgap(8);
        graph.setVgap(12);
        graph.setAlignment(Pos.CENTER_LEFT);

        for (String prerequisiteId : prerequisites) {
            Course prerequisite = findCourse(prerequisiteId);

            String prerequisiteCode = prerequisite == null
                    ? prerequisiteId
                    : prerequisite.code();

            Label prerequisiteNode = new Label(
                    prerequisiteCode == null ? "Unknown" : prerequisiteCode
            );
            prerequisiteNode.getStyleClass().add(
                    "availability-badge"
            );

            Label arrow = new Label("→");
            arrow.getStyleClass().add("course-name");

            graph.getChildren().addAll(prerequisiteNode, arrow);
        }

        Label selectedNode = new Label(selectedCourse.code());
        selectedNode.getStyleClass().addAll(
                "availability-badge",
                "selected-badge"
        );

        graph.getChildren().add(selectedNode);
        graphSection.getChildren().add(graph);
    }

    private String formatStudyOrder(int[] order) {
        if (order == null || order.length == 0) {
            return "No study order available.";
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < order.length; i++) {
            if (i > 0) {
                builder.append(" → ");
            }

            builder.append(order[i]);
        }

        return builder.toString();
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
        directPrerequisitesSection.getChildren().clear();
        indirectPrerequisitesSection.getChildren().clear();
        dependentsSection.getChildren().clear();
        graphSection.getChildren().clear();

        cycleStatus.setText("");
        studyOrder.setText("");
    }
}
