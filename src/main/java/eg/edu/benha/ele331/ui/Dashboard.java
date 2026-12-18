
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.Student;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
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
 * Main dashboard providing a visual overview of the loaded
 * university course and exam data.
 */
public class Dashboard extends VBox {

    private static final int COURSE_PREVIEW_LIMIT = 6;
    private static final int EXAM_PREVIEW_LIMIT = 5;

    private final Consumer<String> navigator;
    private final List<String> screenNames;

    private final VBox content = new VBox();


    public Dashboard(
            Consumer<String> navigator,
            List<String> screenNames
    ) {
        this.navigator = navigator;
        this.screenNames = screenNames;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add(
                "dashboard-content"
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.getStyleClass().add(
                "dashboard-scroll"
        );

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        VBox.setVgrow(
                scrollPane,
                Priority.ALWAYS
        );

        getChildren().add(scrollPane);

        refresh();
    }


    /**
     * Reloads the dashboard using the current DataLoader snapshot.
     */
    public void refresh() {
        Course[] courses = safeArray(DataLoader.courses());
        Exam[] exams = safeArray(DataLoader.exams());
        Student[] students = safeArray(DataLoader.students());
        Enrollment[] enrollments = safeArray(DataLoader.enrollments());

        Map<String, Course> coursesById =
                indexCourses(courses);

        content.getChildren().clear();

        content.getChildren().addAll(
                buildHeaderSection(),

                buildSummaryRow(
                        courses,
                        exams,
                        students,
                        enrollments
                ),

                buildInsightsRow(
                        courses,
                        exams
                ),

                buildPreviewRow(
                        courses,
                        exams,
                        coursesById
                ),

                buildQuickNavigationCard()
        );
    }


    // =========================================================
    // Header
    // =========================================================

    private VBox buildHeaderSection() {
        Label eyebrow = new Label(
                "UNIVERSITY PLANNER"
        );

        eyebrow.getStyleClass().add(
                "dashboard-hero-eyebrow"
        );

        Label heading = new Label(
                "Dashboard"
        );

        heading.getStyleClass().add(
                "dashboard-hero-title"
        );

        Label description = new Label(
                "Your academic workspace at a glance. "
                        + "Explore courses, review exams, "
                        + "and navigate your planning tools."
        );

        description.getStyleClass().add(
                "dashboard-hero-description"
        );

        description.setWrapText(true);

        Button coursesButton = buildHeroButton(
                "Browse Courses",
                "Courses"
        );

        Button examsButton = buildHeroButton(
                "View Exams",
                "Exams"
        );

        HBox actions = new HBox(
                10,
                coursesButton,
                examsButton
        );

        actions.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox hero = new VBox(
                12,
                eyebrow,
                heading,
                description,
                actions
        );

        hero.getStyleClass().add(
                "dashboard-hero"
        );

        hero.setMaxWidth(Double.MAX_VALUE);

        return hero;
    }


    private Button buildHeroButton(
            String text,
            String destination
    ) {
        Button button = new Button(text);

        button.getStyleClass().add(
                "dashboard-hero-button"
        );

        button.setFocusTraversable(false);

        button.setDisable(
                !hasScreen(destination)
        );

        button.setOnAction(event ->
                navigateTo(destination)
        );

        return button;
    }


    // =========================================================
    // Summary Cards
    // =========================================================

    private FlowPane buildSummaryRow(
            Course[] courses,
            Exam[] exams,
            Student[] students,
            Enrollment[] enrollments
    ) {
        FlowPane row = new FlowPane();

        row.getStyleClass().add(
                "dashboard-summary-grid"
        );

        row.setHgap(12);
        row.setVgap(12);

        int coursesWithPrerequisites =
                countCoursesWithPrerequisites(courses);

        row.getChildren().addAll(
                buildMetricCard(
                        String.valueOf(courses.length),
                        "Total Courses",
                        "dashboard-metric-primary"
                ),

                buildMetricCard(
                        String.valueOf(exams.length),
                        "Total Exams",
                        "dashboard-metric-blue"
                ),

                buildMetricCard(
                        String.valueOf(students.length),
                        "Students",
                        "dashboard-metric-purple"
                ),

                buildMetricCard(
                        String.valueOf(enrollments.length),
                        "Enrollments",
                        "dashboard-metric-teal"
                ),

                buildMetricCard(
                        String.valueOf(coursesWithPrerequisites),
                        "Courses with Prerequisites",
                        "dashboard-metric-orange"
                )
        );

        return row;
    }


    private VBox buildMetricCard(
            String valueText,
            String labelText,
            String colorClass
    ) {
        Label value = new Label(valueText);

        value.getStyleClass().add(
                "dashboard-metric-value"
        );

        Label label = new Label(labelText);

        label.getStyleClass().add(
                "dashboard-metric-label"
        );

        label.setWrapText(true);

        VBox card = new VBox(
                9,
                value,
                label
        );

        card.getStyleClass().addAll(
                "summary-card",
                "dashboard-metric-card",
                colorClass
        );

        card.setAlignment(
                Pos.CENTER_LEFT
        );

        return card;
    }


    private int countCoursesWithPrerequisites(
            Course[] courses
    ) {
        int count = 0;

        for (Course course : courses) {
            if (course == null) {
                continue;
            }

            String[] prerequisites =
                    course.prerequisiteCourseIds();

            if (prerequisites != null
                    && prerequisites.length > 0) {

                count++;
            }
        }

        return count;
    }


    // =========================================================
    // Insights
    // =========================================================

    private HBox buildInsightsRow(
            Course[] courses,
            Exam[] exams
    ) {
        VBox prerequisiteCard =
                buildPrerequisiteInsight(courses);

        VBox examCard =
                buildExamInsight(exams);

        prerequisiteCard.setMaxWidth(Double.MAX_VALUE);
        examCard.setMaxWidth(Double.MAX_VALUE);

        prerequisiteCard.setMinWidth(0);
        examCard.setMinWidth(0);

        HBox.setHgrow(
                prerequisiteCard,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                examCard,
                Priority.ALWAYS
        );

        HBox row = new HBox(
                16,
                prerequisiteCard,
                examCard
        );

        row.getStyleClass().add(
                "dashboard-insights-row"
        );

        return row;
    }


    private VBox buildPrerequisiteInsight(
            Course[] courses
    ) {
        int total = courses.length;

        int withPrerequisites =
                countCoursesWithPrerequisites(courses);

        double ratio = total == 0
                ? 0
                : (double) withPrerequisites / total;

        int percentage =
                (int) Math.round(ratio * 100);

        Label title = new Label(
                "Prerequisite Overview"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label percentageLabel = new Label(
                percentage + "%"
        );

        percentageLabel.getStyleClass().add(
                "dashboard-insight-value"
        );

        Label description = new Label(
                withPrerequisites
                        + " out of "
                        + total
                        + " courses have prerequisite requirements."
        );

        description.getStyleClass().add(
                "section-caption"
        );

        description.setWrapText(true);

        ProgressBar progress = new ProgressBar(ratio);

        progress.setMaxWidth(Double.MAX_VALUE);

        progress.getStyleClass().add(
                "dashboard-progress"
        );

        Label legend = new Label(
                "Courses with prerequisites: "
                        + withPrerequisites
        );

        legend.getStyleClass().add(
                "dashboard-insight-caption"
        );

        VBox card = new VBox(
                12,
                title,
                percentageLabel,
                description,
                progress,
                legend
        );

        card.getStyleClass().addAll(
                "dashboard-card",
                "dashboard-insight-card"
        );

        return card;
    }


    private VBox buildExamInsight(
            Exam[] exams
    ) {
        long totalDuration = 0;

        int validDurations = 0;

        for (Exam exam : exams) {
            if (exam == null) {
                continue;
            }

            if (exam.durationMinutes() > 0) {
                totalDuration += exam.durationMinutes();
                validDurations++;
            }
        }

        String totalText = totalDuration + " min";

        String averageText = validDurations == 0
                ? "Not available"
                : Math.round(
                        (double) totalDuration / validDurations
                ) + " min";

        Label title = new Label(
                "Exam Overview"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label totalLabel = new Label(
                totalText
        );

        totalLabel.getStyleClass().add(
                "dashboard-insight-value"
        );

        Label description = new Label(
                "Combined duration of the exam records "
                        + "currently available in the dataset."
        );

        description.getStyleClass().add(
                "section-caption"
        );

        description.setWrapText(true);

        VBox divider = new VBox();
        divider.getStyleClass().add(
                "dashboard-insight-divider"
        );

        Label average = new Label(
                "Average duration: " + averageText
        );

        average.getStyleClass().add(
                "dashboard-insight-caption"
        );

        Label count = new Label(
                "Exam records: " + exams.length
        );

        count.getStyleClass().add(
                "dashboard-insight-caption"
        );

        VBox card = new VBox(
                12,
                title,
                totalLabel,
                description,
                divider,
                average,
                count
        );

        card.getStyleClass().addAll(
                "dashboard-card",
                "dashboard-insight-card"
        );

        return card;
    }


    // =========================================================
    // Preview Sections
    // =========================================================

    private HBox buildPreviewRow(
            Course[] courses,
            Exam[] exams,
            Map<String, Course> coursesById
    ) {
        VBox coursesCard =
                buildCoursesPreviewCard(courses);

        VBox examsCard =
                buildExamsPreviewCard(
                        exams,
                        coursesById
                );

        coursesCard.setMinWidth(0);
        examsCard.setMinWidth(0);

        coursesCard.setMaxWidth(Double.MAX_VALUE);
        examsCard.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                coursesCard,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                examsCard,
                Priority.ALWAYS
        );

        HBox row = new HBox(
                16,
                coursesCard,
                examsCard
        );

        row.getStyleClass().add(
                "dashboard-preview-row"
        );

        return row;
    }


    private VBox buildCoursesPreviewCard(
            Course[] courses
    ) {
        VBox card = createPreviewCard();

        card.getChildren().add(
                buildPreviewHeader(
                        "Courses",
                        "A quick look at the course catalog.",
                        "View All",
                        "Courses"
                )
        );

        if (courses.length == 0) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "No course data is available."
                    )
            );

            return card;
        }

