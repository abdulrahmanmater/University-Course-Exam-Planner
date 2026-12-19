package eg.edu.benha.ele331.ui;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.ExamAssignment;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.model.Room;
import eg.edu.benha.ele331.services.ExamConflictService;
import eg.edu.benha.ele331.services.ExamSchedulingService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ExamSchedulingView extends VBox {

    private final ExamSchedulingService schedulingService;
    private final ExamConflictService conflictService;

    private final VBox content = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(content);

    private final ComboBox<Exam> examSelector = new ComboBox<>();
    private final ComboBox<ExamSlot> slotSelector = new ComboBox<>();
    private final ComboBox<Room> roomSelector = new ComboBox<>();

    private final Label assignmentStatus = new Label();

    private final TableView<ScheduleRow> scheduledTable =
            new TableView<>();

    private final List<Exam> exams = new ArrayList<>();
    private final List<ExamSlot> examSlots = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();

    private final Map<String, Course> coursesById = new HashMap<>();
    private final Map<String, Exam> examsById = new HashMap<>();
    private final Map<String, ExamSlot> slotsById = new HashMap<>();
    private final Map<String, Room> roomsById = new HashMap<>();

    public ExamSchedulingView(ExamSchedulingService schedulingService) {
        if (schedulingService == null) {
            throw new IllegalArgumentException(
                    "ExamSchedulingService cannot be null"
            );
        }

        this.schedulingService = schedulingService;
        this.conflictService = schedulingService.conflictService();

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

        configureSelectors();
        configureScheduledTable();

        getChildren().add(scrollPane);

        loadData();
        refresh();
    }

    private void configureSelectors() {
        examSelector.setMaxWidth(Double.MAX_VALUE);
        slotSelector.setMaxWidth(Double.MAX_VALUE);
        roomSelector.setMaxWidth(Double.MAX_VALUE);

        examSelector.setConverter(new StringConverter<Exam>() {
            @Override
            public String toString(Exam exam) {
                return exam == null
                        ? ""
                        : examDisplayText(exam);
            }

            @Override
            public Exam fromString(String text) {
                return null;
            }
        });

        slotSelector.setConverter(new StringConverter<ExamSlot>() {
            @Override
            public String toString(ExamSlot slot) {
                return slot == null
                        ? ""
                        : slot.slotId()
                        + " | "
                        + slot.start()
                        + " - "
                        + slot.end();
            }

            @Override
            public ExamSlot fromString(String text) {
                return null;
            }
        });

        roomSelector.setConverter(new StringConverter<Room>() {
            @Override
            public String toString(Room room) {
                if (room == null) {
                    return "";
                }

                return safeText(room.name(), room.roomId())
                        + " | Capacity: "
                        + room.capacity();
            }

            @Override
            public Room fromString(String text) {
                return null;
            }
        });

        examSelector.setOnAction(event -> updateAssignmentStatus());
        slotSelector.setOnAction(event -> updateAssignmentStatus());
        roomSelector.setOnAction(event -> updateAssignmentStatus());
    }

    private void configureScheduledTable() {
        TableColumn<ScheduleRow, String> examColumn =
                new TableColumn<>("Exam");

        examColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().examId())
        );

        TableColumn<ScheduleRow, String> courseColumn =
                new TableColumn<>("Course");

        courseColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().course())
        );

        TableColumn<ScheduleRow, String> slotColumn =
                new TableColumn<>("Exam Slot");

        slotColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().slot())
        );

        TableColumn<ScheduleRow, String> roomColumn =
                new TableColumn<>("Room");

        roomColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().room())
        );

        scheduledTable.getColumns().setAll(
                examColumn,
                courseColumn,
                slotColumn,
                roomColumn
        );

        scheduledTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        scheduledTable.setPlaceholder(
                new Label("No exams have been scheduled yet.")
        );

        scheduledTable.getStyleClass().add(
                "performance-results-table"
        );

        scheduledTable.setPrefHeight(280);
        scheduledTable.setMinHeight(220);
    }

    private void loadData() {
        exams.clear();
        examsById.clear();

        Exam[] loadedExams = DataLoader.exams();

        if (loadedExams != null) {
            for (Exam exam : loadedExams) {
                if (exam != null) {
                    exams.add(exam);

                    if (exam.examId() != null) {
                        examsById.put(exam.examId(), exam);
                    }
                }
            }
        }

        examSlots.clear();
        slotsById.clear();

        ExamSlot[] loadedSlots = DataLoader.examSlots();

        if (loadedSlots != null) {
            for (ExamSlot slot : loadedSlots) {
                if (slot != null) {
                    examSlots.add(slot);

                    if (slot.slotId() != null) {
                        slotsById.put(slot.slotId(), slot);
                    }
                }
            }
        }

        rooms.clear();
        roomsById.clear();

        Room[] loadedRooms = DataLoader.rooms();

        if (loadedRooms != null) {
            for (Room room : loadedRooms) {
                if (room != null) {
                    rooms.add(room);

                    if (room.roomId() != null) {
                        roomsById.put(room.roomId(), room);
                    }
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
    }

    public void refresh() {
        updateExamSelector();
        updateSlotSelector();
        updateRoomSelector();
        updateScheduledTable();
        rebuildContent();
        updateAssignmentStatus();
    }

    private void updateExamSelector() {
        String previousExamId = examSelector.getValue() == null
                ? null
                : examSelector.getValue().examId();

        Set<String> scheduledExamIds = getScheduledExamIds();

        List<Exam> availableExams = new ArrayList<>();

        for (Exam exam : exams) {
            if (exam.examId() != null
                    && !scheduledExamIds.contains(exam.examId())) {
                availableExams.add(exam);
            }
        }

        examSelector.getItems().setAll(availableExams);

        Exam selectedExam = null;

        if (previousExamId != null) {
            for (Exam exam : availableExams) {
                if (previousExamId.equals(exam.examId())) {
                    selectedExam = exam;
                    break;
                }
            }
        }

        if (selectedExam == null && !availableExams.isEmpty()) {
            selectedExam = availableExams.get(0);
        }

        examSelector.setValue(selectedExam);
        examSelector.setDisable(availableExams.isEmpty());
    }

    private void updateSlotSelector() {
        String previousSlotId = slotSelector.getValue() == null
                ? null
                : slotSelector.getValue().slotId();

        slotSelector.getItems().setAll(examSlots);

        ExamSlot selectedSlot = null;

        if (previousSlotId != null) {
            for (ExamSlot slot : examSlots) {
                if (previousSlotId.equals(slot.slotId())) {
                    selectedSlot = slot;
                    break;
                }
            }
        }

        if (selectedSlot == null && !examSlots.isEmpty()) {
            selectedSlot = examSlots.get(0);
        }

        slotSelector.setValue(selectedSlot);
        slotSelector.setDisable(examSlots.isEmpty());
    }

    private void updateRoomSelector() {
        String previousRoomId = roomSelector.getValue() == null
                ? null
                : roomSelector.getValue().roomId();

        roomSelector.getItems().setAll(rooms);

        Room selectedRoom = null;

        if (previousRoomId != null) {
            for (Room room : rooms) {
                if (previousRoomId.equals(room.roomId())) {
                    selectedRoom = room;
                    break;
                }
            }
        }

        if (selectedRoom == null && !rooms.isEmpty()) {
            selectedRoom = rooms.get(0);
        }

        roomSelector.setValue(selectedRoom);
        roomSelector.setDisable(rooms.isEmpty());
    }

    private Set<String> getScheduledExamIds() {
        Set<String> result = new HashSet<>();

        ExamAssignment[] assignments =
                schedulingService.assignmentsByStartTime();

        for (ExamAssignment assignment : assignments) {
            if (assignment != null && assignment.examId() != null) {
                result.add(assignment.examId());
            }
        }

        return result;
    }
        private void rebuildContent() {
        content.getChildren().setAll(
                buildHeaderSection(),
                buildSummaryRow(),
                buildAssignmentCard(),
                buildScheduledCard()
        );
    }

    private VBox buildHeaderSection() {
        Label eyebrow = new Label("EXAM MANAGEMENT");

        eyebrow.getStyleClass().add(
                "exams-header-eyebrow"
        );

        Label heading = new Label("Exam Scheduling");

        heading.getStyleClass().add(
                "dashboard-heading"
        );

        Label description = new Label(
                "Assign each exam to an available time slot and room. "
                        + "The scheduling service checks room and student conflicts."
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

    private FlowPane buildSummaryRow() {
        int scheduledCount =
                schedulingService.assignmentsByStartTime().length;

        int remainingCount = Math.max(
                0,
                exams.size() - scheduledCount
        );

        FlowPane row = new FlowPane();

        row.getStyleClass().add("summary-row");
        row.setHgap(12);
        row.setVgap(12);

        row.getChildren().addAll(
                buildMetricCard(
                        String.valueOf(exams.size()),
                        "Total Exams",
                        "exams-metric-blue"
                ),
                buildMetricCard(
                        String.valueOf(scheduledCount),
                        "Scheduled Exams",
                        "exams-metric-teal"
                ),
                buildMetricCard(
                        String.valueOf(remainingCount),
                        "Remaining Exams",
                        "exams-metric-orange"
                ),
                buildMetricCard(
                        String.valueOf(examSlots.size()),
                        "Available Time Slots",
                        "exams-metric-purple"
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
                "exams-metric-value"
        );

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

        card.setAlignment(Pos.CENTER_LEFT);

        return card;
    }

    private VBox buildAssignmentCard() {
        VBox card = new VBox(14);

        card.getStyleClass().addAll(
                "dashboard-card",
                "exam-scheduling-panel"
        );

        Label title = new Label("Assign an Exam");

        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Select an unscheduled exam, a time slot, and a room."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(title, caption);

        if (exams.isEmpty()) {
            card.getChildren().add(
                    buildEmptyMessage("No exam records are available.")
            );

            return card;
        }

        if (examSelector.getItems().isEmpty()) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "All exams have been scheduled."
                    )
            );

            return card;
        }

        if (examSlots.isEmpty()) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "No exam slots are available in the loaded data."
                    )
            );

            return card;
        }

        if (rooms.isEmpty()) {
            card.getChildren().add(
                    buildEmptyMessage(
                            "No rooms are available in the loaded data."
                    )
            );

            return card;
        }

        VBox examField = buildSelectionField(
                "Exam",
                examSelector
        );

        VBox slotField = buildSelectionField(
                "Time Slot",
                slotSelector
        );

        VBox roomField = buildSelectionField(
                "Room",
                roomSelector
        );

        HBox fields = new HBox(
                14,
                examField,
                slotField,
                roomField
        );

        fields.setAlignment(Pos.TOP_LEFT);

        HBox.setHgrow(examField, Priority.ALWAYS);
        HBox.setHgrow(slotField, Priority.ALWAYS);
        HBox.setHgrow(roomField, Priority.ALWAYS);

        Button assignButton = new Button("Assign Exam");

        assignButton.getStyleClass().addAll(
                "course-action-button",
                "select-button"
        );

        assignButton.setOnAction(
                event -> handleAssignment()
        );

        assignmentStatus.getStyleClass().setAll(
                "scheduling-status"
        );

        assignmentStatus.setWrapText(true);

        Label capacityNote = new Label(
                "Room capacity is shown for reference. "
                        + "The current scheduling service does not validate capacity."
        );

        capacityNote.getStyleClass().add(
                "scheduling-meta"
        );

        capacityNote.setWrapText(true);

        card.getChildren().addAll(
                fields,
                capacityNote,
                assignButton,
                assignmentStatus
        );

        return card;
    }

    private VBox buildSelectionField(
            String labelText,
            ComboBox<?> selector
    ) {
        Label label = new Label(labelText);

        label.getStyleClass().add("student-label");

        selector.setMaxWidth(Double.MAX_VALUE);

        VBox field = new VBox(
                7,
                label,
                selector
        );

        field.setMinWidth(0);

        return field;
    }

    private VBox buildScheduledCard() {
        VBox card = new VBox(12);

        card.getStyleClass().add("dashboard-card");

        Label title = new Label("Scheduled Exams");

        title.getStyleClass().add("section-title");

        Label caption = new Label(
                "Assignments are displayed in ascending order by slot start time."
        );

        caption.getStyleClass().add("section-caption");
        caption.setWrapText(true);

        card.getChildren().addAll(
                title,
                caption,
                scheduledTable
        );

        return card;
    }

    private void handleAssignment() {
        Exam exam = examSelector.getValue();
        ExamSlot slot = slotSelector.getValue();
        Room room = roomSelector.getValue();

        if (exam == null || slot == null || room == null) {
            showAssignmentStatus(
                    "Select an exam, a time slot, and a room.",
                    false
            );

            return;
        }

        String rejectionReason = conflictService.rejectReason(
                exam.examId(),
                slot.slotId(),
                room.roomId()
        );

        if (rejectionReason != null) {
            showAssignmentStatus(
                    "Assignment rejected: " + rejectionReason,
                    false
            );

            return;
        }

        boolean accepted = schedulingService.accept(
                exam.examId(),
                slot.slotId(),
                room.roomId()
        );

        if (!accepted) {
            showAssignmentStatus(
                    "The scheduling service rejected this assignment.",
                    false
            );

            return;
        }

        showAssignmentStatus(
                "Exam " + exam.examId() + " was scheduled successfully.",
                true
        );

        refresh();
    }

    private void showAssignmentStatus(
            String message,
            boolean success
    ) {
        assignmentStatus.setText(message);

        assignmentStatus.getStyleClass().setAll(
                "scheduling-status",
                success
                        ? "scheduling-status-success"
                        : "scheduling-status-error"
        );
    }

    private void updateAssignmentStatus() {
        Exam exam = examSelector.getValue();
        ExamSlot slot = slotSelector.getValue();
        Room room = roomSelector.getValue();

        if (exam == null || slot == null || room == null) {
            assignmentStatus.setText(
                    "Choose all three fields to check the assignment."
            );

            assignmentStatus.getStyleClass().setAll(
                    "scheduling-status"
            );

            return;
        }

        String rejectionReason = conflictService.rejectReason(
                exam.examId(),
                slot.slotId(),
                room.roomId()
        );

        if (rejectionReason != null) {
            showAssignmentStatus(
                    "Not available: " + rejectionReason,
                    false
            );

        } else {
            showAssignmentStatus(
                    "No scheduling conflict detected. You can assign this exam.",
                    true
            );
        }
    }

    private void updateScheduledTable() {
        ObservableList<ScheduleRow> rows =
                FXCollections.observableArrayList();

        ExamAssignment[] assignments =
                schedulingService.assignmentsByStartTime();

        for (ExamAssignment assignment : assignments) {
            if (assignment == null) {
                continue;
            }

            Exam exam = examsById.get(assignment.examId());
            ExamSlot slot = slotsById.get(assignment.slotId());
            Room room = roomsById.get(assignment.roomId());

            String examId = safeText(
                    assignment.examId(),
                    "Unknown exam"
            );

            String courseText = exam == null
                    ? "Unknown course"
                    : courseDisplayText(exam);

            String slotText = slot == null
                    ? assignment.slotId()
                    : slot.slotId()
                    + " | "
                    + slot.start()
                    + " - "
                    + slot.end();

            String roomText = room == null
                    ? assignment.roomId()
                    : safeText(room.name(), room.roomId());

            rows.add(
                    new ScheduleRow(
                            examId,
                            courseText,
                            slotText,
                            roomText
                    )
            );
        }

        scheduledTable.setItems(rows);
    }
        private String examDisplayText(Exam exam) {
        if (exam == null) {
            return "";
        }

        String duration = exam.durationMinutes() > 0
                ? exam.durationMinutes() + " min"
                : "Duration not specified";

        return safeText(exam.examId(), "Unknown exam")
                + " | "
                + courseDisplayText(exam)
                + " | "
                + duration;
    }

    private String courseDisplayText(Exam exam) {
        if (exam == null) {
            return "Unknown course";
        }

        Course course = coursesById.get(exam.courseId());

        if (course == null) {
            return safeText(
                    exam.courseId(),
                    "Unknown course"
            );
        }

        String code = safeText(
                course.code(),
                safeText(course.courseId(), "Unknown course")
        );

        String name = safeText(
                course.name(),
                "Unnamed course"
        );

        return code + " - " + name;
    }

    private Label buildEmptyMessage(String message) {
        Label empty = new Label(message);

        empty.getStyleClass().add("empty-state");
        empty.setWrapText(true);

        return empty;
    }

    private String safeText(
            String value,
            String fallback
    ) {
        return value == null || value.isBlank()
                ? fallback
                : value;
    }

    private static class ScheduleRow {

        private final String examId;
        private final String course;
        private final String slot;
        private final String room;

        private ScheduleRow(
                String examId,
                String course,
                String slot,
                String room
        ) {
            this.examId = examId;
            this.course = course;
            this.slot = slot;
            this.room = room;
        }

        public String examId() {
            return examId;
        }

        public String course() {
            return course;
        }

        public String slot() {
            return slot;
        }

        public String room() {
            return room;
        }
    }
}