
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Student;
import eg.edu.benha.ele331.services.CourseService;
import javafx.application.Platform;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JavaFX screen: browses courses, shows prerequisite availability for a student,
 * and manages temporary manual course selections.
 */
public class CoursesView extends VBox {

    private static final Map<String, Set<String>> SESSION_SELECTIONS =
            new LinkedHashMap<>();

    private final CourseService service;
    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);
    private final ComboBox<Student> studentSelector = new ComboBox<>();

    private boolean updatingStudentSelector;
    private String selectedStudentId;
    private Course[] courses = new Course[0];
    private List<Student> students = new ArrayList<>();
    private Student currentStudent;

    public CoursesView() {
        this(null);
    }

    public CoursesView(CourseService service) {
        this.service = service;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add("dashboard-content");

        scrollPane.getStyleClass().add("dashboard-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        configureStudentSelector();
        getChildren().add(scrollPane);

        refresh();
    }

    private void configureStudentSelector() {
        studentSelector.getStyleClass().add("student-selector");

        studentSelector.setConverter(new StringConverter<Student>() {
            @Override
            public String toString(Student student) {
                if (student == null) {
                    return "";
                }
                return student.name() + " (" + student.studentId() + ")";
            }

            @Override
            public Student fromString(String text) {
                return null;
            }
        });

        studentSelector.setOnAction(event -> {
            if (updatingStudentSelector) {
                return;
            }

            Student selected = studentSelector.getValue();
            selectedStudentId =
                    selected == null ? null : selected.studentId();

            refresh();
        });
    }

    public void refresh() {
        loadData();
        updateSelectedStudent();
        rebuildContent();
    }

    private void loadData() {
        Course[] loadedCourses = DataLoader.courses();
        List<Course> courseList = new ArrayList<>();

        if (loadedCourses != null) {
            for (Course course : loadedCourses) {
                if (course != null) {
                    courseList.add(course);
                }
            }
        }

        courses = courseList.toArray(new Course[0]);

        Student[] loadedStudents = DataLoader.students();
        students = new ArrayList<>();

        if (loadedStudents != null) {
            for (Student student : loadedStudents) {
                if (student != null) {
                    students.add(student);
                }
            }
        }
    }

    private void updateSelectedStudent() {
        Student desired = null;

        for (Student student : students) {
            if (student.studentId() != null
                    && student.studentId().equals(selectedStudentId)) {
                desired = student;
                break;
            }
        }

        if (desired == null && !students.isEmpty()) {
            desired = students.get(0);
        }

        currentStudent = desired;
        selectedStudentId =
                desired == null ? null : desired.studentId();

        updatingStudentSelector = true;
        studentSelector.getItems().setAll(students);
        studentSelector.setValue(desired);
        studentSelector.setDisable(students.isEmpty());
        updatingStudentSelector = false;
    }

    private void rebuildContent() {
        Map<String, Course> coursesById = indexCourses();
        Set<String> selectedIds = selectedCourseIds();

        List<Course> available = new ArrayList<>();
        List<Course> unavailable = new ArrayList<>();

        for (Course course : courses) {
            if (isCourseAvailable(course)) {
                available.add(course);
            } else {
                unavailable.add(course);
            }
        }

        content.getChildren().clear();

        content.getChildren().add(buildHeaderSection());
        content.getChildren().add(buildStudentCard(coursesById));

        content.getChildren().add(
                buildSummaryRow(
                        courses.length,
                        available.size(),
                        unavailable.size(),
                        selectedIds.size()
                )
        );

        content.getChildren().add(
                buildSelectedCard(coursesById, selectedIds)
        );

        if (courses.length == 0) {
            content.getChildren().add(buildEmptyCoursesCard());
        } else {
            content.getChildren().add(
                    buildCourseSection(
                            "Available Courses",
                            "All prerequisite requirements are satisfied for the selected student.",
                            available,
                            true,
                            selectedIds,
                            coursesById
                    )
            );

            content.getChildren().add(
                    buildCourseSection(
                            "Unavailable Courses",
                            "One or more prerequisites have not been completed by the selected student.",
                            unavailable,
                            false,
                            selectedIds,
                            coursesById
                    )
            );
        }
    }

    private VBox buildHeaderSection() {
        Label heading = new Label("Courses");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Browse all courses, review prerequisite availability for a student, "
                        + "and select available courses manually."
        );
        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox section = new VBox(6, heading, description);
        section.getStyleClass().add("dashboard-heading-section");

        return section;
    }

    private VBox buildStudentCard(Map<String, Course> coursesById) {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Student");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Availability is evaluated from the selected student's completed courses."
        );
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (students.isEmpty()) {
            Label empty = new Label(
                    "No student data is available. Course availability cannot be evaluated "
                            + "and selection is disabled."
            );
            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            card.getChildren().add(empty);
            return card;
        }

        Label viewingAs = new Label("Viewing as:");
        viewingAs.getStyleClass().add("student-label");

        HBox selectorRow = new HBox(10, viewingAs, studentSelector);
        selectorRow.getStyleClass().add("courses-student-row");
        selectorRow.setAlignment(Pos.CENTER_LEFT);

        Label completed = new Label(completedCoursesText(coursesById));
        completed.getStyleClass().add("student-completed");
        completed.setWrapText(true);

        card.getChildren().addAll(selectorRow, completed);

        return card;
    }

    private FlowPane buildSummaryRow(
            int totalCourses,
            int availableCourses,
            int unavailableCourses,
            int selectedCourses
    ) {
        FlowPane row = new FlowPane();
        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildSummaryCard("Total Courses", String.valueOf(totalCourses)),
                buildSummaryCard("Available", String.valueOf(availableCourses)),
                buildSummaryCard("Unavailable", String.valueOf(unavailableCourses)),
                buildSummaryCard("Selected", String.valueOf(selectedCourses))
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

    private VBox buildSelectedCard(
            Map<String, Course> coursesById,
            Set<String> selectedIds
    ) {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Selected Courses");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Selections are kept in memory for this app session only and are not saved to JSON."
        );
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (currentStudent == null) {
            Label empty = new Label(
                    "Select a student to manage course selections."
            );
            empty.getStyleClass().add("empty-state");
            card.getChildren().add(empty);
            return card;
        }

        if (selectedIds.isEmpty()) {
            Label empty = new Label("No courses selected yet.");
            empty.getStyleClass().add("empty-state");
            card.getChildren().add(empty);
            return card;
        }

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (Course course : courses) {
            if (course.courseId() != null
                    && selectedIds.contains(course.courseId())) {
                list.getChildren().add(buildSelectedRow(course));
            }
        }

        card.getChildren().add(list);

        return card;
    }

    private HBox buildSelectedRow(Course course) {
        Label code = new Label(safeText(course.code(), "Unknown code"));
        code.getStyleClass().add("course-code");

        Label name = new Label(
                safeText(course.name(), "Unnamed course")
        );
        name.getStyleClass().add("course-name");
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);

        Button remove = new Button("Remove");
        remove.getStyleClass().addAll(
                "course-action-button",
                "remove-button"
        );
        remove.setOnAction(
                event -> removeSelection(course.courseId())
        );

        HBox row = new HBox(10, code, name, remove);
        row.getStyleClass().add("selected-course-row");
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private VBox buildCourseSection(
            String titleText,
            String captionText,
            List<Course> sectionCourses,
            boolean available,
            Set<String> selectedIds,
            Map<String, Course> coursesById
    ) {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label(titleText);
        title.getStyleClass().add("section-title");

        Label count = new Label(
                String.valueOf(sectionCourses.size())
        );
        count.getStyleClass().add("section-count");

        HBox titleRow = new HBox(8, title, count);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label caption = new Label(captionText);
        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(titleRow, caption);

        if (sectionCourses.isEmpty()) {
            Label empty = new Label(
                    available
                            ? "No courses are currently available."
                            : "No unavailable courses."
            );
            empty.getStyleClass().add("empty-state");

            card.getChildren().add(empty);
            return card;
        }

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (Course course : sectionCourses) {
            list.getChildren().add(
                    buildCourseRow(
                            course,
                            available,
                            selectedIds,
                            coursesById
                    )
            );
        }

        card.getChildren().add(list);

        return card;
    }

    private VBox buildCourseRow(
            Course course,
            boolean available,
            Set<String> selectedIds,
            Map<String, Course> coursesById
    ) {
        boolean selected = course.courseId() != null
                && selectedIds.contains(course.courseId());

        Label code = new Label(
                safeText(course.code(), "Unknown code")
        );
        code.getStyleClass().add("course-code");

        Label name = new Label(
                safeText(course.name(), "Unnamed course")
        );
        name.getStyleClass().add("course-name");
        name.setWrapText(true);
        HBox.setHgrow(name, Priority.ALWAYS);

        HBox top = new HBox(10, code, name);

        if (selected) {
            Label selectedBadge = new Label("Selected");
            selectedBadge.getStyleClass().addAll(
                    "availability-badge",
                    "selected-badge"
            );
            top.getChildren().add(selectedBadge);
        }

        Label statusBadge = new Label(
                available ? "Available" : "Unavailable"
        );
        statusBadge.getStyleClass().addAll(
                "availability-badge",
                available ? "available" : "unavailable"
        );
        top.getChildren().add(statusBadge);

        Button action = new Button();
        action.getStyleClass().add("course-action-button");

        if (!available) {
            action.setText("Select");
            action.setDisable(true);
            action.getStyleClass().add("unavailable-action-button");
        } else if (selected) {
            action.setText("Remove");
            action.getStyleClass().add("remove-button");
            action.setOnAction(
                    event -> removeSelection(course.courseId())
            );
        } else {
            action.setText("Select");
            action.getStyleClass().add("select-button");
            action.setOnAction(
                    event -> selectCourse(course)
            );
        }

        top.getChildren().add(action);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(3);

        String[] prerequisiteIds = prerequisitesOf(course);

        Label prerequisites = new Label(
                prerequisiteText(prerequisiteIds, coursesById)
        );
        prerequisites.getStyleClass().add("course-prerequisites");
        prerequisites.setWrapText(true);

        details.getChildren().add(prerequisites);

        if (course.courseId() != null
                && !course.courseId().equals(course.code())) {
            Label courseId = new Label(
                    "Course ID: " + course.courseId()
            );
            courseId.getStyleClass().add("course-id");
            courseId.setWrapText(true);

            details.getChildren().add(courseId);
        }

        if (!available) {
            Label reason = new Label(
                    unavailableReason(course, coursesById)
            );
            reason.getStyleClass().add("course-unavailable-reason");
            reason.setWrapText(true);

            details.getChildren().add(reason);
        }

        VBox row = new VBox(6, top, details);
        row.getStyleClass().addAll(
                "course-row",
                "course-card-row"
        );

        if (selected) {
            row.getStyleClass().add("course-row-selected");
        }

        return row;
    }

    private VBox buildEmptyCoursesCard() {
        VBox card = new VBox();
        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Course Catalog");
        title.getStyleClass().add("section-title");

        Label empty = new Label("No course data is available.");
        empty.getStyleClass().add("empty-state");

        card.getChildren().addAll(title, empty);

        return card;
    }

    private String prerequisiteText(
            String[] prerequisiteIds,
            Map<String, Course> coursesById
    ) {
        if (prerequisiteIds.length == 0) {
            return "No prerequisites";
        }

        return "Prerequisites: "
                + joinCourseCodes(prerequisiteIds, coursesById);
    }

    private String unavailableReason(
            Course course,
            Map<String, Course> coursesById
    ) {
        if (currentStudent == null) {
            return "Unavailable: no student data is available to evaluate prerequisites.";
        }

        String[] missing = missingPrerequisiteIds(
                course,
                currentStudent
        );

        if (missing.length == 0) {
            return "Unavailable: prerequisite requirements are not satisfied.";
        }

        return "Missing prerequisites: "
                + joinCourseCodes(missing, coursesById);
    }

    private String completedCoursesText(
            Map<String, Course> coursesById
    ) {
        if (currentStudent == null) {
            return "";
        }

        String[] completed = currentStudent.completedCourseIds();

        if (completed == null || completed.length == 0) {
            return "Completed courses: None on record";
        }

        return "Completed courses: "
                + joinCourseCodes(completed, coursesById);
    }

    private boolean isCourseAvailable(Course course) {
        if (currentStudent == null) {
            return false;
        }

        return missingPrerequisiteIds(
                course,
                currentStudent
        ).length == 0;
    }

    private String[] missingPrerequisiteIds(
            Course course,
            Student student
    ) {
        String[] prerequisiteIds = prerequisitesOf(course);

        if (prerequisiteIds.length == 0) {
            return new String[0];
        }

        Set<String> completed = completedCourseIdSet(student);
        List<String> missing = new ArrayList<>();

        for (String prerequisiteId : prerequisiteIds) {
            if (prerequisiteId == null
                    || !completed.contains(prerequisiteId)) {
                missing.add(
                        prerequisiteId == null
                                ? "Unknown prerequisite"
                                : prerequisiteId
                );
            }
        }

        return missing.toArray(new String[0]);
    }

    private Set<String> completedCourseIdSet(Student student) {
        Set<String> completed = new LinkedHashSet<>();

        if (student == null) {
            return completed;
        }

        String[] ids = student.completedCourseIds();

        if (ids != null) {
            for (String id : ids) {
                if (id != null) {
                    completed.add(id);
                }
            }
        }

        return completed;
    }

    private String[] prerequisitesOf(Course course) {
        if (course == null) {
            return new String[0];
        }

        String[] ids = course.prerequisiteCourseIds();

        return ids == null ? new String[0] : ids;
    }

    private Set<String> selectedCourseIds() {
        Set<String> valid = new LinkedHashSet<>();

        if (currentStudent == null) {
            return valid;
        }

        Set<String> stored = SESSION_SELECTIONS.get(
                currentStudent.studentId()
        );

        if (stored == null) {
            return valid;
        }

        for (Course course : courses) {
            if (course.courseId() != null
                    && stored.contains(course.courseId())) {
                valid.add(course.courseId());
            }
        }

        return valid;
    }

    private void selectCourse(Course course) {
        if (currentStudent == null
                || course == null
                || course.courseId() == null) {
            return;
        }

        if (!isCourseAvailable(course)) {
            return;
        }

        Set<String> selected = SESSION_SELECTIONS.computeIfAbsent(
                currentStudent.studentId(),
                id -> new LinkedHashSet<>()
        );

        selected.add(course.courseId());

        rebuildPreservingScroll();
    }

    private void removeSelection(String courseId) {
        if (currentStudent == null || courseId == null) {
            return;
        }

        Set<String> selected = SESSION_SELECTIONS.get(
                currentStudent.studentId()
        );

        if (selected == null) {
            return;
        }

        selected.remove(courseId);

        if (selected.isEmpty()) {
            SESSION_SELECTIONS.remove(currentStudent.studentId());
        }

        rebuildPreservingScroll();
    }

    private void rebuildPreservingScroll() {
        double previousScroll = scrollPane.getVvalue();

        rebuildContent();

        if (previousScroll > 0) {
            Platform.runLater(
                    () -> scrollPane.setVvalue(previousScroll)
            );
        }
    }

    private Map<String, Course> indexCourses() {
        Map<String, Course> result = new HashMap<>();

        for (Course course : courses) {
            if (course.courseId() != null) {
                result.put(course.courseId(), course);
            }
        }

        return result;
    }

    private String joinCourseCodes(
            String[] courseIds,
            Map<String, Course> coursesById
    ) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < courseIds.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }

            builder.append(
                    resolveCourseCode(courseIds[i], coursesById)
            );
        }

        return builder.toString();
    }

    private String resolveCourseCode(
            String courseId,
            Map<String, Course> coursesById
    ) {
        if (courseId == null) {
            return "Unknown";
        }

        Course course = coursesById.get(courseId);

        if (course != null
                && course.code() != null
                && !course.code().isEmpty()) {
            return course.code();
        }

        return courseId;
    }

    private String safeText(String text, String fallback) {
        return text == null || text.isEmpty()
                ? fallback
                : text;
    }
}
