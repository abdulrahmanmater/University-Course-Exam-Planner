package eg.edu.benha.ele331.data;

import eg.edu.benha.ele331.model.Building;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.model.Road;
import eg.edu.benha.ele331.model.Room;
import eg.edu.benha.ele331.model.Student;

public class DataValidator {

    public static void validate(
            Course[] courses,
            Student[] students,
            Enrollment[] enrollments,
            Building[] buildings,
            Road[] roads,
            Room[] rooms,
            ExamSlot[] examSlots,
            Exam[] exams
    ) throws JsonError {

        validateCourseIds(courses);
        validateStudentIds(students);
        validateBuildingIds(buildings);
        validateRoomIds(rooms);
        validateExamIds(exams);
        validateExamSlotIds(examSlots);

        validatePrerequisites(courses);
        validatePrerequisiteCycles(courses);

        validateCompletedCourses(students, courses);
        validateEnrollments(enrollments, students, courses);

        validateRoads(roads, buildings);
        validateRooms(rooms, buildings);
        validateExams(exams, courses);
    }

    private static void validateCourseIds(Course[] courses)
            throws JsonError {

        for (int i = 0; i < courses.length; i++) {
            for (int j = i + 1; j < courses.length; j++) {

                if (courses[i].courseId().equals(courses[j].courseId())) {
                    throw error(
                        "Duplicate courseId: " + courses[i].courseId(),
                        "courses.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateStudentIds(Student[] students)
            throws JsonError {

        for (int i = 0; i < students.length; i++) {
            for (int j = i + 1; j < students.length; j++) {

                if (students[i].studentId().equals(students[j].studentId())) {
                    throw error(
                        "Duplicate studentId: " + students[i].studentId(),
                        "students.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateBuildingIds(Building[] buildings)
            throws JsonError {

        for (int i = 0; i < buildings.length; i++) {
            for (int j = i + 1; j < buildings.length; j++) {

                if (buildings[i].buildingId().equals(buildings[j].buildingId())) {
                    throw error(
                        "Duplicate buildingId: " + buildings[i].buildingId(),
                        "buildings.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateRoomIds(Room[] rooms)
            throws JsonError {

        for (int i = 0; i < rooms.length; i++) {
            for (int j = i + 1; j < rooms.length; j++) {

                if (rooms[i].roomId().equals(rooms[j].roomId())) {
                    throw error(
                        "Duplicate roomId: " + rooms[i].roomId(),
                        "rooms.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateExamIds(Exam[] exams)
            throws JsonError {

        for (int i = 0; i < exams.length; i++) {
            for (int j = i + 1; j < exams.length; j++) {

                if (exams[i].examId().equals(exams[j].examId())) {
                    throw error(
                        "Duplicate examId: " + exams[i].examId(),
                        "exams.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateExamSlotIds(ExamSlot[] slots)
            throws JsonError {

        for (int i = 0; i < slots.length; i++) {
            for (int j = i + 1; j < slots.length; j++) {

                if (slots[i].slotId().equals(slots[j].slotId())) {
                    throw error(
                        "Duplicate slotId: " + slots[i].slotId(),
                        "exam_slots.json",
                        j
                    );
                }
            }
        }
    }

    private static void validatePrerequisites(Course[] courses)
            throws JsonError {

        for (int i = 0; i < courses.length; i++) {

            String[] prerequisites =
                courses[i].prerequisiteCourseIds();

            for (int j = 0; j < prerequisites.length; j++) {

                String prerequisiteId = prerequisites[j];

                if (courses[i].courseId().equals(prerequisiteId)) {
                    throw error(
                        "A course cannot be its own prerequisite: "
                            + prerequisiteId,
                        "courses.json",
                        i
                    );
                }

                if (findCourse(courses, prerequisiteId) == -1) {
                    throw error(
                        "Unknown prerequisite courseId: " + prerequisiteId,
                        "courses.json",
                        i
                    );
                }

                for (int k = j + 1; k < prerequisites.length; k++) {
                    if (prerequisiteId.equals(prerequisites[k])) {
                        throw error(
                            "Duplicate prerequisite: " + prerequisiteId,
                            "courses.json",
                            i
                        );
                    }
                }
            }
        }
    }

    private static void validatePrerequisiteCycles(Course[] courses)
            throws JsonError {

        int[] states = new int[courses.length];

        for (int i = 0; i < courses.length; i++) {
            if (states[i] == 0) {
                if (hasCycle(i, courses, states)) {
                    throw error(
                        "Circular course prerequisites detected",
                        "courses.json",
                        i
                    );
                }
            }
        }
    }

    private static boolean hasCycle(
            int courseIndex,
            Course[] courses,
            int[] states
    ) {

        states[courseIndex] = 1;

        String[] prerequisites =
            courses[courseIndex].prerequisiteCourseIds();

        for (String prerequisiteId : prerequisites) {

            int prerequisiteIndex =
                findCourse(courses, prerequisiteId);

            if (prerequisiteIndex == -1) {
                continue;
            }

            if (states[prerequisiteIndex] == 1) {
                return true;
            }

            if (states[prerequisiteIndex] == 0) {
                if (hasCycle(prerequisiteIndex, courses, states)) {
                    return true;
                }
            }
        }

        states[courseIndex] = 2;

        return false;
    }

    private static void validateCompletedCourses(
            Student[] students,
            Course[] courses
    ) throws JsonError {

        for (int i = 0; i < students.length; i++) {

            String[] completed =
                students[i].completedCourseIds();

            for (int j = 0; j < completed.length; j++) {

                if (findCourse(courses, completed[j]) == -1) {
                    throw error(
                        "Unknown completed courseId: " + completed[j],
                        "students.json",
                        i
                    );
                }

                for (int k = j + 1; k < completed.length; k++) {
                    if (completed[j].equals(completed[k])) {
                        throw error(
                            "Duplicate completed courseId: " + completed[j],
                            "students.json",
                            i
                        );
                    }
                }
            }
        }
    }

    private static void validateEnrollments(
            Enrollment[] enrollments,
            Student[] students,
            Course[] courses
    ) throws JsonError {

        for (int i = 0; i < enrollments.length; i++) {

            Enrollment current = enrollments[i];

            if (findStudent(students, current.studentId()) == -1) {
                throw error(
                    "Unknown studentId: " + current.studentId(),
                    "enrollments.json",
                    i
                );
            }

            if (findCourse(courses, current.courseId()) == -1) {
                throw error(
                    "Unknown courseId: " + current.courseId(),
                    "enrollments.json",
                    i
                );
            }

            for (int j = i + 1; j < enrollments.length; j++) {

                Enrollment other = enrollments[j];

                boolean duplicate =
                    current.studentId().equals(other.studentId())
                    && current.courseId().equals(other.courseId())
                    && current.semester().equals(other.semester());

                if (duplicate) {
                    throw error(
                        "Duplicate enrollment",
                        "enrollments.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateRoads(
            Road[] roads,
            Building[] buildings
    ) throws JsonError {

        for (int i = 0; i < roads.length; i++) {

            Road current = roads[i];

            if (current.distance() <= 0) {
                throw error(
                    "Road distance must be > 0",
                    "roads.json",
                    i
                );
            }

            if (current.fromBuildingId().equals(current.toBuildingId())) {
                throw error(
                    "A road cannot connect a building to itself",
                    "roads.json",
                    i
                );
            }

            if (findBuilding(buildings, current.fromBuildingId()) == -1) {
                throw error(
                    "Unknown fromBuildingId: " + current.fromBuildingId(),
                    "roads.json",
                    i
                );
            }

            if (findBuilding(buildings, current.toBuildingId()) == -1) {
                throw error(
                    "Unknown toBuildingId: " + current.toBuildingId(),
                    "roads.json",
                    i
                );
            }

            for (int j = i + 1; j < roads.length; j++) {

                Road other = roads[j];

                boolean sameDirection =
                    current.fromBuildingId().equals(other.fromBuildingId())
                    && current.toBuildingId().equals(other.toBuildingId());

                boolean reverseDirection =
                    current.fromBuildingId().equals(other.toBuildingId())
                    && current.toBuildingId().equals(other.fromBuildingId());

                if (sameDirection || reverseDirection) {
                    throw error(
                        "Duplicate road",
                        "roads.json",
                        j
                    );
                }
            }
        }
    }

    private static void validateRooms(
            Room[] rooms,
            Building[] buildings
    ) throws JsonError {

        for (int i = 0; i < rooms.length; i++) {

            Room room = rooms[i];

            if (room.capacity() <= 0) {
                throw error(
                    "Room capacity must be > 0",
                    "rooms.json",
                    i
                );
            }

            if (findBuilding(buildings, room.buildingId()) == -1) {
                throw error(
                    "Unknown buildingId: " + room.buildingId(),
                    "rooms.json",
                    i
                );
            }
        }
    }

    private static void validateExams(
            Exam[] exams,
            Course[] courses
    ) throws JsonError {

        for (int i = 0; i < exams.length; i++) {

            Exam exam = exams[i];

            if (exam.durationMinutes() <= 0) {
                throw error(
                    "Exam duration must be > 0",
                    "exams.json",
                    i
                );
            }

            if (findCourse(courses, exam.courseId()) == -1) {
                throw error(
                    "Unknown courseId: " + exam.courseId(),
                    "exams.json",
                    i
                );
            }
        }
    }

    private static int findCourse(
            Course[] courses,
            String courseId
    ) {

        for (int i = 0; i < courses.length; i++) {
            if (courses[i].courseId().equals(courseId)) {
                return i;
            }
        }

        return -1;
    }

    private static int findStudent(
            Student[] students,
            String studentId
    ) {

        for (int i = 0; i < students.length; i++) {
            if (students[i].studentId().equals(studentId)) {
                return i;
            }
        }

        return -1;
    }

    private static int findBuilding(
            Building[] buildings,
            String buildingId
    ) {

        for (int i = 0; i < buildings.length; i++) {
            if (buildings[i].buildingId().equals(buildingId)) {
                return i;
            }
        }

        return -1;
    }

    private static JsonError error(
            String message,
            String file,
            int index
    ) {

        return new JsonError(
            message + " at index " + index,
            file,
            0,
            0
        );
    }
}