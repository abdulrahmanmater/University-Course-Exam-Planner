package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.ExamAssignment;
import eg.edu.benha.ele331.structures.DynamicArray;

public class ExamConflictService {

    private final DynamicArray<ExamAssignment> assignments;
    private final Exam[] exams;
    private final Enrollment[] enrollments;

    public ExamConflictService(DynamicArray<ExamAssignment> assignments) {
        this.assignments = assignments;
        this.exams = DataLoader.exams();
        this.enrollments = DataLoader.enrollments();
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

    public String rejectReason(String examId, String slotId, String roomId) {

        if (getExamById(examId) == null) {
            return "Exam not found";
        }

        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).examId().equals(examId)) {
                return "Exam already assigned";
            }
        }

        if (hasRoomClash(slotId, roomId)) {
            return "Room conflict";
        }

        if (hasStudentClash(examId, slotId)) {
            return "Student conflict";
        }

        return null;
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
}
