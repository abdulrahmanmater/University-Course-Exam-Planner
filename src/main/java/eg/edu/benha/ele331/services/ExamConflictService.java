package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.ExamAssignment;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.model.Room;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.utils.DateTimeUtil;

public class ExamConflictService {

    private final DynamicArray<ExamAssignment> assignments;

    private final Exam[] exams;
    private final Enrollment[] enrollments;
    private final ExamSlot[] examSlots;
    private final Room[] rooms;

    public ExamConflictService(DynamicArray<ExamAssignment> assignments) {

        if (assignments == null) {
            throw new IllegalArgumentException(
                    "Assignments cannot be null");
        }

        this.assignments = assignments;

        this.exams = DataLoader.exams();
        this.enrollments = DataLoader.enrollments();
        this.examSlots = DataLoader.examSlots();
        this.rooms = DataLoader.rooms();

        if (exams == null || enrollments == null
                || examSlots == null || rooms == null) {
            throw new IllegalStateException(
                    "DataLoader must load all data before creating this service");
        }
    }

    public boolean hasRoomClash(String slotId, String roomId) {

        for (int i = 0; i < assignments.size(); i++) {

            ExamAssignment current = assignments.get(i);

            if (current.roomId().equals(roomId)
                    && current.slotId().equals(slotId)) {
                return true;
            }
        }

        return false;
    }

    public boolean hasStudentClash(String examId, String slotId) {

        Exam targetExam = getExamById(examId);

        if (targetExam == null) {
            return false;
        }

        String targetCourseId = targetExam.courseId();

        for (int i = 0; i < assignments.size(); i++) {

            ExamAssignment current = assignments.get(i);

            if (!current.slotId().equals(slotId)
                    || current.examId().equals(examId)) {
                continue;
            }

            Exam currentExam = getExamById(current.examId());

            if (currentExam == null) {
                continue;
            }

            String currentCourseId = currentExam.courseId();

            for (int j = 0; j < enrollments.length; j++) {

                Enrollment first = enrollments[j];

                if (!first.courseId().equals(targetCourseId)) {
                    continue;
                }

                for (int k = 0; k < enrollments.length; k++) {

                    Enrollment second = enrollments[k];

                    if (second.courseId().equals(currentCourseId)
                            && second.studentId().equals(first.studentId())
                            && second.semester().equals(first.semester())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public String rejectReason(
            String examId, String slotId, String roomId) {

        if (isInvalidId(examId)
                || isInvalidId(slotId)
                || isInvalidId(roomId)) {
            return "Invalid input";
        }

        Exam exam = getExamById(examId);

        if (exam == null) {
            return "Exam not found";
        }

        ExamSlot slot = getSlotById(slotId);

        if (slot == null) {
            return "Exam slot not found";
        }

        Room room = getRoomById(roomId);

        if (room == null) {
            return "Room not found";
        }

        for (int i = 0; i < assignments.size(); i++) {

            ExamAssignment current = assignments.get(i);

            if (current.examId().equals(examId)) {
                return "Exam already assigned";
            }
        }

        int slotDuration = DateTimeUtil.minutesBetween(
                slot.start(), slot.end());

        if (exam.durationMinutes() > slotDuration) {
            return "Exam duration exceeds slot duration";
        }

        if (hasRoomClash(slotId, roomId)) {
            return "Room conflict";
        }

        if (hasStudentClash(examId, slotId)) {
            return "Student conflict";
        }

        return null;
    }

    private boolean isInvalidId(String id) {
        return id == null || id.trim().isEmpty();
    }

    private Exam getExamById(String examId) {

        if (examId == null) {
            return null;
        }

        for (int i = 0; i < exams.length; i++) {

            if (exams[i] != null
                    && exams[i].examId().equals(examId)) {
                return exams[i];
            }
        }

        return null;
    }

    private ExamSlot getSlotById(String slotId) {

        if (slotId == null) {
            return null;
        }

        for (int i = 0; i < examSlots.length; i++) {

            if (examSlots[i] != null
                    && examSlots[i].slotId().equals(slotId)) {
                return examSlots[i];
            }
        }

        return null;
    }

    private Room getRoomById(String roomId) {

        if (roomId == null) {
            return null;
        }

        for (int i = 0; i < rooms.length; i++) {

            if (rooms[i] != null
                    && rooms[i].roomId().equals(roomId)) {
                return rooms[i];
            }
        }

        return null;
    }
}
