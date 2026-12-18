
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.Student;
import eg.edu.benha.ele331.services.StudyPlannerService;
import javafx.geometry.Pos;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StudyPlannerView extends VBox {

    private final StudyPlannerService service;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);
    private final ComboBox<Student> studentSelector = new ComboBox<>();

    private boolean updatingStudentSelector;
    private String selectedStudentId;

    private final List<Course> courses = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final List<Exam> exams = new ArrayList<>();

    private final Map<String, Course> coursesById = new HashMap<>();

    private Student currentStudent;

    public StudyPlannerView() {
        this(null);
    }

    public StudyPlannerView(StudyPlannerService service) {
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

                return safeText(student.name(), "Unnamed student")
                        + " (" + safeText(student.studentId(), "Unknown ID") + ")";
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

            selectedStudentId = selected == null
                    ? null
                    : selected.studentId();

            refresh();
        });
    }

    public void refresh() {
        loadData();
        updateSelectedStudent();
        rebuildContent();
    }

    private void loadData() {
        courses.clear();

        Course[] loadedCourses = DataLoader.courses();

        if (loadedCourses != null) {
            for (Course course : loadedCourses) {
                if (course != null) {
                    courses.add(course);
                }
            }
        }

        coursesById.clear();

        for (Course course : courses) {
            if (course.courseId() != null) {
                coursesById.put(course.courseId(), course);
            }
        }

        students.clear();

        Student[] loadedStudents = DataLoader.students();

        if (loadedStudents != null) {
            for (Student student : loadedStudents) {
                if (student != null) {
                    students.add(student);
                }
            }
        }

        enrollments.clear();

        Enrollment[] loadedEnrollments = DataLoader.enrollments();

        if (loadedEnrollments != null) {
            for (Enrollment enrollment : loadedEnrollments) {
                if (enrollment != null) {
                    enrollments.add(enrollment);
                }
            }
        }

        exams.clear();

        Exam[] loadedExams = DataLoader.exams();

        if (loadedExams != null) {
            for (Exam exam : loadedExams) {
                if (exam != null) {
                    exams.add(exam);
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

        selectedStudentId = desired == null
                ? null
                : desired.studentId();

        updatingStudentSelector = true;

        studentSelector.getItems().setAll(students);
        studentSelector.setValue(desired);
        studentSelector.setDisable(students.isEmpty());

        updatingStudentSelector = false;
    }

    private void rebuildContent() {
        int completedCount = completedCourseIds().size();
        int enrolledCount = enrolledCourseIds().size();
        int coursesWithExams = courseIdsWithExams().size();

        content.getChildren().clear();

        content.getChildren().addAll(
                buildHeaderSection(),
                buildSupportCard(),
                buildSummaryRow(
                        completedCount,
                        enrolledCount,
                        coursesWithExams
                ),
                buildStudentCard(),
                buildPlanningRow(),
                buildStudySessionsCard()
        );
    }

    // --------------------------------------------------
    // Header
    // --------------------------------------------------

    private VBox buildHeaderSection() {
        Label heading = new Label("Study Planner");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Review the course and exam information currently available "
                        + "for planning. This screen shows data-backed context only; "
                        + "it does not generate optimized plans or save study sessions."
        );

        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox section = new VBox(6, heading, description);
        section.getStyleClass().add("dashboard-heading-section");

        return section;
    }

    // --------------------------------------------------
    // Current Support
    // --------------------------------------------------

    private VBox buildSupportCard() {
        VBox card = new VBox();
        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-scheduling-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Current Support");
        title.getStyleClass().add("section-title");

        Label badge = new Label("Limited Support");
        badge.getStyleClass().add("scheduling-badge");

        HBox titleRow = new HBox(8, title, badge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label summary = new Label(
                "The loaded data can show completed courses, recorded enrollments, "
                        + "direct prerequisite context, and exam records with durations."
        );

        summary.getStyleClass().add("scheduling-text");
        summary.setWrapText(true);

        Label missing = new Label(
                "Study sessions, task completion, priorities, deadlines, exam dates, "
                        + "date-based preparation planning, and persistence are not "
                        + "available in the current project."
        );

        missing.getStyleClass().add("scheduling-meta");
        missing.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                summary,
                missing
        );

        return card;
    }

    // --------------------------------------------------
    // Summary
    // --------------------------------------------------

    private FlowPane buildSummaryRow(
            int completedCount,
            int enrolledCount,
            int coursesWithExams
    ) {
        FlowPane row = new FlowPane();

        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildSummaryCard(
                        "Total Courses",
                        String.valueOf(courses.size())
                ),
                buildSummaryCard(
                        "Completed by Student",
                        String.valueOf(completedCount)
                ),
                buildSummaryCard(
                        "Enrolled Courses",
                        String.valueOf(enrolledCount)
                ),
                buildSummaryCard(
                        "Courses with Exams",
                        String.valueOf(coursesWithExams)
                ),
                buildSummaryCard(
                        "Study Sessions",
                        "Not available"
                )
        );

        return row;
    }

    private VBox buildSummaryCard(
            String labelText,
            String valueText
    ) {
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

    // --------------------------------------------------
    // Student Context
    // --------------------------------------------------

    private VBox buildStudentCard() {
        VBox card = new VBox();

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Student Context");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Planning context is shown for the selected student "
                        + "using recorded data only."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (students.isEmpty()) {
            Label empty = new Label(
                    "No student data is loaded. Completed-course and "
                            + "enrollment context cannot be shown."
            );

            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            card.getChildren().add(empty);

            return card;
        }

        Label viewingAs = new Label("Viewing as:");
        viewingAs.getStyleClass().add("student-label");

        HBox selectorRow = new HBox(
                10,
                viewingAs,
                studentSelector
        );

        selectorRow.getStyleClass().add("courses-student-row");
        selectorRow.setAlignment(Pos.CENTER_LEFT);

        Label completed = new Label(completedCoursesText());

        completed.getStyleClass().add("student-completed");
        completed.setWrapText(true);

        card.getChildren().addAll(
                selectorRow,
                completed,
                buildEnrollmentsSection()
        );

        return card;
    }

    private VBox buildEnrollmentsSection() {
        VBox section = new VBox(5);

        section.getStyleClass().add("course-list");

        Label enrollmentsLabel = new Label("Recorded enrollments:");
        enrollmentsLabel.getStyleClass().add("detail-label");

        List<Enrollment> studentEnrollments = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            if (currentStudent != null
                    && currentStudent.studentId() != null
                    && currentStudent.studentId().equals(enrollment.studentId())) {
                studentEnrollments.add(enrollment);
            }
        }

        if (studentEnrollments.isEmpty()) {
            Label empty = new Label(
                    "No enrollment records for this student."
            );

            empty.getStyleClass().add("empty-state");

            section.getChildren().addAll(
                    enrollmentsLabel,
                    empty
            );

            return section;
        }

        section.getChildren().add(enrollmentsLabel);

        for (Enrollment enrollment : studentEnrollments) {
            Course course = coursesById.get(enrollment.courseId());

            Label code = new Label(
                    courseCodeText(enrollment.courseId(), course)
            );

            code.getStyleClass().add("course-code");

            Label name = new Label(
                    courseNameText(enrollment.courseId(), course)
            );

            name.getStyleClass().add("course-name");
            name.setWrapText(true);

            HBox.setHgrow(name, Priority.ALWAYS);

            Label semester = new Label(
                    "Semester: "
                            + safeText(enrollment.semester(), "Not specified")
            );

            semester.getStyleClass().add("course-prerequisites");

            HBox top = new HBox(8, code, name);
            top.setAlignment(Pos.CENTER_LEFT);

            VBox row = new VBox(3, top, semester);
            row.getStyleClass().add("course-row");

            section.getChildren().add(row);
        }

        return section;
    }

    // --------------------------------------------------
    // Planning Context
    // --------------------------------------------------

    private HBox buildPlanningRow() {
        VBox courseCard = buildCourseContextCard();
        VBox examCard = buildExamPreparationCard();

        courseCard.setMaxWidth(Double.MAX_VALUE);
        courseCard.setMinWidth(0);

        HBox.setHgrow(courseCard, Priority.ALWAYS);

        examCard.setPrefWidth(340);
        examCard.setMinWidth(280);

        HBox row = new HBox(
                20,
                courseCard,
                examCard
        );

        row.getStyleClass().add("exams-layout-row");

        return row;
    }

    // --------------------------------------------------
    // Course Context
    // --------------------------------------------------

    private VBox buildCourseContextCard() {
        VBox card = new VBox();

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Course Study Context");
        title.getStyleClass().add("section-title");

        Label count = new Label(String.valueOf(courses.size()));
        count.getStyleClass().add("section-count");

        HBox titleRow = new HBox(8, title, count);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label caption = new Label(
                "Informational status from recorded completed courses and "
                        + "direct prerequisites. It is not a generated study "
                        + "order or a measure of student performance."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                caption
        );

        if (courses.isEmpty()) {
            Label empty = new Label("No course data is available.");

            empty.getStyleClass().add("empty-state");

            card.getChildren().add(empty);

            return card;
        }

        VBox list = new VBox();

        list.getStyleClass().add("course-list");

        for (Course course : courses) {
            list.getChildren().add(
                    buildCourseContextRow(course)
            );
        }

        card.getChildren().add(list);

        return card;
    }

    private VBox buildCourseContextRow(Course course) {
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

        String[] prerequisiteIds = prerequisitesOf(course);

        boolean canEvaluate = currentStudent != null;

        boolean ready = canEvaluate
                && missingPrerequisiteIds(course, currentStudent).length == 0;

        Label status;

        if (!canEvaluate) {
            status = new Label("Status not evaluated");

            status.getStyleClass().addAll(
                    "availability-badge",
                    "unavailable"
            );
        } else {
            status = new Label(
                    ready
                            ? "Prerequisites recorded"
                            : "Prerequisites missing"
            );

            status.getStyleClass().addAll(
                    "availability-badge",
                    ready ? "available" : "unavailable"
            );
        }

        HBox top = new HBox(
                8,
                code,
                name,
                status
        );

        top.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(3);

        if (prerequisiteIds.length == 0) {
            Label noPrerequisites = new Label("No prerequisites");

            noPrerequisites.getStyleClass().add("course-prerequisites");

            details.getChildren().add(noPrerequisites);
        } else {
            Label prerequisites = new Label(
                    "Prerequisites: "
                            + joinCourseCodes(prerequisiteIds)
            );

            prerequisites.getStyleClass().add("course-prerequisites");
            prerequisites.setWrapText(true);

            details.getChildren().add(prerequisites);
        }

        if (!canEvaluate) {
            Label noStudent = new Label(
                    "No student data is loaded to evaluate prerequisites."
            );

            noStudent.getStyleClass().add("course-unavailable-reason");
            noStudent.setWrapText(true);

            details.getChildren().add(noStudent);
        } else if (!ready) {
            String[] missing = missingPrerequisiteIds(
                    course,
                    currentStudent
            );

            Label missingLabel = new Label(
                    "Missing recorded courses: "
                            + joinCourseCodes(missing)
            );

            missingLabel.getStyleClass().add("course-unavailable-reason");
            missingLabel.setWrapText(true);

            details.getChildren().add(missingLabel);
        }

        if (course.courseId() != null
                && !course.courseId().equals(course.code())) {
            Label courseId = new Label(
                    "Course ID: " + course.courseId()
            );

            courseId.getStyleClass().add("course-id");

            details.getChildren().add(courseId);
        }

        VBox row = new VBox(
                5,
                top,
                details
        );

        row.getStyleClass().add("course-row");

        return row;
    }

    // --------------------------------------------------
    // Exam Preparation
    // --------------------------------------------------

    private VBox buildExamPreparationCard() {
        VBox card = new VBox();

        card.getStyleClass().add("dashboard-card");
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Exam Preparation");
        title.getStyleClass().add("section-title");

        Label count = new Label(String.valueOf(exams.size()));
        count.getStyleClass().add("section-count");

        HBox titleRow = new HBox(8, title, count);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label caption = new Label(
                "Exam records can be reviewed by course and duration."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                caption
        );

        Label dateNote = new Label(
                "Exam dates are required for date-based preparation planning. "
                        + "No countdowns, deadlines, or upcoming-exam schedules are shown."
        );

        dateNote.getStyleClass().add("exam-schedule-unavailable");
        dateNote.setWrapText(true);

        card.getChildren().add(dateNote);

        if (exams.isEmpty()) {
            Label empty = new Label("No exam data is available.");

            empty.getStyleClass().add("empty-state");

            card.getChildren().add(empty);

            return card;
        }

        VBox list = new VBox();

        list.getStyleClass().add("course-list");

        for (Exam exam : exams) {
            list.getChildren().add(
                    buildExamContextRow(exam)
            );
        }

        card.getChildren().add(list);

        return card;
    }

    private VBox buildExamContextRow(Exam exam) {
        Course course = coursesById.get(exam.courseId());

        Label examId = new Label(
                safeText(exam.examId(), "Unknown exam ID")
        );

        examId.getStyleClass().add("exam-id");

        Label duration = new Label(
                exam.durationMinutes() > 0
                        ? exam.durationMinutes() + " min"
                        : "Not specified"
        );

        duration.getStyleClass().add("exam-duration-badge");

        HBox top = new HBox(
                8,
                examId,
                duration
        );

        top.setAlignment(Pos.CENTER_LEFT);

        Label code = new Label(
                courseCodeText(exam.courseId(), course)
        );

        code.getStyleClass().add("course-code");

        Label name = new Label(
                courseNameText(exam.courseId(), course)
        );

        name.getStyleClass().add("course-name");
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        HBox courseRow = new HBox(
                8,
                code,
                name
        );

        courseRow.setAlignment(Pos.CENTER_LEFT);

        VBox row = new VBox(
                5,
                top,
                courseRow
        );

        row.getStyleClass().add("course-row");

        if (course == null) {
            Label warning = new Label(
                    "Course reference \""
                            + safeText(exam.courseId(), "unknown")
                            + "\" could not be resolved from loaded courses."
            );

            warning.getStyleClass().add("exam-unresolved-warning");
            warning.setWrapText(true);

            row.getChildren().add(warning);
        }

        Label scheduling = new Label(
                "Scheduling: Not available"
        );

        scheduling.getStyleClass().add("exam-schedule-unavailable");

        row.getChildren().add(scheduling);

        return row;
    }

    // --------------------------------------------------
    // Study Sessions
    // --------------------------------------------------

    private VBox buildStudySessionsCard() {
        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-scheduling-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Study Sessions");
        title.getStyleClass().add("section-title");

        Label badge = new Label("Not Implemented");
        badge.getStyleClass().add("scheduling-badge");

        HBox titleRow = new HBox(
                8,
                title,
                badge
        );

        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label summary = new Label(
                "There is no study-session model, study data file, "
                        + "completion flag, priority field, deadline, "
                        + "or persistence API in the current project."
        );

        summary.getStyleClass().add("scheduling-text");
        summary.setWrapText(true);

        Label noFakeData = new Label(
                "No sessions are created or saved here, "
                        + "and no completion status is inferred."
        );

        noFakeData.getStyleClass().add("scheduling-meta");
        noFakeData.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                summary,
                noFakeData
        );

        return card;
    }

    // --------------------------------------------------
    // Data Helpers
    // --------------------------------------------------

    private Set<String> completedCourseIds() {
        Set<String> result = new LinkedHashSet<>();

        if (currentStudent == null) {
            return result;
        }

        String[] ids = currentStudent.completedCourseIds();

        if (ids != null) {
            for (String id : ids) {
                if (id != null && coursesById.containsKey(id)) {
                    result.add(id);
                }
            }
        }

        return result;
    }

    private Set<String> enrolledCourseIds() {
        Set<String> result = new LinkedHashSet<>();

        if (currentStudent == null
                || currentStudent.studentId() == null) {
            return result;
        }

        for (Enrollment enrollment : enrollments) {
            if (currentStudent.studentId().equals(enrollment.studentId())
                    && enrollment.courseId() != null
                    && coursesById.containsKey(enrollment.courseId())) {
                result.add(enrollment.courseId());
            }
        }

        return result;
    }

    private Set<String> courseIdsWithExams() {
        Set<String> result = new LinkedHashSet<>();

        for (Exam exam : exams) {
            if (exam.courseId() != null
                    && coursesById.containsKey(exam.courseId())) {
                result.add(exam.courseId());
            }
        }

        return result;
    }

    private String completedCoursesText() {
        if (currentStudent == null) {
            return "Completed courses: No student selected";
        }

        String[] ids = currentStudent.completedCourseIds();

        if (ids == null || ids.length == 0) {
            return "Completed courses: None on record";
        }

        return "Completed courses: " + joinCourseCodes(ids);
    }

    private String[] prerequisitesOf(Course course) {
        if (course == null) {
            return new String[0];
        }

        String[] ids = course.prerequisiteCourseIds();

        return ids == null
                ? new String[0]
                : ids;
    }

    private String[] missingPrerequisiteIds(
            Course course,
            Student student
    ) {
        String[] prerequisites = prerequisitesOf(course);

        Set<String> completed = new LinkedHashSet<>();

        if (student != null
                && student.completedCourseIds() != null) {
            for (String id : student.completedCourseIds()) {
                if (id != null) {
                    completed.add(id);
                }
            }
        }

        List<String> missing = new ArrayList<>();

        for (String prerequisite : prerequisites) {
            if (prerequisite == null
                    || !completed.contains(prerequisite)) {
                missing.add(
                        prerequisite == null
                                ? "Unknown"
                                : prerequisite
                );
            }
        }

        return missing.toArray(new String[0]);
    }

    private String joinCourseCodes(String[] courseIds) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < courseIds.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }

            builder.append(
                    resolveCourseCode(courseIds[i])
            );
        }

        return builder.toString();
    }

    private String resolveCourseCode(String courseId) {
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

    private String courseCodeText(
            String courseId,
            Course course
    ) {
        if (course != null) {
            return safeText(
                    course.code(),
                    safeText(courseId, "Unknown course")
            );
        }

        return safeText(courseId, "Unknown course");
    }

    private String courseNameText(
            String courseId,
            Course course
    ) {
        if (course != null) {
            return safeText(
                    course.name(),
                    "Unnamed course"
            );
        }

        if (courseId == null) {
            return "Missing course reference";
        }

        return "Course not found in loaded courses";
    }

    private String safeText(
            String text,
            String fallback
    ) {
        return text == null || text.isEmpty()
                ? fallback
                : text;
    }
}
