
package eg.edu.benha.ele331.services;

import eg.edu.benha.ele331.model.ExamAssignment;
import eg.edu.benha.ele331.structures.DynamicArray;
import eg.edu.benha.ele331.data.DataLoader;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.utils.DateTimeUtil;

public class ExamSchedulingService {

    private final DynamicArray<ExamAssignment> assignments;
    private final ExamConflictService conflictService;

    public ExamSchedulingService() {
        assignments = new DynamicArray<>();
        conflictService = new ExamConflictService(assignments);
    }

    public ExamConflictService conflictService() {
        return conflictService;
    }

    public boolean accept(String examId, String slotId, String roomId) {
        if (conflictService().rejectReason(examId, slotId, roomId) != null) {
            return false;
        }

        assignments.add(new ExamAssignment(examId, slotId, roomId));
        return true;
    }

    public ExamAssignment[] assignmentsByStartTime() {

        ExamAssignment[] result = new ExamAssignment[assignments.size()];

        for (int i = 0; i < assignments.size(); i++) {
            result[i] = assignments.get(i);
        }

        // Insertion Sort by slot start time
        for (int i = 1; i < result.length; i++) {

            ExamAssignment current = result[i];
            ExamSlot currentSlot = getSlotById(current.slotId());

            int j = i - 1;

            while (j >= 0) {

                ExamSlot previousSlot = getSlotById(result[j].slotId());

                if (DateTimeUtil.minutesBetween(
                        "00:00", currentSlot.start()) < DateTimeUtil.minutesBetween(
                                "00:00", previousSlot.start())) {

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
        for (int i = 0; i < DataLoader.examSlots().length; i++) {
            ExamSlot current = DataLoader.examSlots()[i];

            if (current.slotId().equals(slotId)) {
                return current;
            }
        }

        return null;
    }
}