        VBox list = new VBox();

        list.getStyleClass().add(
                "course-list"
        );

        int displayed = 0;

        for (Course course : courses) {
            if (course == null) {
                continue;
            }

            if (displayed >= COURSE_PREVIEW_LIMIT) {
                break;
            }

            list.getChildren().add(
                    buildCoursePreviewRow(course)
            );

            displayed++;
        }

        card.getChildren().add(list);

        card.getChildren().add(
                buildPreviewFooter(
                        displayed,
                        courses.length,
                        "courses"
                )
        );

        return card;
    }


    private HBox buildCoursePreviewRow(
            Course course
    ) {
        Label code = new Label(
                safeText(course.code(), "Unknown")
        );

        code.getStyleClass().add(
                "dashboard-preview-code"
        );

        Label name = new Label(
                safeText(course.name(), "Unnamed course")
        );

        name.getStyleClass().add(
                "course-name"
        );

        name.setWrapText(true);

        HBox.setHgrow(
                name,
                Priority.ALWAYS
        );

        String[] prerequisites =
                course.prerequisiteCourseIds();

        int count = prerequisites == null
                ? 0
                : prerequisites.length;

        Label prerequisiteBadge = new Label(
                count == 0
                        ? "No prerequisites"
                        : count + " prerequisite"
                                + (count == 1 ? "" : "s")
        );

        prerequisiteBadge.getStyleClass().add(
                "dashboard-preview-badge"
        );

        HBox row = new HBox(
                9,
                code,
                name,
                prerequisiteBadge
        );

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.getStyleClass().add(
                "dashboard-preview-row-item"
        );

        return row;
    }


    private VBox buildExamsPreviewCard(
            Exam[] exams,
            Map<String, Course> coursesById
    ) {
        VBox card = createPreviewCard();

        card.getChildren().add(
                buildPreviewHeader(
                        "Exams",
                        "Exam records available in the dataset.",
                        "View All",
                        "Exams"
                )
        );

        if (exams.length == 0) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "No exam data is available."
                    )
            );

            return card;
        }

        VBox list = new VBox();

        list.getStyleClass().add(
                "course-list"
        );

        int displayed = 0;

        for (Exam exam : exams) {
            if (exam == null) {
                continue;
            }

            if (displayed >= EXAM_PREVIEW_LIMIT) {
                break;
            }

            list.getChildren().add(
                    buildExamPreviewRow(
                            exam,
                            coursesById
                    )
            );

            displayed++;
        }

        card.getChildren().add(list);

        card.getChildren().add(
                buildPreviewFooter(
                        displayed,
                        exams.length,
                        "exams"
                )
        );

        return card;
    }


    private HBox buildExamPreviewRow(
            Exam exam,
            Map<String, Course> coursesById
    ) {
        Course course = coursesById.get(
                exam.courseId()
        );

        String codeText = course != null
                ? safeText(course.code(), "Unknown")
                : safeText(exam.courseId(), "Unknown");

        String nameText = course != null
                ? safeText(course.name(), "Unknown course")
                : "Course details unavailable";

        Label code = new Label(codeText);

        code.getStyleClass().add(
                "dashboard-preview-code"
        );

        Label name = new Label(nameText);

        name.getStyleClass().add(
                "course-name"
        );

        name.setWrapText(true);

        HBox.setHgrow(
                name,
                Priority.ALWAYS
        );

        Label duration = new Label(
                exam.durationMinutes() + " min"
        );

        duration.getStyleClass().add(
                "dashboard-preview-badge"
        );

        HBox row = new HBox(
                9,
                code,
                name,
                duration
        );

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.getStyleClass().add(
                "dashboard-preview-row-item"
        );

        return row;
    }


    private VBox createPreviewCard() {
        VBox card = new VBox(12);

        card.getStyleClass().addAll(
                "dashboard-card",
                "dashboard-preview-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }


    private HBox buildPreviewHeader(
            String titleText,
            String captionText,
            String buttonText,
            String destination
    ) {
        Label title = new Label(titleText);

        title.getStyleClass().add(
                "section-title"
        );

        Label caption = new Label(captionText);

        caption.getStyleClass().add(
                "section-caption"
        );

        caption.setWrapText(true);

        VBox heading = new VBox(
                4,
                title,
                caption
        );

        HBox.setHgrow(
                heading,
                Priority.ALWAYS
        );

        Button button = new Button(buttonText);

        button.getStyleClass().add(
                "dashboard-preview-button"
        );

        button.setFocusTraversable(false);

        button.setDisable(
                !hasScreen(destination)
        );

        button.setOnAction(event ->
                navigateTo(destination)
        );

        HBox header = new HBox(
                10,
                heading,
                button
        );

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        return header;
    }


    private HBox buildPreviewFooter(
            int displayed,
            int total,
            String itemName
    ) {
        Label text = new Label(
                "Showing "
                        + displayed
                        + " of "
                        + total
                        + " "
                        + itemName
        );

        text.getStyleClass().add(
                "dashboard-preview-footer"
        );

        HBox footer = new HBox(text);

        footer.setAlignment(
                Pos.CENTER_LEFT
        );

        return footer;
    }


    // =========================================================
    // Quick Navigation
    // =========================================================

    private VBox buildQuickNavigationCard() {
        VBox card = new VBox(12);

        card.getStyleClass().add(
                "dashboard-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(
                "Explore Planner"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label caption = new Label(
                "Open the tools available in the application."
        );

        caption.getStyleClass().add(
                "section-caption"
        );

        caption.setWrapText(true);

        FlowPane links = new FlowPane();

        links.setHgap(10);
        links.setVgap(10);

        links.getStyleClass().add(
                "dashboard-quick-links"
        );

        if (screenNames != null) {
            for (String screenName : screenNames) {
                if (screenName == null
                        || "Dashboard".equals(screenName)) {
                    continue;
                }

                Button button = new Button(screenName);

                button.getStyleClass().add(
                        "quick-link-button"
                );

                button.setFocusTraversable(false);

                button.setOnAction(event ->
                        navigateTo(screenName)
                );

                links.getChildren().add(button);
            }
        }

        if (links.getChildren().isEmpty()) {
            card.getChildren().addAll(
                    title,
                    caption,
                    buildEmptyMessage(
                            "No additional screens are available."
                    )
            );

            return card;
        }

        card.getChildren().addAll(
                title,
                caption,
                links
        );

        return card;
    }


    // =========================================================
    // Helpers
    // =========================================================

    private Map<String, Course> indexCourses(
            Course[] courses
    ) {
        Map<String, Course> result =
                new HashMap<>();

        for (Course course : courses) {
            if (course != null
                    && course.courseId() != null) {

                result.put(
                        course.courseId(),
                        course
                );
            }
        }

        return result;
    }


    private boolean hasScreen(String screenName) {
        return screenNames != null
                && screenNames.contains(screenName);
    }


    private void navigateTo(String screenName) {
        if (navigator != null
                && hasScreen(screenName)) {

            navigator.accept(screenName);
        }
    }


    private Label buildEmptyMessage(String message) {
        Label empty = new Label(message);

        empty.getStyleClass().add(
                "empty-state"
        );

        empty.setWrapText(true);

        return empty;
    }


    private String safeText(
            String value,
            String fallback
    ) {
        return value == null || value.trim().isEmpty()
                ? fallback
                : value;
    }


    private Course[] safeArray(Course[] values) {
        return values == null
                ? new Course[0]
                : values;
    }


    private Exam[] safeArray(Exam[] values) {
        return values == null
                ? new Exam[0]
                : values;
    }


    private Student[] safeArray(Student[] values) {
        return values == null
                ? new Student[0]
                : values;
    }


    private Enrollment[] safeArray(Enrollment[] values) {
        return values == null
                ? new Enrollment[0]
                : values;
    }
}
