
package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.model.Room;
import eg.edu.benha.ele331.services.ExamConflictService;
import eg.edu.benha.ele331.services.ExamSchedulingService;

import javafx.application.Platform;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JavaFX screen for browsing exams in the loaded dataset.
 *
 * Displays exam records, course information, duration,
 * and the actual availability of scheduling information.
 *
 * This view does not assign exams to rooms or time slots.
 */
public class ExamsView extends VBox {

    private final ExamSchedulingService schedulingService;
    private final ExamConflictService conflictService;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);

    private final List<Exam> exams = new ArrayList<>();
    private final Map<String, Course> coursesById = new HashMap<>();

    private int examSlotCount;
    private int roomCount;
    private int selectedExamIndex = -1;


    public ExamsView() {
        this(null, null);
    }


    public ExamsView(
            ExamSchedulingService schedulingService,
            ExamConflictService conflictService
    ) {
        this.schedulingService = schedulingService;
        this.conflictService = conflictService;

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        content.getStyleClass().add(
                "dashboard-content"
        );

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


    // =========================================================
    // Data
    // =========================================================

    public void refresh() {
        loadData();
        ensureSelectedExam();
        rebuildContent();
    }


    private void loadData() {
        exams.clear();

        Exam[] loadedExams = DataLoader.exams();

        if (loadedExams != null) {
            for (Exam exam : loadedExams) {
                if (exam != null) {
                    exams.add(exam);
                }
            }
        }

        coursesById.clear();

        Course[] loadedCourses = DataLoader.courses();

        if (loadedCourses != null) {
            for (Course course : loadedCourses) {
                if (course != null && course.courseId() != null) {
                    coursesById.put(
                            course.courseId(),
                            course
                    );
                }
            }
        }

        examSlotCount = 0;

        ExamSlot[] loadedSlots = DataLoader.examSlots();

        if (loadedSlots != null) {
            for (ExamSlot slot : loadedSlots) {
                if (slot != null) {
                    examSlotCount++;
                }
            }
        }

        roomCount = 0;

        Room[] loadedRooms = DataLoader.rooms();

        if (loadedRooms != null) {
            for (Room room : loadedRooms) {
                if (room != null) {
                    roomCount++;
                }
            }
        }
    }


    private void ensureSelectedExam() {
        if (exams.isEmpty()) {
            selectedExamIndex = -1;

        } else if (selectedExamIndex < 0
                || selectedExamIndex >= exams.size()) {

            selectedExamIndex = 0;
        }
    }


    // =========================================================
    // Screen Layout
    // =========================================================

    private void rebuildContent() {
        content.getChildren().clear();

        content.getChildren().addAll(
                buildHeaderSection(),
                buildSummaryRow(),
                buildSchedulingCard(),
                buildMainRow()
        );
    }


    private VBox buildHeaderSection() {
        Label eyebrow = new Label("ASSESSMENT OVERVIEW");

        eyebrow.getStyleClass().add(
                "exams-header-eyebrow"
        );

        Label heading = new Label("Exams");

        heading.getStyleClass().add(
                "dashboard-heading"
        );

        Label description = new Label(
                "Browse exam records, review their course information, "
                        + "and inspect the available exam details."
        );

        description.getStyleClass().add(
                "dashboard-description"
        );

        description.setWrapText(true);

        VBox section = new VBox(
                7,
                eyebrow,
                heading,
                description
        );

        section.getStyleClass().add(
                "dashboard-heading-section"
        );

        return section;
    }


    // =========================================================
    // Summary
    // =========================================================

    private FlowPane buildSummaryRow() {
        Set<String> courseIdsWithExams =
                new LinkedHashSet<>();

        int unresolvedReferences = 0;
        long totalDuration = 0;

        for (Exam exam : exams) {
            Course course = resolveCourse(exam);

            if (course != null) {
                courseIdsWithExams.add(
                        exam.courseId()
                );

            } else {
                unresolvedReferences++;
            }

            if (exam.durationMinutes() > 0) {
                totalDuration += exam.durationMinutes();
            }
        }

        String durationText;

        if (exams.isEmpty()) {
            durationText = "0 min";

        } else if (totalDuration > 0) {
            durationText = totalDuration + " min";

        } else {
            durationText = "Not available";
        }

        FlowPane row = new FlowPane();

        row.getStyleClass().add(
                "summary-row"
        );

        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildMetricCard(
                        String.valueOf(exams.size()),
                        "Total Exams",
                        "exams-metric-blue"
                ),

                buildMetricCard(
                        String.valueOf(courseIdsWithExams.size()),
                        "Courses with Exams",
                        "exams-metric-purple"
                ),

                buildMetricCard(
                        durationText,
                        "Combined Exam Duration",
                        "exams-metric-teal"
                )
        );

        if (unresolvedReferences > 0) {
            row.getChildren().add(
                    buildMetricCard(
                            String.valueOf(unresolvedReferences),
                            "Unresolved References",
                            "exams-metric-orange"
                    )
            );
        }

        return row;
    }


    private VBox buildMetricCard(
            String valueText,
            String labelText,
            String colorClass
    ) {
        Label value = new Label(valueText);

        value.getStyleClass().add(
                "exams-metric-value"
        );

        value.setWrapText(true);

        Label label = new Label(labelText);

        label.getStyleClass().add(
                "summary-label"
        );

        label.setWrapText(true);

        VBox card = new VBox(
                8,
                value,
                label
        );

        card.getStyleClass().addAll(
                "summary-card",
                "exams-metric-card",
                colorClass
        );

        card.setAlignment(
                Pos.CENTER_LEFT
        );

        return card;
    }


    // =========================================================
    // Scheduling Information
    // =========================================================

    private VBox buildSchedulingCard() {
        VBox card = new VBox(12);

        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-scheduling-card",
                "exams-scheduling-panel"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label indicator = new Label("!");

        indicator.getStyleClass().add(
                "exams-scheduling-indicator"
        );

        VBox indicatorBox = new VBox(indicator);

        indicatorBox.setAlignment(
                Pos.CENTER
        );

        Label title = new Label(
                "Scheduling Information"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label badge = new Label("Not Scheduled");

        badge.getStyleClass().add(
                "exams-scheduling-badge"
        );

        HBox titleRow = new HBox(
                9,
                title,
                badge
        );

        titleRow.setAlignment(
                Pos.CENTER_LEFT
        );

        Label summary = new Label(
                "Exam dates, assigned time slots, and room assignments "
                        + "are not currently available for the exam records."
        );

        summary.getStyleClass().add(
                "scheduling-text"
        );

        summary.setWrapText(true);

        Label resources = new Label(
                schedulingResourcesText()
        );

        resources.getStyleClass().add(
                "scheduling-meta"
        );

        resources.setWrapText(true);

        VBox information = new VBox(
                7,
                titleRow,
                summary,
                resources
        );

        HBox.setHgrow(
                information,
                Priority.ALWAYS
        );

        HBox body = new HBox(
                14,
                indicatorBox,
                information
        );

        body.setAlignment(
                Pos.CENTER_LEFT
        );

        card.getChildren().add(body);

        return card;
    }


    private String schedulingResourcesText() {
        if (examSlotCount == 0 && roomCount == 0) {
            return "No time slots or rooms are defined, "
                    + "and no exam assignments link exams to schedules.";
        }

        String slotsText = examSlotCount
                + (examSlotCount == 1
                ? " time slot"
                : " time slots");

        String roomsText = roomCount
                + (roomCount == 1
                ? " room"
                : " rooms");

        return "The loaded data defines "
                + slotsText
                + " and "
                + roomsText
                + ", but no exam assignments link exams "
                + "to a time slot or room.";
    }


    // =========================================================
    // Main Layout
    // =========================================================

    private HBox buildMainRow() {
        VBox listCard = buildExamsListCard();
        VBox detailsCard = buildExamDetailsCard();

        listCard.setMaxWidth(Double.MAX_VALUE);
        listCard.setMinWidth(0);

        HBox.setHgrow(
                listCard,
                Priority.ALWAYS
        );

        detailsCard.setPrefWidth(310);
        detailsCard.setMinWidth(270);
        detailsCard.setMaxWidth(350);

        HBox row = new HBox(
                16,
                listCard,
                detailsCard
        );

        row.getStyleClass().add(
                "exams-layout-row"
        );

        return row;
    }


    // =========================================================
    // Exam List
    // =========================================================

    private VBox buildExamsListCard() {
        VBox card = new VBox(12);

        card.getStyleClass().addAll(
                "dashboard-card",
                "exams-list-panel"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Exam Catalogue");

        title.getStyleClass().add(
                "section-title"
        );

        Label count = new Label(
                String.valueOf(exams.size())
        );

        count.getStyleClass().add(
                "section-count"
        );

        HBox titleRow = new HBox(
                8,
                title,
                count
        );

        titleRow.setAlignment(
                Pos.CENTER_LEFT
        );

        Label caption = new Label(
                "Select an exam to inspect its available information."
        );

        caption.getStyleClass().add(
                "section-caption"
        );

        caption.setWrapText(true);

        card.getChildren().addAll(
                titleRow,
                caption
        );

        if (exams.isEmpty()) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "No exam data is available."
                    )
            );

            if (coursesById.isEmpty()) {
                card.getChildren().add(
                        buildEmptyMessage(
                                "No course data is loaded."
                        )
                );
            }

            return card;
        }

        if (coursesById.isEmpty()) {
            Label warning = new Label(
                    "No course data is loaded. "
                            + "Course references cannot be resolved."
            );

            warning.getStyleClass().add(
                    "exam-unresolved-warning"
            );

            warning.setWrapText(true);

            card.getChildren().add(warning);
        }

        VBox list = new VBox(8);

        for (int i = 0; i < exams.size(); i++) {
            list.getChildren().add(
                    buildExamRow(
                            exams.get(i),
                            i
                    )
            );
        }

        card.getChildren().add(list);

        return card;
    }


    private VBox buildExamRow(
            Exam exam,
            int index
    ) {
        Course course = resolveCourse(exam);

        boolean selected =
                index == selectedExamIndex;

        Label indexLabel = new Label(
                String.format("%02d", index + 1)
        );

        indexLabel.getStyleClass().add(
                "exam-list-index"
        );

        Label examId = new Label(
                safeText(
                        exam.examId(),
                        "Unknown exam ID"
                )
        );

        examId.getStyleClass().add(
                "exam-id"
        );

        Label duration = new Label(
                durationShortText(exam)
        );

        duration.getStyleClass().add(
                "exam-duration-badge"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button detailsButton = new Button(
                selected
                        ? "Viewing"
                        : "View Details"
        );

        detailsButton.getStyleClass().addAll(
                "course-action-button",
                "details-button",
                "exam-details-button"
        );

        if (selected) {
            detailsButton.getStyleClass().add(
                    "details-button-selected"
            );
        }

        detailsButton.setFocusTraversable(false);

        detailsButton.setOnAction(event -> {
            selectedExamIndex = index;
            rebuildPreservingScroll();
        });

        HBox top = new HBox(
                8,
                indexLabel,
                examId,
                duration,
                spacer,
                detailsButton
        );

        top.setAlignment(
                Pos.CENTER_LEFT
        );

        Label code = new Label(
                courseCodeText(exam, course)
        );

        code.getStyleClass().add(
                "course-code"
        );

        Label name = new Label(
                courseNameText(exam, course)
        );

        name.getStyleClass().add(
                "course-name"
        );

        name.setWrapText(true);

        HBox.setHgrow(
                name,
                Priority.ALWAYS
        );

        HBox courseRow = new HBox(
                8,
                code,
                name
        );

        courseRow.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox row = new VBox(
                8,
                top,
                courseRow
        );

        row.getStyleClass().add(
                "exam-list-item"
        );

        if (selected) {
            row.getStyleClass().add(
                    "exam-list-item-selected"
            );
        }

        if (course == null) {
            Label warning = new Label(
                    unresolvedMessage(exam)
            );

            warning.getStyleClass().add(
                    "exam-unresolved-warning"
            );

            warning.setWrapText(true);

            row.getChildren().add(warning);
        }

        return row;
    }


    // =========================================================
    // Selected Exam Details
    // =========================================================

    private VBox buildExamDetailsCard() {
        VBox card = new VBox(14);

        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-details-panel"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Exam Details");

        title.getStyleClass().add(
                "section-title"
        );

        Label caption = new Label(
                "Detailed information about the selected exam."
        );

        caption.getStyleClass().add(
                "section-caption"
        );

        caption.setWrapText(true);

        card.getChildren().addAll(
                title,
                caption
        );

        if (exams.isEmpty()
                || selectedExamIndex < 0
                || selectedExamIndex >= exams.size()) {

            card.getChildren().add(
                    buildEmptyMessage(
                            "No exams are available to inspect."
                    )
            );

            return card;
        }

        Exam exam = exams.get(selectedExamIndex);
        Course course = resolveCourse(exam);

        card.getChildren().add(
                buildSelectedExamHeader(exam)
        );

        card.getChildren().add(
                buildDurationHighlight(exam)
        );

        Label courseSectionTitle = new Label(
                "Course Information"
        );

        courseSectionTitle.getStyleClass().add(
                "exam-details-section-title"
        );

        card.getChildren().addAll(
                courseSectionTitle,

                buildDetailRow(
                        "Course Code",
                        courseCodeText(exam, course)
                ),

                buildDetailRow(
                        "Course Name",
                        courseNameText(exam, course)
                ),

                buildDetailRow(
                        "Course ID",
                        exam.courseId() == null
                                ? "Not specified"
                                : exam.courseId()
                )
        );

        Label examSectionTitle = new Label(
                "Exam Information"
        );

        examSectionTitle.getStyleClass().add(
                "exam-details-section-title"
        );

        card.getChildren().addAll(
                examSectionTitle,

                buildDetailRow(
                        "Exam ID",
                        safeText(
                                exam.examId(),
                                "Not specified"
                        )
                ),

                buildDetailRow(
                        "Duration",
                        durationLongText(exam)
                ),

                buildDetailRow(
                        "Scheduling",
                        "Not available"
                )
        );

        if (course == null) {
            Label warning = new Label(
                    unresolvedMessage(exam)
            );

            warning.getStyleClass().add(
                    "exam-unresolved-warning"
            );

            warning.setWrapText(true);

            card.getChildren().add(warning);
        }

        card.getChildren().add(
                buildSchedulingNote()
        );

        return card;
    }


    private HBox buildSelectedExamHeader(Exam exam) {
        Label examId = new Label(
                safeText(
                        exam.examId(),
                        "Unknown exam"
                )
        );

        examId.getStyleClass().add(
                "exam-details-id"
        );

        Label badge = new Label(
                "Unscheduled"
        );

        badge.getStyleClass().add(
                "exam-details-status"
        );

        VBox identity = new VBox(
                5,
                examId,
                badge
        );

        HBox header = new HBox(identity);

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        return header;
    }


    private VBox buildDurationHighlight(Exam exam) {
        int minutes = exam.durationMinutes();

        String duration = minutes > 0
                ? String.valueOf(minutes)
                : "—";

        Label value = new Label(duration);

        value.getStyleClass().add(
                "exam-duration-value"
        );

        Label unit = new Label(
                minutes > 0
                        ? "MINUTES"
                        : "NOT SPECIFIED"
        );

        unit.getStyleClass().add(
                "exam-duration-unit"
        );

        VBox card = new VBox(
                5,
                value,
                unit
        );

        card.getStyleClass().add(
                "exam-duration-highlight"
        );

        card.setAlignment(
                Pos.CENTER_LEFT
        );

        return card;
    }


    private Label buildSchedulingNote() {
        Label note = new Label(
                "No exam date, assigned time slot, "
                        + "or room is present in this exam record."
        );

        note.getStyleClass().add(
                "exam-schedule-unavailable"
        );

        note.setWrapText(true);

        return note;
    }


    private HBox buildDetailRow(
            String labelText,
            String valueText
    ) {
        Label label = new Label(labelText);

        label.getStyleClass().add(
                "detail-label"
        );

        Label value = new Label(valueText);

        value.getStyleClass().add(
                "detail-value"
        );

        value.setWrapText(true);

        HBox.setHgrow(
                value,
                Priority.ALWAYS
        );

        HBox row = new HBox(
                8,
                label,
                value
        );

        row.getStyleClass().add(
                "detail-row"
        );

        row.setAlignment(
                Pos.TOP_LEFT
        );

        return row;
    }


    // =========================================================
    // Resolution and Formatting
    // =========================================================

    private Course resolveCourse(Exam exam) {
        if (exam == null || exam.courseId() == null) {
            return null;
        }

        return coursesById.get(
                exam.courseId()
        );
    }


    private String courseCodeText(
            Exam exam,
            Course course
    ) {
        if (course != null) {
            return safeText(
                    course.code(),
                    safeText(
                            exam.courseId(),
                            "Unknown course"
                    )
            );
        }

        if (exam != null && exam.courseId() != null) {
            return exam.courseId();
        }

        return "Unknown course";
    }


    private String courseNameText(
            Exam exam,
            Course course
    ) {
        if (course != null) {
            return safeText(
                    course.name(),
                    "Unnamed course"
            );
        }

        if (exam != null && exam.courseId() != null) {
            return "Course not found in loaded courses";
        }

        return "Missing course reference";
    }


    private String unresolvedMessage(Exam exam) {
        if (exam == null || exam.courseId() == null) {
            return "This exam has no course reference.";
        }

        return "Course reference \""
                + exam.courseId()
                + "\" could not be resolved from loaded courses.";
    }


    private String durationShortText(Exam exam) {
        int minutes = exam == null
                ? 0
                : exam.durationMinutes();

        return minutes > 0
                ? minutes + " min"
                : "Not specified";
    }


    private String durationLongText(Exam exam) {
        int minutes = exam == null
                ? 0
                : exam.durationMinutes();

        return minutes > 0
                ? minutes + " minutes"
                : "Not specified";
    }


    // =========================================================
    // Scroll Handling
    // =========================================================

    private void rebuildPreservingScroll() {
        double previousScroll = scrollPane.getVvalue();

        rebuildContent();

        if (previousScroll > 0) {
            Platform.runLater(
                    () -> scrollPane.setVvalue(previousScroll)
            );
        }
    }


    // =========================================================
    // Helpers
    // =========================================================

    private Label buildEmptyMessage(String message) {
        Label empty = new Label(message);

        empty.getStyleClass().add(
                "empty-state"
        );

        empty.setWrapText(true);

        return empty;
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
