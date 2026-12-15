package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.model.ExamAssignment;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.utils.DateTimeUtil;

public class ExamSchedulingService {

    private final DynamicArray<ExamAssignment> assignments;
    private final ExamConflictService conflictService;
    private final ExamSlot[] examSlots;

    public ExamSchedulingService() {

        examSlots = DataLoader.examSlots();

        if (examSlots == null) {
            throw new IllegalStateException(
                    "DataLoader must load exam slots first");
        }

        assignments = new DynamicArray<>();
        conflictService = new ExamConflictService(assignments);
    }

    public ExamConflictService conflictService() {
        return conflictService;
    }

    public boolean accept(String examId, String slotId, String roomId) {

        if (conflictService.rejectReason(
                examId, slotId, roomId) != null) {
            return false;
        }

        assignments.add(
                new ExamAssignment(examId, slotId, roomId));

        return true;
    }

    public ExamAssignment[] assignmentsByStartTime() {

        ExamAssignment[] result =
                new ExamAssignment[assignments.size()];

        for (int i = 0; i < assignments.size(); i++) {
            result[i] = assignments.get(i);
        }

        // Verify that every assignment has a valid slot.
        for (int i = 0; i < result.length; i++) {

            if (result[i] == null
                    || getSlotById(result[i].slotId()) == null) {
                throw new IllegalStateException(
                        "An assignment has an invalid exam slot");
            }
        }

        // Insertion Sort by slot start time.
        for (int i = 1; i < result.length; i++) {

            ExamAssignment current = result[i];
            ExamSlot currentSlot = getSlotById(current.slotId());

            int currentStart = DateTimeUtil.minutesBetween(
                    "00:00", currentSlot.start());

            int j = i - 1;

            while (j >= 0) {

                ExamSlot previousSlot =
                        getSlotById(result[j].slotId());

                int previousStart = DateTimeUtil.minutesBetween(
                        "00:00", previousSlot.start());

                if (currentStart < previousStart) {
                    result[j + 1] = result[j];
                    j--;
                } else {
                    break;
                }
            }

            result[j + 1] = current;
        }

        return result;
    }

    private ExamSlot getSlotById(String slotId) {

        if (slotId == null) {
            return null;
        }

        for (int i = 0; i < examSlots.length; i++) {

            ExamSlot current = examSlots[i];

            if (current != null
                    && current.slotId().equals(slotId)) {
                return current;
            }
        }

        return null;
    }
}
