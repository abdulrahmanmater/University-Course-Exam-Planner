
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.Student;
import eg.edu.benha.ele331.services.PerformanceAnalysisService;
import javafx.application.Platform;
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
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JavaFX screen: summarizes the academic activity records that are actually
 * available for a selected student. Assessment results and grades are not part
 * of the loaded data, so the screen explicitly reports that limitation instead
 * of calculating unsupported performance metrics.
 */
public class PerformanceAnalysisView extends VBox {

    /**
     * Retained for compatibility with the original screen stub. The service
     * benchmarks algorithm and structure runtimes; it does not contain student
     * assessment records, so it is not used for the academic summary below.
     */
    private final PerformanceAnalysisService service;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);
    private final ComboBox<Student> studentSelector = new ComboBox<>();

    private boolean updatingStudentSelector;
    private String selectedStudentId;

    private final List<Course> courses = new ArrayList<>();
    private final Map<String, Course> coursesById = new LinkedHashMap<>();
    private final List<Student> students = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final List<Exam> exams = new ArrayList<>();
    private Student currentStudent;

    public PerformanceAnalysisView() {
        this(null);
    }

    public PerformanceAnalysisView(PerformanceAnalysisService service) {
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
            selectedStudentId = selected == null ? null : selected.studentId();

            refreshPreservingScroll();
        });
    }

    public void refresh() {
        loadData();
        updateSelectedStudent();
        rebuildContent();
    }

    private void refreshPreservingScroll() {
        double previousScroll = scrollPane.getVvalue();

        refresh();

        if (previousScroll > 0) {
            Platform.runLater(() -> scrollPane.setVvalue(previousScroll));
        }
    }

    private void loadData() {
        courses.clear();
        coursesById.clear();

        Course[] loadedCourses = DataLoader.courses();

        if (loadedCourses != null) {
            for (Course course : loadedCourses) {
                if (course == null) {
                    continue;
                }

                courses.add(course);

                String courseId = course.courseId();

                if (courseId != null
                        && !courseId.isEmpty()
                        && !coursesById.containsKey(courseId)) {
                    coursesById.put(courseId, course);
                }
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
        selectedStudentId = desired == null ? null : desired.studentId();

        updatingStudentSelector = true;

        studentSelector.getItems().setAll(students);
        studentSelector.setValue(desired);
        studentSelector.setDisable(students.isEmpty());

        updatingStudentSelector = false;
    }

    private void rebuildContent() {
        StudentRecordData studentData = collectStudentRecordData();
        List<RecordNote> notes = collectRecordNotes(studentData);

        content.getChildren().clear();

        content.getChildren().add(buildHeaderSection());
        content.getChildren().add(buildStudentCard(studentData));
        content.getChildren().add(buildPerformanceAvailabilityCard());
        content.getChildren().add(buildSummaryRow(studentData));
        content.getChildren().add(buildAcademicActivityCard(studentData));
        content.getChildren().add(buildExamRecordsCard());

        VBox notesCard = buildRecordNotesCard(notes);

        if (notesCard != null) {
            content.getChildren().add(notesCard);
        }
    }

    private VBox buildHeaderSection() {
        Label heading = new Label("Performance Analysis");
        heading.getStyleClass().add("dashboard-heading");

        Label description = new Label(
                "Review available academic records for a student. Assessment results "
                        + "and grades are not present in the current dataset, so no "
                        + "academic performance scores are calculated."
        );

        description.getStyleClass().add("dashboard-description");
        description.setWrapText(true);

        VBox section = new VBox(6, heading, description);

        section.getStyleClass().addAll(
                "dashboard-heading-section",
                "performance-heading-section"
        );

        return section;
    }

    private VBox buildStudentCard(StudentRecordData data) {
        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-student-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Student Context");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Academic activity records are shown for the selected student. "
                        + "Enrollment and completion records are not treated as performance."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (students.isEmpty()) {
            Label empty = new Label(
                    "No student data is loaded. Student academic activity records "
                            + "cannot be shown."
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

        Label context = new Label(studentContextText(data));
        context.getStyleClass().add("student-completed");
        context.setWrapText(true);

        card.getChildren().addAll(selectorRow, context);

        return card;
    }

    private String studentContextText(StudentRecordData data) {
        if (currentStudent == null) {
            return "No student is selected.";
        }

        String name = safeText(currentStudent.name(), "Unnamed student");
        String id = safeText(currentStudent.studentId(), "Unknown ID");

        return "Showing records for " + name + " (" + id + "): "
                + data.resolvedCompletedCount() + " resolved completed-course "
                + (data.resolvedCompletedCount() == 1 ? "record" : "records")
                + " and " + data.resolvedEnrollmentCount() + " recorded "
                + (data.resolvedEnrollmentCount() == 1 ? "enrollment" : "enrollments")
                + ".";
    }

    private VBox buildPerformanceAvailabilityCard() {
        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-scheduling-card",
                "performance-notice-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Academic Performance Data");
        title.getStyleClass().add("section-title");

        Label badge = new Label("Not Available");
        badge.getStyleClass().add("scheduling-badge");

        HBox titleRow = new HBox(8, title, badge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label summary = new Label(
                "Assessment results and grades are not available in the current "
                        + "project dataset. No grades, marks, GPA, percentages, "
                        + "rankings, pass rates, or performance scores are stored in "
                        + "the loaded models or JSON files."
        );

        summary.getStyleClass().addAll(
                "scheduling-text",
                "performance-notice-summary"
        );

        summary.setWrapText(true);

        Label activityNote = new Label(
                "The records below describe academic activity: courses marked as "
                        + "completed and recorded enrollments. They are not evidence "
                        + "of academic performance."
        );

        activityNote.getStyleClass().addAll(
                "scheduling-meta",
                "performance-notice-detail"
        );

        activityNote.setWrapText(true);

        Label serviceNote = new Label(
                "The existing performance-analysis service measures algorithm runtimes "
                        + "for sorting and data structures; it does not read student grades "
                        + "or assessment results."
        );

        serviceNote.getStyleClass().addAll(
                "scheduling-meta",
                "performance-notice-detail"
        );

        serviceNote.setWrapText(true);

        Label requiredData = new Label(
                "Genuine performance analysis would require per-student assessment "
                        + "records (such as course, assessment or exam, score or grade, "
                        + "maximum marks, and term) together with a defined grading "
                        + "scale or calculation rule. No charts or performance scores "
                        + "are generated without those records."
        );

        requiredData.getStyleClass().addAll(
                "scheduling-meta",
                "performance-notice-detail"
        );

        requiredData.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                summary,
                activityNote,
                serviceNote,
                requiredData
        );

        return card;
    }

    private FlowPane buildSummaryRow(StudentRecordData data) {
        FlowPane row = new FlowPane();

        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildSummaryCard("Total Courses", String.valueOf(courses.size())),
                buildSummaryCard("Completed Courses", completedSummaryValue(data)),
                buildSummaryCard("Recorded Enrollments", enrollmentSummaryValue(data)),
                buildSummaryCard("Exam Records", String.valueOf(exams.size()))
        );

        return row;
    }

    private String completedSummaryValue(StudentRecordData data) {
        if (currentStudent == null || coursesById.isEmpty()) {
            return "N/A";
        }

        return String.valueOf(data.resolvedCompletedCount());
    }

    private String enrollmentSummaryValue(StudentRecordData data) {
        if (currentStudent == null) {
            return "N/A";
        }

        if (coursesById.isEmpty() && !data.enrollments.isEmpty()) {
            return "N/A";
        }

        return String.valueOf(data.resolvedEnrollmentCount());
    }

    private VBox buildSummaryCard(String labelText, String valueText) {
        Label value = new Label(valueText);
        value.getStyleClass().add("summary-value");
        value.setWrapText(true);

        Label label = new Label(labelText);
        label.getStyleClass().add("summary-label");
        label.setWrapText(true);

        VBox card = new VBox(6, value, label);

        card.getStyleClass().addAll(
                "summary-card",
                "performance-summary-card"
        );

        card.setAlignment(Pos.CENTER_LEFT);

        return card;
    }

    private VBox buildAcademicActivityCard(StudentRecordData data) {
        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-activity-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Academic Activity Records");
        title.getStyleClass().add("section-title");

        Label badge = new Label("Not Performance Data");

        badge.getStyleClass().addAll(
                "availability-badge",
                "selected-badge"
        );

        HBox titleRow = new HBox(8, title, badge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label caption = new Label(
                "Factual records from the selected student's profile and enrollment "
                        + "entries. These records do not contain grades or assessment outcomes."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(titleRow, caption);

        if (currentStudent == null) {
            Label empty = new Label(
                    "No student is selected, so academic activity records cannot be shown."
            );

            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            card.getChildren().add(empty);
            return card;
        }

        card.getChildren().add(buildCompletedSection(data));
        card.getChildren().add(buildEnrollmentSection(data));

        return card;
    }

    private VBox buildCompletedSection(StudentRecordData data) {
        Label heading = new Label("Completed Courses");
        heading.getStyleClass().add("section-title");

        Label count = new Label(String.valueOf(data.completed.size()));
        count.getStyleClass().add("section-count");

        HBox headingRow = new HBox(8, heading, count);
        headingRow.setAlignment(Pos.CENTER_LEFT);

        Label note = new Label(
                "Courses recorded as completed for this student, resolved against "
                        + "the loaded course catalog."
        );

        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        VBox section = new VBox(6, headingRow, note);
        section.getStyleClass().add("performance-record-section");

        if (data.completed.isEmpty()) {
            Label empty = new Label(
                    "No completed courses are on record for this student."
            );

            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            section.getChildren().add(empty);
            return section;
        }

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (CompletionRecord record : data.completed) {
            list.getChildren().add(buildCompletionRow(record));
        }

        section.getChildren().add(list);

        return section;
    }

    private VBox buildCompletionRow(CompletionRecord record) {
        String codeText;
        String nameText;

        Label badge = new Label();
        badge.getStyleClass().add("availability-badge");

        if (record.course == null) {
            codeText = safeText(record.courseId, "Unknown course");
            nameText = "Course not found in loaded courses";

            badge.setText("Unresolved");
            badge.getStyleClass().add("unavailable");
        } else {
            codeText = safeText(
                    record.course.code(),
                    safeText(record.courseId, "Unknown code")
            );

            nameText = safeText(record.course.name(), "Unnamed course");

            badge.setText("Completed record");
            badge.getStyleClass().add("selected-badge");
        }

        Label code = new Label(codeText);
        code.getStyleClass().add("course-code");

        Label name = new Label(nameText);
        name.getStyleClass().add("course-name");
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        HBox top = new HBox(8, code, name, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox row = new VBox(3, top);

        if (record.course == null) {
            Label warning = new Label(
                    "Completed-course reference \""
                            + safeText(record.courseId, "null")
                            + "\" could not be resolved from the loaded course catalog."
            );

            warning.getStyleClass().add("exam-unresolved-warning");
            warning.setWrapText(true);

            row.getChildren().add(warning);
        } else if (record.courseId != null
                && record.course.code() != null
                && !record.courseId.equals(record.course.code())) {

            Label courseId = new Label("Course ID: " + record.courseId);
            courseId.getStyleClass().add("course-id");

            row.getChildren().add(courseId);
        }

        row.getStyleClass().addAll(
                "course-row",
                "performance-record-row"
        );

        return row;
    }

    private VBox buildEnrollmentSection(StudentRecordData data) {
        Label heading = new Label("Recorded Enrollments");
        heading.getStyleClass().add("section-title");

        Label count = new Label(String.valueOf(data.enrollments.size()));
        count.getStyleClass().add("section-count");

        HBox headingRow = new HBox(8, heading, count);
        headingRow.setAlignment(Pos.CENTER_LEFT);

        Label note = new Label(
                "Enrollment entries are grouped by their recorded semester. The dataset "
                        + "does not include a flag identifying whether an enrollment is "
                        + "currently active."
        );

        note.getStyleClass().add("course-prerequisites");
        note.setWrapText(true);

        VBox section = new VBox(6, headingRow, note);
        section.getStyleClass().add("performance-record-section");

        if (data.enrollments.isEmpty()) {
            Label empty = new Label(
                    "No enrollment records are on file for this student."
            );

            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            section.getChildren().add(empty);
            return section;
        }

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (EnrollmentRecord record : data.enrollments) {
            list.getChildren().add(buildEnrollmentRow(record));
        }

        section.getChildren().add(list);

        return section;
    }

    private VBox buildEnrollmentRow(EnrollmentRecord record) {
        String codeText;
        String nameText;

        Label badge = new Label();
        badge.getStyleClass().add("availability-badge");

        if (record.course == null) {
            codeText = safeText(record.courseId, "Unknown course");
            nameText = "Course not found in loaded courses";

            badge.setText("Unresolved");
            badge.getStyleClass().add("unavailable");
        } else {
            codeText = safeText(
                    record.course.code(),
                    safeText(record.courseId, "Unknown code")
            );

            nameText = safeText(record.course.name(), "Unnamed course");

            badge.setText("Enrollment record");
            badge.getStyleClass().add("selected-badge");
        }

        Label code = new Label(codeText);
        code.getStyleClass().add("course-code");

        Label name = new Label(nameText);
        name.getStyleClass().add("course-name");
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        HBox top = new HBox(8, code, name, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        Label semester = new Label("Semester: " + record.semester);
        semester.getStyleClass().add("course-prerequisites");
        semester.setWrapText(true);

        VBox row = new VBox(3, top, semester);

        if (record.course == null) {
            Label warning = new Label(
                    "Enrollment course reference \""
                            + safeText(record.courseId, "null")
                            + "\" could not be resolved from the loaded course catalog."
            );

            warning.getStyleClass().add("exam-unresolved-warning");
            warning.setWrapText(true);

            row.getChildren().add(warning);
        } else if (record.courseId != null
                && record.course.code() != null
                && !record.courseId.equals(record.course.code())) {

            Label courseId = new Label("Course ID: " + record.courseId);
            courseId.getStyleClass().add("course-id");

            row.getChildren().add(courseId);
        }

        row.getStyleClass().addAll(
                "course-row",
                "performance-record-row"
        );

        return row;
    }

    private VBox buildExamRecordsCard() {
        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-exam-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Exam Records");
        title.getStyleClass().add("section-title");

        Label count = new Label(String.valueOf(exams.size()));
        count.getStyleClass().add("section-count");

        Label badge = new Label("Not Scheduled");
        badge.getStyleClass().add("scheduling-badge");

        HBox titleRow = new HBox(8, title, count, badge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label caption = new Label(
                "Exam records in the loaded dataset with their course and duration. "
                        + "Exam dates and exam-to-slot or room assignments are not present "
                        + "in the loaded data, so these records do not represent a schedule."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(titleRow, caption);

        if (exams.isEmpty()) {
            Label empty = new Label(
                    "No exam records are available in the loaded data."
            );

            empty.getStyleClass().add("empty-state");
            empty.setWrapText(true);

            card.getChildren().add(empty);
            return card;
        }

        if (coursesById.isEmpty()) {
            Label noCourses = new Label(
                    "No course data is loaded. Exam course references cannot be resolved."
            );

            noCourses.getStyleClass().add("exam-unresolved-warning");
            noCourses.setWrapText(true);

            card.getChildren().add(noCourses);
        }

        VBox list = new VBox();
        list.getStyleClass().add("course-list");

        for (Exam exam : exams) {
            list.getChildren().add(buildExamRecordRow(exam));
        }

        card.getChildren().add(list);

        return card;
    }

    private VBox buildExamRecordRow(Exam exam) {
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

        HBox top = new HBox(8, examId, duration);
        top.setAlignment(Pos.CENTER_LEFT);

        Course course = exam.courseId() == null
                ? null
                : coursesById.get(exam.courseId());

        Label code = new Label(courseCodeText(exam, course));
        code.getStyleClass().add("course-code");

        Label name = new Label(courseNameText(exam, course));
        name.getStyleClass().add("course-name");
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        HBox courseRow = new HBox(8, code, name);
        courseRow.setAlignment(Pos.CENTER_LEFT);

        VBox row = new VBox(5, top, courseRow);

        row.getStyleClass().addAll(
                "course-row",
                "performance-exam-row"
        );

        if (course == null) {
            Label warning = new Label(
                    "Course reference \""
                            + safeText(exam.courseId(), "null")
                            + "\" could not be resolved from the loaded course catalog."
            );

            warning.getStyleClass().add("exam-unresolved-warning");
            warning.setWrapText(true);

            row.getChildren().add(warning);
        }

        return row;
    }

    private VBox buildRecordNotesCard(List<RecordNote> notes) {
        if (notes.isEmpty()) {
            return null;
        }

        VBox card = new VBox();

        card.getStyleClass().addAll(
                "dashboard-card",
                "performance-notes-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Record Notes");
        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Observations from the loaded records. These notes describe the data "
                        + "as stored and do not alter or infer performance."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        for (RecordNote note : notes) {
            Label line = new Label(note.text);

            line.getStyleClass().add(
                    note.warning
                            ? "exam-unresolved-warning"
                            : "exam-schedule-unavailable"
            );

            line.setWrapText(true);

            card.getChildren().add(line);
        }

        return card;
    }

    private StudentRecordData collectStudentRecordData() {
        StudentRecordData data = new StudentRecordData();

        if (currentStudent == null) {
            return data;
        }

        Set<String> seenCompletedIds = new LinkedHashSet<>();

        String[] completedIds = currentStudent.completedCourseIds();

        if (completedIds == null) {
            data.notes.add(new RecordNote(
                    "The selected student's completed-course field is missing.",
                    true
            ));
        } else {
            for (String completedId : completedIds) {
                if (completedId == null || completedId.isEmpty()) {
                    data.notes.add(new RecordNote(
                            "A completed-course entry for the selected student has no "
                                    + "course ID and was skipped.",
                            true
                    ));

                    continue;
                }

                if (!seenCompletedIds.add(completedId)) {
                    data.notes.add(new RecordNote(
                            "Duplicate completed-course reference \"" + completedId
                                    + "\" for the selected student was skipped.",
                            true
                    ));

                    continue;
                }

                Course course = coursesById.get(completedId);

                data.completed.add(
                        new CompletionRecord(completedId, course)
                );

                if (course == null) {
                    data.notes.add(new RecordNote(
                            "Completed-course reference \"" + completedId
                                    + "\" for the selected student was not found in "
                                    + "the loaded course catalog.",
                            true
                    ));
                }
            }
        }

        String studentId = currentStudent.studentId();

        boolean hasStudentId = studentId != null && !studentId.isEmpty();

        if (!hasStudentId) {
            data.notes.add(new RecordNote(
                    "The selected student has no student ID, so enrollment records "
                            + "cannot be matched to this student.",
                    true
            ));

            return data;
        }

        Set<String> seenEnrollmentKeys = new LinkedHashSet<>();

        for (Enrollment enrollment : enrollments) {
            if (!studentId.equals(enrollment.studentId())) {
                continue;
            }

            String courseId = enrollment.courseId();
            String semester = safeText(
                    enrollment.semester(),
                    "Not specified"
            );

            String key = (courseId == null ? "\u0000null" : courseId)
                    + "\u0000" + semester;

            if (!seenEnrollmentKeys.add(key)) {
                data.notes.add(new RecordNote(
                        "Duplicate enrollment record for course \""
                                + safeText(courseId, "null")
                                + "\" in semester " + semester + " was skipped.",
                        true
                ));

                continue;
            }

            Course course = courseId == null
                    ? null
                    : coursesById.get(courseId);

            data.enrollments.add(
                    new EnrollmentRecord(courseId, course, semester)
            );
        }

        Set<String> completedCourseIds = new LinkedHashSet<>();

        for (CompletionRecord record : data.completed) {
            if (record.course != null && record.courseId != null) {
                completedCourseIds.add(record.courseId);
            }
        }

        Set<String> overlapReported = new LinkedHashSet<>();

        for (EnrollmentRecord record : data.enrollments) {
            if (record.course == null
                    || record.courseId == null
                    || !completedCourseIds.contains(record.courseId)
                    || !overlapReported.add(record.courseId)) {
                continue;
            }

            data.notes.add(new RecordNote(
                    "Course " + courseLabel(record.course)
                            + " appears in both the completed-course list and the "
                            + "recorded enrollments for this student. Both records are "
                            + "shown as stored; the dataset does not specify which status "
                            + "applies.",
                    false
            ));
        }

        return data;
    }

    private List<RecordNote> collectRecordNotes(StudentRecordData studentData) {
        List<RecordNote> notes = new ArrayList<>(studentData.notes);

        Set<String> seenCourseIds = new LinkedHashSet<>();

        int missingCourseIds = 0;
        int duplicateCourseIds = 0;

        for (Course course : courses) {
            String courseId = course.courseId();

            if (courseId == null || courseId.isEmpty()) {
                missingCourseIds++;
            } else if (!seenCourseIds.add(courseId)) {
                duplicateCourseIds++;
            }
        }

        if (missingCourseIds > 0) {
            notes.add(new RecordNote(
                    missingCourseIds + " course "
                            + (missingCourseIds == 1 ? "record has" : "records have")
                            + " no course ID.",
                    true
            ));
        }

        if (duplicateCourseIds > 0) {
            notes.add(new RecordNote(
                    duplicateCourseIds + " course "
                            + (duplicateCourseIds == 1
                            ? "record duplicates"
                            : "records duplicate")
                            + " an earlier course ID; the first occurrence is used for lookups.",
                    true
            ));
        }

        Set<String> seenStudentIds = new LinkedHashSet<>();

        int missingStudentIds = 0;
        int duplicateStudentIds = 0;

        for (Student student : students) {
            String studentId = student.studentId();

            if (studentId == null || studentId.isEmpty()) {
                missingStudentIds++;
            } else if (!seenStudentIds.add(studentId)) {
                duplicateStudentIds++;
            }
        }

        if (missingStudentIds > 0) {
            notes.add(new RecordNote(
                    missingStudentIds + " student "
                            + (missingStudentIds == 1 ? "record has" : "records have")
                            + " no student ID.",
                    true
            ));
        }

        if (duplicateStudentIds > 0) {
            notes.add(new RecordNote(
                    duplicateStudentIds + " student "
                            + (duplicateStudentIds == 1
                            ? "record duplicates"
                            : "records duplicate")
                            + " an earlier student ID; the first matching record is selected.",
                    true
            ));
        }

        int orphanEnrollments = 0;
        int unresolvedEnrollmentCourses = 0;

        for (Enrollment enrollment : enrollments) {
            String studentId = enrollment.studentId();

            if (studentId == null
                    || studentId.isEmpty()
                    || !seenStudentIds.contains(studentId)) {
                orphanEnrollments++;
            }

            String courseId = enrollment.courseId();

            if (courseId == null
                    || courseId.isEmpty()
                    || !coursesById.containsKey(courseId)) {
                unresolvedEnrollmentCourses++;
            }
        }

        if (orphanEnrollments > 0) {
            notes.add(new RecordNote(
                    orphanEnrollments + " enrollment "
                            + (orphanEnrollments == 1
                            ? "record references a student ID that is"
                            : "records reference student IDs that are")
                            + " not in the loaded student list.",
                    true
            ));
        }

        if (unresolvedEnrollmentCourses > 0) {
            notes.add(new RecordNote(
                    unresolvedEnrollmentCourses + " enrollment "
                            + (unresolvedEnrollmentCourses == 1
                            ? "record references a course ID that is"
                            : "records reference course IDs that are")
                            + " not in the loaded course list.",
                    true
            ));
        }

        Set<String> seenExamIds = new LinkedHashSet<>();

        int missingExamIds = 0;
        int duplicateExamIds = 0;
        int unresolvedExamCourses = 0;
        int invalidExamDurations = 0;

        for (Exam exam : exams) {
            String examId = exam.examId();

            if (examId == null || examId.isEmpty()) {
                missingExamIds++;
            } else if (!seenExamIds.add(examId)) {
                duplicateExamIds++;
            }

            String courseId = exam.courseId();

            if (courseId == null
                    || courseId.isEmpty()
                    || !coursesById.containsKey(courseId)) {
                unresolvedExamCourses++;
            }

            if (exam.durationMinutes() <= 0) {
                invalidExamDurations++;
            }
        }

        if (missingExamIds > 0) {
            notes.add(new RecordNote(
                    missingExamIds + " exam "
                            + (missingExamIds == 1 ? "record has" : "records have")
                            + " no exam ID.",
                    true
            ));
        }

        if (duplicateExamIds > 0) {
            notes.add(new RecordNote(
                    duplicateExamIds + " exam "
                            + (duplicateExamIds == 1
                            ? "record duplicates"
                            : "records duplicate")
                            + " an earlier exam ID.",
                    true
            ));
        }

        if (unresolvedExamCourses > 0) {
            notes.add(new RecordNote(
                    unresolvedExamCourses + " exam "
                            + (unresolvedExamCourses == 1
                            ? "record references a course ID that is"
                            : "records reference course IDs that are")
                            + " not in the loaded course list.",
                    true
            ));
        }

        if (invalidExamDurations > 0) {
            boolean single = invalidExamDurations == 1;

            notes.add(new RecordNote(
                    invalidExamDurations + " exam "
                            + (single ? "record has" : "records have")
                            + " a non-positive duration and "
                            + (single ? "is shown" : "are shown")
                            + " as Not specified.",
                    true
            ));
        }

        return notes;
    }

    private String courseCodeText(Exam exam, Course course) {
        if (course != null) {
            return safeText(
                    course.code(),
                    safeText(exam.courseId(), "Unknown course")
            );
        }

        if (exam != null && exam.courseId() != null) {
            return exam.courseId();
        }

        return "Unknown course";
    }

    private String courseNameText(Exam exam, Course course) {
        if (course != null) {
            return safeText(course.name(), "Unnamed course");
        }

        if (exam != null && exam.courseId() != null) {
            return "Course not found in loaded courses";
        }

        return "Missing course reference";
    }

    private String courseLabel(Course course) {
        if (course == null) {
            return "Unknown course";
        }

        return safeText(
                course.code(),
                safeText(course.courseId(), "Unnamed course")
        );
    }

    /**
     * Retained for source compatibility with the original screen stub.
     * Algorithm benchmark charts are not part of this academic-records screen.
     */
    public void runBenchmark(int n) {
        // Intentionally no-op: the screen reports academic activity and data
        // limitations only; it does not run or draw algorithm benchmarks.
    }

    private String safeText(String text, String fallback) {
        return text == null || text.isEmpty() ? fallback : text;
    }

    private static class StudentRecordData {
        private final List<CompletionRecord> completed = new ArrayList<>();
        private final List<EnrollmentRecord> enrollments = new ArrayList<>();
        private final List<RecordNote> notes = new ArrayList<>();

        private int resolvedCompletedCount() {
            int count = 0;

            for (CompletionRecord record : completed) {
                if (record.course != null) {
                    count++;
                }
            }

            return count;
        }

        private int resolvedEnrollmentCount() {
            int count = 0;

            for (EnrollmentRecord record : enrollments) {
                if (record.course != null) {
                    count++;
                }
            }

            return count;
        }
    }

    private static class CompletionRecord {
        private final String courseId;
        private final Course course;

        private CompletionRecord(String courseId, Course course) {
            this.courseId = courseId;
            this.course = course;
        }
    }

    private static class EnrollmentRecord {
        private final String courseId;
        private final Course course;
        private final String semester;

        private EnrollmentRecord(
                String courseId,
                Course course,
                String semester
        ) {
            this.courseId = courseId;
            this.course = course;
            this.semester = semester;
        }
    }

    private static class RecordNote {
        private final String text;
        private final boolean warning;

        private RecordNote(String text, boolean warning) {
            this.text = text;
            this.warning = warning;
        }
    }
}
