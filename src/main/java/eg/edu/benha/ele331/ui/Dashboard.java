package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Exam;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * JavaFX screen: reads input, calls one service, renders the result.
 */
public class Dashboard extends VBox {

    private final Consumer<String> navigator;
    private final List<String> screenNames;
    private final VBox content = new VBox();

    public Dashboard(Consumer<String> navigator, List<String> screenNames) {
        this.navigator = navigator;
        this.screenNames = screenNames;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add("dashboard-content");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.getStyleClass().add("dashboard-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().add(scrollPane);
        refresh();
    }

    public void refresh() {
        content.getChildren().clear();

        Course[] courses = DataLoader.courses();
        Exam[] exams = DataLoader.exams();
        Map<String, Course> coursesById = indexCourses(courses);

        content.getChildren().addAll(
                buildHeaderSection(),
                buildSummaryRow(courses, exams),
                buildCoursesCard(courses),
                buildLowerRow(exams, coursesById)
        );
    }

    private VBox buildHeaderSection() {
        Label heading = new Label("Dashboard");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label("A snapshot of your courses, exams, and planning tools.");
        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox section = new VBox(6, heading, description);
        section.getStyleClass().add("dashboard-heading-section");
        return section;
    }

    private FlowPane buildSummaryRow(Course[] courses, Exam[] exams) {
        int coursesWithPrerequisites = 0;
        for (Course course : courses) {
            if (course != null && course.prerequisiteCourseIds().length > 0) {
                coursesWithPrerequisites++;
            }
        }

        FlowPane row = new FlowPane();
        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildSummaryCard("Total Courses", String.valueOf(courses.length)),
                buildSummaryCard("Total Exams", String.valueOf(exams.length)),
                buildSummaryCard("Courses with Prerequisites", String.valueOf(coursesWithPrerequisites)),
                buildSummaryCard("Students", String.valueOf(DataLoader.students().length)),
                buildSummaryCard("Enrollments", String.valueOf(DataLoader.enrollments().length))
        );

        return row;
    }

    private VBox buildSummaryCard(String labelText, String valueText) {
        Label value = new Label(valueText);
        value.getStyleClass().add("summary-value");

        Label label = new Label(labelText);
        label.getStyleClass().add("summary-label");
        label.setWrapText(true);

        VBox card = new VBox(6, value, label);
        card.getStyleClass().add("summary-card");
        card.setAlignment(Pos.CENTER_LEFT);
        return card;
    }

    private VBox buildCoursesCard(Course[] courses) {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");

        Label title = new Label("Courses Overview");
        title.getStyleClass().add("section-title");

        Label caption = new Label("Courses available in the current dataset, including prerequisites.");
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (courses.length == 0) {
            Label empty = new Label("No course data is available.");
            empty.getStyleClass().add("empty-state");
            card.getChildren().add(empty);
            return card;
        }

        VBox courseList = new VBox();
        courseList.getStyleClass().add("course-list");

        for (Course course : courses) {
            if (course == null) {
                continue;
            }
            courseList.getChildren().add(buildCourseRow(course, courses));
        }

        card.getChildren().add(courseList);
        return card;
    }

    private VBox buildCourseRow(Course course, Course[] allCourses) {
        Label code = new Label(course.code());
        code.getStyleClass().add("course-code");

        Label name = new Label(course.name());
        name.getStyleClass().add("course-name");
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);

        HBox top = new HBox(10, code, name);
        top.setAlignment(Pos.CENTER_LEFT);

        String[] prerequisiteIds = course.prerequisiteCourseIds();
        String prerequisiteText;
        if (prerequisiteIds.length == 0) {
            prerequisiteText = "No prerequisites";
        } else {
            StringBuilder builder = new StringBuilder("Prerequisites: ");
            for (int i = 0; i < prerequisiteIds.length; i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(findCourseCode(allCourses, prerequisiteIds[i]));
            }
            prerequisiteText = builder.toString();
        }

        Label prerequisites = new Label(prerequisiteText);
        prerequisites.getStyleClass().add("course-prerequisites");
        prerequisites.setWrapText(true);

        VBox row = new VBox(2, top, prerequisites);
        row.getStyleClass().add("course-row");
        return row;
    }

    private HBox buildLowerRow(Exam[] exams, Map<String, Course> coursesById) {
        VBox examsCard = buildExamsCard(exams, coursesById);
        VBox quickNavCard = buildQuickNavigationCard();

        HBox.setHgrow(examsCard, Priority.ALWAYS);
        HBox.setHgrow(quickNavCard, Priority.ALWAYS);

        HBox row = new HBox(20, examsCard, quickNavCard);
        row.getStyleClass().add("dashboard-lower-row");
        return row;
    }

    private VBox buildExamsCard(Exam[] exams, Map<String, Course> coursesById) {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Exams Overview");
        title.getStyleClass().add("section-title");

        Label caption = new Label("Exam records in the current data. Exam dates are not available.");
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (exams.length == 0) {
            Label empty = new Label("No exam data is available.");
            empty.getStyleClass().add("empty-state");
            card.getChildren().add(empty);
            return card;
        }

        VBox examList = new VBox();
        examList.getStyleClass().add("course-list");

        for (Exam exam : exams) {
            if (exam == null) {
                continue;
            }

            Course course = coursesById.get(exam.courseId());
            String codeText = course != null ? course.code() : exam.courseId();
            String nameText = course != null ? course.name() : "Unknown course";

            Label code = new Label(codeText);
            code.getStyleClass().add("course-code");

            Label name = new Label(nameText);
            name.getStyleClass().add("course-name");
            name.setWrapText(true);
            HBox.setHgrow(name, Priority.ALWAYS);

            HBox top = new HBox(10, code, name);
            top.setAlignment(Pos.CENTER_LEFT);

            Label duration = new Label(exam.durationMinutes() + " min");
            duration.getStyleClass().add("exam-duration");

            VBox row = new VBox(2, top, duration);
            row.getStyleClass().add("course-row");
            examList.getChildren().add(row);
        }

        card.getChildren().add(examList);
        return card;
    }

    private VBox buildQuickNavigationCard() {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Quick Navigation");
        title.getStyleClass().add("section-title");

        Label caption = new Label("Jump to another screen in the planner.");
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        FlowPane links = new FlowPane();
        links.getStyleClass().add("quick-link-row");
        links.setHgap(10);
        links.setVgap(10);

        for (String screenName : screenNames) {
            if ("Dashboard".equals(screenName)) {
                continue;
            }
            Button button = new Button(screenName);
            button.getStyleClass().add("quick-link-button");
            button.setFocusTraversable(false);
            button.setOnAction(event -> navigator.accept(screenName));
            links.getChildren().add(button);
        }

        if (links.getChildren().isEmpty()) {
            Label empty = new Label("No screens are available.");
            empty.getStyleClass().add("empty-state");
            card.getChildren().addAll(title, caption, empty);
            return card;
        }

        card.getChildren().addAll(title, caption, links);
        return card;
    }

    private Map<String, Course> indexCourses(Course[] courses) {
        Map<String, Course> result = new HashMap<>();
        for (Course course : courses) {
            if (course != null && course.courseId() != null) {
                result.put(course.courseId(), course);
            }
        }
        return result;
    }

    private String findCourseCode(Course[] courses, String courseId) {
        for (Course course : courses) {
            if (course != null && course.courseId().equals(courseId)) {
                return course.code();
            }
        }
        return courseId;
    }
}
